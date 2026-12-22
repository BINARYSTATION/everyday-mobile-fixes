package io.github.binarystation.dayorder

import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

/** Runs on a device or emulator: the real screen, with Android's own ICU collator. */
class DayOrderScreenTest {

    @get:Rule
    val rule = createComposeRule()

    private fun show(days: Int) = rule.setContent {
        DayOrderTheme { DayOrderScreen(startDays = days) }
    }

    @Test
    fun twelve_days_before_and_after() {
        show(12)
        rule.onNodeWithTag("before_row_2").assertTextEquals("Day 10")
        rule.onNodeWithTag("before_row_5").assertTextEquals("Day 2")
        rule.onNodeWithTag("after_row_2").assertTextEquals("Day 2")
        rule.onNodeWithTag("after_row_10").assertTextEquals("Day 10")
        rule.onNodeWithTag("after_row_12").assertTextEquals("Day 12")
    }

    @Test
    fun adding_a_tenth_day_breaks_only_the_before_list() {
        show(9)
        rule.onNodeWithTag("before_row_2").assertTextEquals("Day 2")
        rule.onNodeWithTag("plus_days").performClick()
        rule.onNodeWithTag("days_count").assertTextEquals("10")
        rule.onNodeWithTag("before_row_2").assertTextEquals("Day 10")
        rule.onNodeWithTag("after_row_2").assertTextEquals("Day 2")
    }
}
