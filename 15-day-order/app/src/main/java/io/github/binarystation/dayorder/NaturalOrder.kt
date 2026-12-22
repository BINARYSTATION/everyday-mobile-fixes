package io.github.binarystation.dayorder

import android.icu.text.Collator
import android.icu.text.RuleBasedCollator
import java.util.Locale

/**
 * AFTER: a collator with numeric collation turned on, so digits are read as numbers ("2" < "10").
 * android.icu.text.RuleBasedCollator needs API 24; this app's minSdk is 26.
 */
fun numericCollator(locale: Locale = Locale.US): Comparator<String> {
    val collator = Collator.getInstance(locale) as RuleBasedCollator
    collator.numericCollation = true
    return Comparator { a, b -> collator.compare(a, b) }
}

/** AFTER: the same titles, ordered Day 1, Day 2, ... Day 10. */
fun afterOrder(titles: List<String>, locale: Locale = Locale.US): List<String> =
    titles.sortedWith(numericCollator(locale))
