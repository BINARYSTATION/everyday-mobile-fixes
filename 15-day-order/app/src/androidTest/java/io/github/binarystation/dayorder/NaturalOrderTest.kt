package io.github.binarystation.dayorder

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

/** Runs on a device or emulator, because android.icu is part of Android and not of the local JVM. */
class NaturalOrderTest {

    @Test
    fun after_twelve_days_is_day_1_to_day_12() {
        assertEquals(planTitles(12), afterOrder(planTitles(12)))
    }

    @Test
    fun after_does_not_care_how_the_list_arrives() {
        assertEquals(planTitles(12), afterOrder(planTitles(12).reversed()))
    }

    @Test
    fun after_thirty_days_has_no_misplaced_entry() {
        assertEquals(0, misplacedCount(afterOrder(planTitles(30))))
    }

    @Test
    fun after_and_before_agree_below_ten_and_differ_from_ten() {
        assertEquals(beforeOrder(planTitles(9)), afterOrder(planTitles(9)))
        assertTrue(beforeOrder(planTitles(10)) != afterOrder(planTitles(10)))
    }

    @Test
    fun after_gives_the_same_order_in_other_locales() {
        for (locale in listOf(Locale.US, Locale.GERMANY, Locale.FRANCE)) {
            assertEquals(planTitles(12), afterOrder(planTitles(12).reversed(), locale))
        }
    }

    @Test
    fun numeric_collation_is_switched_on() {
        assertEquals(-1, Integer.signum(numericCollator().compare("Day 2", "Day 10")))
    }
}
