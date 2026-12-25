package io.github.binarystation.doubleorder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay

class CheckoutViewModel : ViewModel() {
    private val checkout = Checkout(
        scope = viewModelScope,
        charge = { delay(PRETEND_PAYMENT_MS) },
    )

    val state = checkout.state

    fun pay(mode: PayMode) = checkout.pay(mode)

    private companion object {
        const val PRETEND_PAYMENT_MS = 1_000L
    }
}
