package com.example.disneycharactersapp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class CharacterTest {

    private val donald = CharacterEntity(2, "Donald", "Duck Tales", 1)

    @Test
    fun character_hasCorrectFields() {
        assertEquals(2, donald.id)
        assertEquals("Donald", donald.name)
        assertEquals("Duck Tales", donald.film)
    }

    @Test
    fun copy_changesState() {
        val changed = donald.copy(name = "Daisy", filmsCount = 5)

        assertEquals("Daisy", changed.name)
        assertEquals(5, changed.filmsCount)
        assertNotEquals(donald, changed)
    }
}
