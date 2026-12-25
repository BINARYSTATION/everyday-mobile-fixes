package io.github.binarystation.doubleorder

import androidx.activity.viewModels
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/**
 * Two taps in one gesture block, with no time and so no frame between them: the second tap arrives before the redraw.
 */
class PayButtonTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private fun ordersAfterTwoTapsInOneFrame(mode: PayMode): Int {
        rule.onNodeWithTag("mode_${mode.name}").performClick()
        rule.waitForIdle()

        rule.onNodeWithTag("pay_button").performTouchInput {
            repeat(2) {
                down(center)
                up()
            }
        }

        // The pretend payment takes one real second. Wait longer, so a second order cannot be missed.
        Thread.sleep(2_500)
        rule.waitForIdle()
        lateinit var state: CheckoutState
        rule.activityRule.scenario.onActivity { activity ->
            val viewModel: CheckoutViewModel by activity.viewModels()
            state = viewModel.state.value
        }
        return state.orders
    }

    @Test
    fun before_two_taps_place_two_orders() {
        assertEquals(2, ordersAfterTwoTapsInOneFrame(PayMode.NoGuard))
        rule.onNodeWithTag("orders_title").assertTextEquals("Orders placed: 2")
        rule.onNodeWithTag("order_2").assertExists()
    }

    @Test
    fun button_only_two_taps_before_the_redraw_place_two_orders() {
        assertEquals(2, ordersAfterTwoTapsInOneFrame(PayMode.ButtonOnly))
    }

    @Test
    fun after_two_taps_place_one_order() {
        assertEquals(1, ordersAfterTwoTapsInOneFrame(PayMode.Guarded))
        rule.onNodeWithTag("orders_title").assertTextEquals("Orders placed: 1")
        rule.onNodeWithTag("order_2").assertDoesNotExist()
    }
}
