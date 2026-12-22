package io.github.binarystation.dayorder

/** The plan sizes the stepper allows. The bug shows from 10 days up. */
const val MIN_DAYS = 1
const val MAX_DAYS = 15
const val DEFAULT_DAYS = 12

/** "Day 1", "Day 2", ... "Day 12": the titles of a made-up walking plan. */
fun planTitles(days: Int): List<String> = (1..days).map { "Day $it" }

/**
 * BEFORE: a plain string sort. Strings compare one character at a time, so in "Day 10" the character
 * '1' is compared with the '2' of "Day 2", '1' is smaller, and Day 10 lands before Day 2. Kept on purpose for the demo.
 */
fun beforeOrder(titles: List<String>): List<String> = titles.sorted()

/** How many entries sit in a different place than in the plan "Day 1, Day 2, ..." (position i should read "Day i"). */
fun misplacedCount(order: List<String>): Int =
    order.withIndex().count { (index, title) -> title != "Day ${index + 1}" }

/** The plan-length stepper: it never leaves MIN_DAYS..MAX_DAYS. */
object DaysStepper {
    fun add(days: Int): Int = (days + 1).coerceAtMost(MAX_DAYS)
    fun remove(days: Int): Int = (days - 1).coerceAtLeast(MIN_DAYS)
}
