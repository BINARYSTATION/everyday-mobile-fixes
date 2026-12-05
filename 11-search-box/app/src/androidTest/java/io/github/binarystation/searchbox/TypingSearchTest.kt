package io.github.binarystation.searchbox

import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test

/**
 * Types "pizza" into both boxes, one letter every 100 ms on the test clock,
 * then checks how many searches each box sent.
 */
class TypingSearchTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun beforeSendsFiveSearchesAfterSendsOne() {
        rule.mainClock.autoAdvance = false
        rule.setContent { SearchTheme { SearchScreen() } }

        for (tag in listOf(TAG_BEFORE, TAG_AFTER)) {
            "pizza".forEach { letter ->
                rule.onNodeWithTag(tag).performTextInput(letter.toString())
                rule.mainClock.advanceTimeBy(100)
            }
        }
        rule.mainClock.advanceTimeBy(2_000)

        rule.onNodeWithTag(TAG_BEFORE_COUNT).assertTextEquals("Searches sent: 5")
        rule.onNodeWithTag(TAG_AFTER_COUNT).assertTextEquals("Searches sent: 1")
    }
}
