package io.github.binarystation.doubleorder

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** What the screen shows: is a payment running, and how many orders were placed. */
data class CheckoutState(
    val paying: Boolean = false,
    val orders: Int = 0,
)

/**
 * Turns taps on the Pay button into orders. Plain Kotlin, so it can be tested without a phone.
 *
 * Call it from the main thread only, as click listeners do. The check in [payGuarded] relies on that.
 *
 * @param charge the payment. Here it only waits; a real one would call a server.
 */
class Checkout(
    private val scope: CoroutineScope,
    private val charge: suspend () -> Unit,
) {
    private val _state = MutableStateFlow(CheckoutState())
    val state: StateFlow<CheckoutState> = _state.asStateFlow()

    private var paying: Boolean
        get() = _state.value.paying
        set(value) = _state.update { it.copy(paying = value) }

    fun pay(mode: PayMode) = when (mode) {
        PayMode.NoGuard -> payNoGuard()
        PayMode.ButtonOnly -> payButtonOnly()
        PayMode.Guarded -> payGuarded()
    }

    /** BEFORE: every call starts an order, and the screen shows nothing while it runs. */
    private fun payNoGuard() {
        scope.launch { placeOrder() }
    }

    /** BUTTON: sets the flag that disables the button, but does not check it here. */
    private fun payButtonOnly() {
        startPayment()
    }

    /** AFTER: a call that arrives while a payment is running is ignored. */
    private fun payGuarded() {
        if (paying) return
        startPayment()
    }

    private fun startPayment() {
        paying = true // before launch
        scope.launch {
            try { placeOrder() }
            finally { paying = false }
        }
    }

    private suspend fun placeOrder() {
        charge()
        _state.update { it.copy(orders = it.orders + 1) }
    }
}
