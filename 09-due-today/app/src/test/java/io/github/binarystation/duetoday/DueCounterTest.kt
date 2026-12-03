package io.github.binarystation.duetoday

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

class DueCounterTest {

    private val india = ZoneId.of("Asia/Kolkata")
    private val newYork = ZoneId.of("America/New_York")
    private val dueDec4 = LocalDate.of(2026, 12, 4)

    private fun counterAt(at: LocalDateTime, zone: ZoneId) =
        DueCounter(Clock.fixed(at.atZone(zone).toInstant(), zone))

    @Test
    fun at1amInIndia_utcVersionSaysTomorrow_fixSaysToday() {
        val c = counterAt(LocalDateTime.of(2026, 12, 4, 1, 0), india)
        assertEquals(DueStatus.Tomorrow, dueStatus(c.daysLeftUtc(dueDec4)))
        assertEquals(DueStatus.Today, dueStatus(c.daysLeft(dueDec4)))
    }

    @Test
    fun yesterdaysBill_at1amInIndia_utcVersionSaysToday_fixSaysOverdue() {
        val c = counterAt(LocalDateTime.of(2026, 12, 4, 1, 0), india)
        val dueDec3 = LocalDate.of(2026, 12, 3)
        assertEquals(DueStatus.Today, dueStatus(c.daysLeftUtc(dueDec3)))
        assertEquals(DueStatus.Overdue(1), dueStatus(c.daysLeft(dueDec3)))
    }

    @Test
    fun boundariesInIndia() {
        // 5:29 AM IST is 11:59 PM UTC the day before; 5:30 AM IST is midnight UTC.
        val cases = listOf(
            LocalDateTime.of(2026, 12, 3, 23, 59) to (1L to 1L),
            LocalDateTime.of(2026, 12, 4, 0, 0) to (1L to 0L),
            LocalDateTime.of(2026, 12, 4, 5, 29) to (1L to 0L),
            LocalDateTime.of(2026, 12, 4, 5, 30) to (0L to 0L),
            LocalDateTime.of(2026, 12, 4, 23, 59) to (0L to 0L),
        )
        for ((at, expected) in cases) {
            val c = counterAt(at, india)
            assertEquals("UTC version at $at", expected.first, c.daysLeftUtc(dueDec4))
            assertEquals("fix at $at", expected.second, c.daysLeft(dueDec4))
        }
    }

    @Test
    fun everyMinuteOfDueDayInIndia_utcVersionIsWrongFor330Minutes() {
        var wrongUtc = 0
        var wrongFix = 0
        val start = LocalDateTime.of(2026, 12, 4, 0, 0)
        for (minute in 0 until 24 * 60) {
            val c = counterAt(start.plusMinutes(minute.toLong()), india)
            if (c.daysLeftUtc(dueDec4) != 0L) wrongUtc++
            if (c.daysLeft(dueDec4) != 0L) wrongFix++
        }
        // 330 minutes = 12:00 AM to 5:29 AM, the 5 h 30 min offset of IST.
        assertEquals(330, wrongUtc)
        assertEquals(0, wrongFix)
    }

    @Test
    fun inNewYork_utcVersionRunsADayAheadInTheEvening() {
        // 7:00 PM EST on 3 Dec is midnight UTC on 4 Dec, so the UTC version already says "today".
        val c = counterAt(LocalDateTime.of(2026, 12, 3, 19, 0), newYork)
        assertEquals(DueStatus.Today, dueStatus(c.daysLeftUtc(dueDec4)))
        assertEquals(DueStatus.Tomorrow, dueStatus(c.daysLeft(dueDec4)))
    }

    @Test
    fun inUtcBothVersionsAgree() {
        val utc = ZoneId.of("UTC")
        val start = LocalDateTime.of(2026, 12, 3, 0, 0)
        for (hour in 0 until 48) {
            val c = counterAt(start.plusHours(hour.toLong()), utc)
            assertEquals(c.daysLeft(dueDec4), c.daysLeftUtc(dueDec4))
        }
    }

    @Test
    fun dueStatusLabels() {
        assertEquals(DueStatus.Overdue(2), dueStatus(-2))
        assertEquals(DueStatus.Overdue(1), dueStatus(-1))
        assertEquals(DueStatus.Today, dueStatus(0))
        assertEquals(DueStatus.Tomorrow, dueStatus(1))
        assertEquals(DueStatus.InDays(5), dueStatus(5))
    }
}
