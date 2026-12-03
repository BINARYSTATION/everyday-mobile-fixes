package io.github.binarystation.duetoday

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** One demo moment around midnight on 4 Dec 2026, read as a wall-clock time in the phone's time zone. */
data class DemoTime(val key: String, val label: String, val at: LocalDateTime)

val DEMO_TIMES = listOf(
    DemoTime("23:59", "3 Dec, 11:59 PM", LocalDateTime.of(2026, 12, 3, 23, 59)),
    DemoTime("00:00", "12:00 AM", LocalDateTime.of(2026, 12, 4, 0, 0)),
    DemoTime("01:00", "1:00 AM", LocalDateTime.of(2026, 12, 4, 1, 0)),
    DemoTime("05:29", "5:29 AM", LocalDateTime.of(2026, 12, 4, 5, 29)),
    DemoTime("05:30", "5:30 AM", LocalDateTime.of(2026, 12, 4, 5, 30)),
)

/** Made-up bills for the demo. */
data class Bill(val name: String, val amount: String, val due: LocalDate)

private val BILLS = listOf(
    Bill("Electricity", "₹1,240", LocalDate.of(2026, 12, 4)),
    Bill("Mobile recharge", "₹299", LocalDate.of(2026, 12, 5)),
    Bill("Water", "₹180", LocalDate.of(2026, 12, 3)),
)

private val CLOCK_FORMAT = DateTimeFormatter.ofPattern("EEE d MMM, h:mm a z", Locale.US)
private val DUE_FORMAT = DateTimeFormatter.ofPattern("EEE d MMM", Locale.US)

@Composable
fun DueApp(startFixed: Boolean, startTime: String) {
    var fixed by rememberSaveable { mutableStateOf(startFixed) }
    var timeKey by rememberSaveable {
        mutableStateOf(DEMO_TIMES.firstOrNull { it.key == startTime }?.key ?: MainActivity.DEFAULT_TIME)
    }
    val demo = DEMO_TIMES.first { it.key == timeKey }
    val zone = remember { ZoneId.systemDefault() }
    val clock = Clock.fixed(demo.at.atZone(zone).toInstant(), zone)
    val counter = DueCounter(clock)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DueColors.Background)
            .safeDrawingPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = stringResource(R.string.title),
            fontSize = 34.sp,
            fontWeight = FontWeight.Bold,
            color = DueColors.Paper,
        )
        Text(
            text = stringResource(R.string.clock_label, clock.instant().atZone(zone).format(CLOCK_FORMAT)),
            fontSize = 17.sp,
            color = DueColors.Amber,
            fontWeight = FontWeight.SemiBold,
        )
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            DEMO_TIMES.forEach { t ->
                FilterChip(
                    selected = t.key == timeKey,
                    onClick = { timeKey = t.key },
                    label = { Text(t.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DueColors.Amber,
                        selectedLabelColor = DueColors.Background,
                    ),
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Switch(checked = fixed, onCheckedChange = { fixed = it })
            Spacer(Modifier.width(12.dp))
            Text(
                text = stringResource(if (fixed) R.string.mode_after else R.string.mode_before),
                fontSize = 14.sp,
                color = if (fixed) DueColors.Mint else DueColors.Coral,
            )
        }
        BILLS.forEach { bill ->
            val days = if (fixed) counter.daysLeft(bill.due) else counter.daysLeftUtc(bill.due)
            BillCard(bill = bill, status = dueStatus(days))
        }
        Spacer(Modifier.height(4.dp))
        Text(text = stringResource(R.string.footer), fontSize = 12.sp, color = DueColors.Muted)
    }
}

@Composable
private fun BillCard(bill: Bill, status: DueStatus) {
    Surface(
        color = DueColors.Surface,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(bill.name, fontSize = 19.sp, fontWeight = FontWeight.SemiBold, color = DueColors.Paper)
                Text(
                    text = bill.amount + "  ·  " + stringResource(R.string.due_on, bill.due.format(DUE_FORMAT)),
                    fontSize = 14.sp,
                    color = DueColors.Muted,
                )
            }
            StatusChip(status)
        }
    }
}

@Composable
private fun StatusChip(status: DueStatus) {
    val (text, color) = when (status) {
        is DueStatus.Overdue -> (
            if (status.days == 1L) stringResource(R.string.status_overdue_one)
            else stringResource(R.string.status_overdue_many, status.days.toInt())
            ) to DueColors.Coral
        DueStatus.Today -> stringResource(R.string.status_today) to DueColors.Amber
        DueStatus.Tomorrow -> stringResource(R.string.status_tomorrow) to DueColors.Mint
        is DueStatus.InDays -> stringResource(R.string.status_in_days, status.days.toInt()) to DueColors.Muted
    }
    Text(
        text = text,
        color = DueColors.Background,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .background(color, RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 6.dp),
    )
}
