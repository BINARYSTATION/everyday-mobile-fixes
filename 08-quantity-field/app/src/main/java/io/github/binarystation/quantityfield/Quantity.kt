package io.github.binarystation.quantityfield

import io.github.binarystation.quantityfield.QuantityResult.Empty
import io.github.binarystation.quantityfield.QuantityResult.NotANumber
import io.github.binarystation.quantityfield.QuantityResult.TooBig
import io.github.binarystation.quantityfield.QuantityResult.TooSmall
import io.github.binarystation.quantityfield.QuantityResult.Valid
import java.math.BigInteger

/** The rule for the Quantity field: a whole number from [MIN_QUANTITY] to [MAX_QUANTITY]. */
const val MIN_QUANTITY = 1
const val MAX_QUANTITY = 99

private val LOW = BigInteger.valueOf(MIN_QUANTITY.toLong())
private val HIGH = BigInteger.valueOf(MAX_QUANTITY.toLong())

/** ASCII digits only, with an optional minus sign. */
private val WHOLE = Regex("-?[0-9]+")

/** What typing into the Quantity field means. Every possible text maps to exactly one of these. */
sealed interface QuantityResult {
    data class Valid(val value: Int) : QuantityResult
    data object Empty : QuantityResult
    data object NotANumber : QuantityResult
    data object TooSmall : QuantityResult
    data object TooBig : QuantityResult
}

/**
 * Reads the text of the Quantity field. Never throws: the text stays text, and this function
 * says what it means. Leading and trailing spaces (a paste) are ignored; leading zeros are fine.
 */
fun parseQuantity(text: String): QuantityResult {
    val t = text.trim()
    if (t.isEmpty()) return Empty
    if (!t.matches(WHOLE)) return NotANumber
    val n = t.toBigInteger()
    return when {
        n < LOW -> TooSmall
        n > HIGH -> TooBig
        else -> Valid(n.toInt())
    }
}

/**
 * The version this demo recreates on purpose: trust the text and call toInt().
 * Throws NumberFormatException for text that is not a plain Int, and accepts any Int,
 * including 0, negatives and numbers above [MAX_QUANTITY].
 */
fun parseQuantityNaive(text: String): Int = text.toInt()
