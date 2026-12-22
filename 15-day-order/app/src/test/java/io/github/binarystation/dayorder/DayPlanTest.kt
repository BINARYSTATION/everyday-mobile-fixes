package io.github.binarystation.dayorder

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class DayPlanTest {

    @Test
    fun plan_titles_are_day_1_up_to_day_n() {
        val titles = planTitles(12)
        assertEquals(12, titles.size)
        assertEquals("Day 1", titles.first())
        assertEquals("Day 12", titles.last())
    }

    @Test
    fun before_twelve_days_puts_day_10_before_day_2() {
        // The bug this demo is about.
        assertEquals(
            listOf(
                "Day 1", "Day 10", "Day 11", "Day 12", "Day 2", "Day 3",
                "Day 4", "Day 5", "Day 6", "Day 7", "Day 8", "Day 9",
            ),
            beforeOrder(planTitles(12)),
        )
    }

    @Test
    fun before_ten_days_already_breaks_at_position_two() {
        assertEquals("Day 10", beforeOrder(planTitles(10))[1])
    }

    @Test
    fun before_nine_days_is_fine_because_every_number_has_one_digit() {
        assertEquals(planTitles(9), beforeOrder(planTitles(9)))
    }

    @Test
    fun before_does_not_care_how_the_list_arrives() {
        assertEquals(beforeOrder(planTitles(12)), beforeOrder(planTitles(12).reversed()))
        assertNotEquals(planTitles(12), beforeOrder(planTitles(12)))
    }

    @Test
    fun misplaced_count_for_twelve_days_before_is_eleven() {
        assertEquals(11, misplacedCount(beforeOrder(planTitles(12))))
    }

    @Test
    fun misplaced_count_is_zero_for_the_right_order() {
        assertEquals(0, misplacedCount(planTitles(12)))
    }

    @Test
    fun days_stepper_stays_between_min_and_max() {
        assertEquals(MIN_DAYS, DaysStepper.remove(MIN_DAYS))
        assertEquals(MAX_DAYS, DaysStepper.add(MAX_DAYS))
        assertEquals(13, DaysStepper.add(12))
        assertEquals(11, DaysStepper.remove(12))
    }

    @Test
    fun start_length_parser_rejects_bad_input() {
        assertEquals(9, parseDays("9"))
        assertEquals(DEFAULT_DAYS, parseDays(null))
        assertEquals(DEFAULT_DAYS, parseDays("abc"))
        assertEquals(DEFAULT_DAYS, parseDays("0"))
        assertEquals(DEFAULT_DAYS, parseDays("99"))
    }
}
