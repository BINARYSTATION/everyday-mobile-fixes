package io.github.binarystation.cartcount

import android.content.res.Configuration
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

/** Runs on a device or emulator: reads the real plurals resource in English. */
class CartPluralsTest {

    private val res = InstrumentationRegistry.getInstrumentation().targetContext.let { context ->
        val config = Configuration(context.resources.configuration).apply { setLocale(Locale.US) }
        context.createConfigurationContext(config).resources
    }

    private fun line(count: Int) = res.getQuantityString(R.plurals.cart_items, count, count)

    @Test
    fun one_is_singular() {
        assertEquals("1 item in your cart", line(1))
    }

    @Test
    fun two_and_more_are_plural() {
        assertEquals("2 items in your cart", line(2))
        assertEquals("21 items in your cart", line(21))
    }

    @Test
    fun english_zero_uses_other_so_the_app_needs_its_own_empty_line() {
        assertEquals("0 items in your cart", line(0))
        assertEquals("Your cart is empty", res.getString(R.string.cart_empty))
    }
}
