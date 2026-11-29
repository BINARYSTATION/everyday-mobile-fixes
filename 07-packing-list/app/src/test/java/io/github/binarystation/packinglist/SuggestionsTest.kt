package io.github.binarystation.packinglist

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SuggestionsTest {

    @Test
    fun firstThreeTaps_packPassportChargerSunscreen() {
        assertEquals(listOf("Passport", "Charger", "Sunscreen"), (0..2).map { Suggestions.at(it) })
    }

    @Test
    fun at_wrapsAroundAfterTheLastSuggestion() {
        val size = Suggestions.all.size
        assertEquals(Suggestions.all.first(), Suggestions.at(size))
        assertEquals(Suggestions.all[1], Suggestions.at(size + 1))
    }

    @Test
    fun suggestions_areUniqueAndNotBlank() {
        assertEquals(Suggestions.all.size, Suggestions.all.toSet().size)
        assertTrue(Suggestions.all.none { it.isBlank() })
    }
}
