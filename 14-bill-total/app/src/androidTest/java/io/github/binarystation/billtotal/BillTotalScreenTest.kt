package io.github.binarystation.billtotal

import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

/** Runs on a device or emulator: the real screen, on Android's own Double and NumberFormat code. */
class BillTotalScreenTest {

    @get:Rule
    val rule = createComposeRule()

    private fun show(vararg quantities: Int) = rule.setContent {
        BillTotalTheme { BillTotalScreen(startQuantities = quantities.toList()) }
    }

    @Test
    fun coffee_and_muffin_before_and_after() {
        show(1, 1, 0)
        rule.onNodeWithTag("before_total").assertTextEquals("$5.300000000000001")
        rule.onNodeWithTag("after_total").assertTextEquals("$5.30")
    }

    @Test
    fun tapping_plus_three_times_on_cookie() {
        show(0, 0, 0)
        repeat(3) { rule.onNodeWithTag("plus_Cookie").performClick() }
        rule.onNodeWithTag("before_total").assertTextEquals("$0.30000000000000004")
        rule.onNodeWithTag("after_total").assertTextEquals("$0.30")
    }
}
