package io.github.binarystation.doubleorder

import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Runs on the JVM with virtual time: the 1-second payment takes no real time here. */
@OptIn(ExperimentalCoroutinesApi::class)
class CheckoutTest {

    private fun TestScope.checkout() = Checkout(scope = this, charge = { delay(1_000) })

    @Test
    fun no_guard_two_taps_place_two_orders() = runTest {
        val checkout = checkout()
        repeat(2) { checkout.pay(PayMode.NoGuard) }
        advanceUntilIdle()
        assertEquals(2, checkout.state.value.orders)
    }

    @Test
    fun no_guard_shows_nothing_while_paying() = runTest {
        val checkout = checkout()
        checkout.pay(PayMode.NoGuard)
        advanceTimeBy(500)
        assertFalse(checkout.state.value.paying)
    }

    @Test
    fun button_only_says_paying_at_once_but_still_takes_a_second_call() = runTest {
        val checkout = checkout()
        checkout.pay(PayMode.ButtonOnly)
        assertTrue("the flag that disables the button is already set", checkout.state.value.paying)
        checkout.pay(PayMode.ButtonOnly)
        advanceUntilIdle()
        assertEquals(2, checkout.state.value.orders)
    }

    @Test
    fun guarded_two_taps_place_one_order() = runTest {
        val checkout = checkout()
        repeat(2) { checkout.pay(PayMode.Guarded) }
        advanceUntilIdle()
        assertEquals(1, checkout.state.value.orders)
    }

    @Test
    fun guarded_ten_taps_during_the_payment_place_one_order() = runTest {
        val checkout = checkout()
        repeat(10) {
            checkout.pay(PayMode.Guarded)
            advanceTimeBy(90)
        }
        advanceUntilIdle()
        assertEquals(1, checkout.state.value.orders)
    }

    @Test
    fun guarded_a_new_order_is_possible_after_the_first_one() = runTest {
        val checkout = checkout()
        checkout.pay(PayMode.Guarded)
        advanceUntilIdle()
        assertFalse(checkout.state.value.paying)
        checkout.pay(PayMode.Guarded)
        advanceUntilIdle()
        assertEquals(2, checkout.state.value.orders)
    }

    @Test
    fun guarded_a_failed_payment_unlocks_the_button_and_places_no_order() = runTest {
        val ignoreFailure = CoroutineExceptionHandler { _, _ -> }
        val scope = CoroutineScope(coroutineContext + SupervisorJob(coroutineContext[Job]) + ignoreFailure)
        val checkout = Checkout(scope, charge = { delay(1_000); error("pretend card declined") })
        checkout.pay(PayMode.Guarded)
        runCurrent()
        assertTrue(checkout.state.value.paying)
        advanceTimeBy(1_001)
        assertFalse(checkout.state.value.paying)
        assertEquals(0, checkout.state.value.orders)
        scope.coroutineContext[Job]!!.cancel()
    }

    /** Why the flag is set before any suspend call: the same check does not help when the flag comes later. */
    @Test
    fun a_flag_set_after_a_suspend_call_is_too_late() = runTest {
        var paying = false
        var orders = 0
        fun payLate() {
            if (paying) return
            launch {
                delay(50) // for example: read the saved address first
                paying = true
                delay(1_000)
                orders++
                paying = false
            }
        }
        repeat(2) { payLate() }
        advanceUntilIdle()
        assertEquals(2, orders)
    }
}
