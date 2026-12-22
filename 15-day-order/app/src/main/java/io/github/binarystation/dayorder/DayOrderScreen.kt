package io.github.binarystation.dayorder

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DayOrderScreen(startDays: Int) {
    var days by rememberSaveable { mutableIntStateOf(startDays) }
    val titles = planTitles(days)
    val before = beforeOrder(titles)
    val after = afterOrder(titles)

    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = stringResource(R.string.title),
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
            )
            DaysRow(
                days = days,
                onRemove = { days = DaysStepper.remove(days) },
                onAdd = { days = DaysStepper.add(days) },
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OrderCard(
                    label = stringResource(R.string.before_label),
                    caption = stringResource(R.string.before_caption),
                    labelColor = MaterialTheme.colorScheme.error,
                    order = before,
                    markMisplaced = true,
                    tagPrefix = "before",
                    modifier = Modifier.weight(1f),
                )
                OrderCard(
                    label = stringResource(R.string.after_label),
                    caption = stringResource(R.string.after_caption),
                    labelColor = MaterialTheme.colorScheme.tertiary,
                    order = after,
                    markMisplaced = false,
                    tagPrefix = "after",
                    modifier = Modifier.weight(1f),
                )
            }
            Text(
                text = stringResource(R.string.footer),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 15.sp,
            )
        }
    }
}

@Composable
private fun DaysRow(days: Int, onRemove: () -> Unit, onAdd: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = stringResource(R.string.days_label),
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f),
        )
        FilledTonalButton(onClick = onRemove, modifier = Modifier.size(48.dp).testTag("minus_days")) {
            Text("-", fontSize = 22.sp)
        }
        Text(
            text = days.toString(),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 16.dp).testTag("days_count"),
        )
        FilledTonalButton(onClick = onAdd, modifier = Modifier.size(48.dp).testTag("plus_days")) {
            Text("+", fontSize = 22.sp)
        }
    }
}

@Composable
private fun OrderCard(
    label: String,
    caption: String,
    labelColor: Color,
    order: List<String>,
    markMisplaced: Boolean,
    tagPrefix: String,
    modifier: Modifier = Modifier,
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier,
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text(text = label, color = labelColor, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text(text = caption, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
            Spacer(Modifier.height(10.dp))
            order.forEachIndexed { index, title ->
                val wrongPlace = markMisplaced && title != "Day ${index + 1}"
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                    Text(
                        text = "${index + 1}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 14.sp,
                        modifier = Modifier.width(26.dp),
                    )
                    Text(
                        text = title,
                        color = if (wrongPlace) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                        fontSize = 20.sp,
                        fontWeight = if (wrongPlace) FontWeight.Bold else FontWeight.Medium,
                        modifier = Modifier.testTag("${tagPrefix}_row_${index + 1}"),
                    )
                }
            }
        }
    }
}
