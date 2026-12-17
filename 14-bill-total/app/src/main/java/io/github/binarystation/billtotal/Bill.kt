package io.github.binarystation.billtotal

import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

/** One thing on the menu. The price is kept as text ("3.10") so nothing is lost before the math starts. */
data class MenuItem(val name: String, val price: String)

/** One row of the order: an item and how many of it. */
data class OrderLine(val item: MenuItem, val quantity: Int)

val Menu = listOf(
    MenuItem("Coffee", "3.10"),
    MenuItem("Muffin", "2.20"),
    MenuItem("Cookie", "0.10"),
)

/**
 * BEFORE: the prices become Double and the sum is glued to "$". Kept on purpose for the demo.
 * A Double cannot hold 3.10 or 2.20 exactly, so 3.10 + 2.20 prints as 5.300000000000001,
 * and 3.10 alone prints as 3.1 because Double has no idea about cents.
 */
fun beforeTotal(lines: List<OrderLine>): String {
    val total = lines.sumOf { it.item.price.toDouble() * it.quantity }
    return "\$$total"
}

/** AFTER: the same sum in BigDecimal, built from the price text, so 3.10 + 2.20 is exactly 5.30. */
fun orderTotal(lines: List<OrderLine>): BigDecimal =
    lines.fold(BigDecimal.ZERO) { sum, line ->
        sum + line.item.price.toBigDecimal() * line.quantity.toBigDecimal()
    }

/** AFTER: NumberFormat adds the currency sign, the grouping and always two decimals. */
fun formatMoney(amount: BigDecimal, locale: Locale = Locale.US): String =
    NumberFormat.getCurrencyInstance(locale).format(amount)

/** The quantity stepper: plus adds one, minus never goes below zero. */
object QuantityStepper {
    fun add(quantity: Int): Int = quantity + 1
    fun remove(quantity: Int): Int = (quantity - 1).coerceAtLeast(0)
}
