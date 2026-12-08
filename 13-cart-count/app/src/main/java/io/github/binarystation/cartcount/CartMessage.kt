package io.github.binarystation.cartcount

/**
 * What the cart line should say for a given count. Plain Kotlin, so it runs in JVM unit tests.
 *
 * English plurals have only two forms, "one" and "other", and 0 uses "other" ("0 items").
 * Android ignores a "zero" item in English, so the empty cart gets its own string instead.
 */
sealed interface CartMessage {
    data object Empty : CartMessage
    data class Items(val count: Int) : CartMessage

    companion object {
        fun of(count: Int): CartMessage =
            if (count <= 0) Empty else Items(count)
    }
}

/** BEFORE: the text is glued together in code, so 1 becomes "1 items". Kept on purpose for the demo. */
fun beforeText(count: Int): String = "$count items in your cart"

/** The cart stepper: plus adds one, minus never goes below zero. */
object CartStepper {
    fun add(count: Int): Int = count + 1
    fun remove(count: Int): Int = (count - 1).coerceAtLeast(0)
}
