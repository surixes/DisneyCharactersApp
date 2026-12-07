package com.example.disneycharactersapp

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class FakeDao : CharacterDao {
    val list = mutableListOf<CharacterEntity>()

    override fun observeCharacters(): Flow<List<CharacterEntity>> = flowOf(list)

    override suspend fun insertCharacters(characters: List<CharacterEntity>) {
        list.addAll(characters)
    }

    override suspend fun updateCharacter(character: CharacterEntity) {
        val index = list.indexOfFirst { it.id == character.id }
        list[index] = character
    }

    override suspend fun deleteCharacter(character: CharacterEntity) {
        list.remove(character)
    }
}

class CharacterRepositoryTest {

    private val mickey = CharacterEntity(1, "Mickey", "Fantasia", 1)

    @Test
    fun observeCharacters_returnsSaved() = runBlocking {
        val dao = FakeDao()
        dao.list.add(mickey)
        val repository = CharacterRepository(dao)

        assertEquals(listOf(mickey), repository.observeCharacters().first())
    }

    @Test
    fun updateCharacter_changesName() = runBlocking {
        val dao = FakeDao()
        dao.list.add(mickey)
        val repository = CharacterRepository(dao)

        repository.updateCharacter(mickey.copy(name = "Minnie"))

        assertEquals("Minnie", dao.list[0].name)
    }

    @Test
    fun deleteCharacter_removesIt() = runBlocking {
        val dao = FakeDao()
        dao.list.add(mickey)
        val repository = CharacterRepository(dao)

        repository.deleteCharacter(mickey)

        assertEquals(0, dao.list.size)
    }
}
