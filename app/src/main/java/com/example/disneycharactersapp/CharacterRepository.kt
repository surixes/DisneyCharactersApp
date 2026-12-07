package com.example.disneycharactersapp

import kotlinx.coroutines.flow.Flow

class CharacterRepository(private val dao: CharacterDao) {

    fun observeCharacters(): Flow<List<CharacterEntity>> {
        return dao.observeCharacters()
    }

    suspend fun loadPage(page: Int, pageSize: Int): CharacterPage {
        val response = DisneyService.api.getCharacters(page, pageSize)

        val characters = mutableListOf<CharacterEntity>()

        for ((id, name, films) in response.data.orEmpty()) {
            val entity = CharacterEntity(
                id = id,
                name = name ?: "Unknown character",
                film = films?.firstOrNull() ?: "No film listed",
                filmsCount = films?.size ?: 0
            )

            characters.add(entity)
        }

        dao.insertCharacters(characters)

        return response
    }

    suspend fun updateCharacter(character: CharacterEntity) {
        dao.updateCharacter(character)
    }

    suspend fun deleteCharacter(character: CharacterEntity) {
        dao.deleteCharacter(character)
    }
}