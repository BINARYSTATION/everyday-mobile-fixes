package io.github.binarystation.packinglist

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** Test tags shared by the screen and the UI tests. */
object PackingTags {
    const val TRIP_NAME = "trip-name"
    const val ADD_ITEM = "add-item"
    const val TAP_COUNT = "tap-count"
    const val ITEM_ROW = "item-row"
    const val EMPTY_HINT = "empty-hint"
    const val MODE_SWITCH = "mode-switch"
}

/**
 * The app: one screen and the BEFORE / AFTER switch. Flipping the switch starts a fresh screen
 * (empty list, empty trip name), so each mode starts the way a user would open it.
 */
@Composable
fun PackingApp(startFixed: Boolean) {
    var fixed by rememberSaveable { mutableStateOf(startFixed) }
    key(fixed) {
        PackingScreen(fixed = fixed, onFixedChange = { fixed = it })
    }
}

/**
 * A packing list for a weekend trip.
 *
 * @param fixed false shows [PackingListBuggy], true shows [PackingListFixed].
 * @param onItemsChanged called after every "Add item" tap with a copy of the real list. Empty in
 *   the app; the UI tests use it to read what the list holds.
 */
@Composable
fun PackingScreen(
    fixed: Boolean,
    onFixedChange: (Boolean) -> Unit,
    onItemsChanged: (List<String>) -> Unit = {},
) {
    val screen = remember { ScreenState() }
    val accent = if (fixed) PackingColors.Leaf else PackingColors.Coral
    // Surface also sets the default text color for everything inside it.
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
    ) {
        Column(
            modifier = Modifier
                .safeDrawingPadding()
                .padding(horizontal = 16.dp),
        ) {
            Header()
            ModeCard(fixed = fixed, accent = accent, onChange = onFixedChange)
            Box(Modifier.padding(top = 10.dp)) {
                if (fixed) {
                    PackingListFixed(screen, onItemsChanged)
                } else {
                    PackingListBuggy(screen, onItemsChanged)
                }
            }
        }
    }
}

@Composable
private fun Header() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 4.dp),
    ) {
        Text(
            text = stringResource(R.string.title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = stringResource(R.string.subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Shows which mode is on and lets you flip it. */
@Composable
private fun ModeCard(fixed: Boolean, accent: Color, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = stringResource(if (fixed) R.string.mode_after else R.string.mode_before),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = accent,
            )
            Text(
                text = stringResource(if (fixed) R.string.mode_after_detail else R.string.mode_before_detail),
                style = MaterialTheme.typography.titleSmall,
                fontFamily = FontFamily.Monospace,
            )
        }
        Switch(
            checked = fixed,
            onCheckedChange = onChange,
            modifier = Modifier.testTag(PackingTags.MODE_SWITCH),
        )
    }
}

/**
 * The "Add item" button and the tap counter. Not inline on purpose: the counter reads
 * [ScreenState.taps] in its own scope, so a tap repaints the counter and never the list.
 */
@Composable
internal fun AddItemRow(screen: ScreenState, onAdd: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Button(onClick = onAdd, modifier = Modifier.testTag(PackingTags.ADD_ITEM)) {
            Text(stringResource(R.string.add_item))
        }
        TapCounter(screen)
    }
}

@Composable
private fun TapCounter(screen: ScreenState) {
    Text(
        text = stringResource(R.string.tap_count, screen.taps),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.testTag(PackingTags.TAP_COUNT),
    )
}

/** One packed item. */
@Composable
internal fun ItemRow(text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp)
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag(PackingTags.ITEM_ROW),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(12.dp)
                .background(PackingColors.Gold, RoundedCornerShape(3.dp)),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(start = 14.dp),
        )
    }
}
