package io.github.binarystation.duetoday

import java.time.Clock
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** What a bill's chip says, from the number of days left until its due date. */
sealed interface DueStatus {
    data class Overdue(val days: Long) : DueStatus
    data object Today : DueStatus
    data object Tomorrow : DueStatus
    data class InDays(val days: Long) : DueStatus
}

fun dueStatus(daysLeft: Long): DueStatus = when {
    daysLeft < 0 -> DueStatus.Overdue(-daysLeft)
    daysLeft == 0L -> DueStatus.Today
    daysLeft == 1L -> DueStatus.Tomorrow
    else -> DueStatus.InDays(daysLeft)
}

/**
 * Counts the days left until a due date. The [clock] carries both the current instant and the user's time zone,
 * so tests can pin any moment in any zone.
 */
class DueCounter(private val clock: Clock) {

    /**
     * The version recreated on purpose for the demo: it counts whole days since 1 Jan 1970 by dividing
     * milliseconds by 86,400,000. Those are UTC days, so in India (UTC+5:30) "today" is still yesterday
     * from 12:00 AM to 5:29 AM.
     */
    fun daysLeftUtc(due: LocalDate): Long {
        val today = clock.millis() / DAY_MS
        return due.toEpochDay() - today
    }

    /** The fix: read today's date on the user's calendar, then count calendar days. */
    fun daysLeft(due: LocalDate): Long {
        val today = LocalDate.now(clock)
        return ChronoUnit.DAYS.between(today, due)
    }

    companion object {
        const val DAY_MS = 86_400_000L
    }
}
