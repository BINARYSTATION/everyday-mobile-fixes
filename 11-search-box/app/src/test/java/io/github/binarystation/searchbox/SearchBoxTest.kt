package io.github.binarystation.searchbox

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Virtual time: advanceTimeBy moves the test clock, so "100 ms between keys" runs instantly
 * and gives the same answer every time.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class SearchBoxTest {

    /** Types [word] one letter at a time, [gapMs] between key presses, like a person would. */
    private fun TestScope.type(box: SearchBox, word: String, start: String = "", gapMs: Long = 100) {
        var text = start
        for (letter in word) {
            text += letter
            box.onType(text)
            advanceTimeBy(gapMs)
            runCurrent()
        }
    }

    /** Waits well past the pause so any pending search runs. */
    private fun TestScope.settle() {
        advanceTimeBy(PAUSE_MS * 3)
        runCurrent()
    }

    @Test
    fun everyKeyModeSendsOneSearchPerLetter() = runTest {
        val server = FakeSearchServer()
        val box = SearchBox(backgroundScope, server, SearchMode.EVERY_KEY)

        type(box, "pizza")
        settle()

        assertEquals(listOf("p", "pi", "piz", "pizz", "pizza"), server.log)
    }

    @Test
    fun afterPauseModeSendsOneSearchForTheWholeWord() = runTest {
        val server = FakeSearchServer()
        val box = SearchBox(backgroundScope, server, SearchMode.AFTER_PAUSE)

        type(box, "pizza")
        settle()

        assertEquals(listOf("pizza"), server.log)
        assertEquals(listOf("Paneer pizza", "Pizza margherita"), box.results.value)
    }

    @Test
    fun aRealPauseMidWordSearchesTwice() = runTest {
        val server = FakeSearchServer()
        val box = SearchBox(backgroundScope, server, SearchMode.AFTER_PAUSE)

        type(box, "pa")
        settle() // the user stops to think
        type(box, "neer", start = "pa")
        settle()

        assertEquals(listOf("pa", "paneer"), server.log)
    }

    @Test
    fun sameTextAfterAnEditDoesNotSearchAgain() = runTest {
        val server = FakeSearchServer()
        val box = SearchBox(backgroundScope, server, SearchMode.AFTER_PAUSE)

        type(box, "dosa")
        settle()
        box.onType("dos") // backspace...
        advanceTimeBy(100)
        box.onType("dosa") // ...and the same letter again, inside the pause
        settle()

        assertEquals(listOf("dosa"), server.log)
    }

    @Test
    fun spacesOnlyNeverReachTheServer() = runTest {
        val server = FakeSearchServer()
        val box = SearchBox(backgroundScope, server, SearchMode.AFTER_PAUSE)

        type(box, "   ")
        settle()

        assertEquals(0, server.calls.value)
        assertEquals(emptyList<String>(), box.results.value)
    }

    @Test
    fun findDishesIgnoresCaseAndSpaces() {
        assertEquals(listOf("Masala dosa", "Plain dosa"), findDishes("  DOSA "))
        assertEquals(emptyList<String>(), findDishes(""))
        assertEquals(emptyList<String>(), findDishes("burger"))
    }
}
