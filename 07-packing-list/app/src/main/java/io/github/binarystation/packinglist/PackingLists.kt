package io.github.binarystation.packinglist

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

/**
 * The two things on the screen that are not the packing list: the trip name and the tap counter.
 *
 * Both are real Compose state. [taps] is read only inside [TapCounter], so tapping "Add item"
 * repaints that one label and nothing else. [tripName] is read in the list composables, so
 * typing a trip name recomposes the list as a side effect (see the twist in the README).
 */
@Stable
class ScreenState {
    var tripName by mutableStateOf("")
    var taps by mutableIntStateOf(0)
        private set

    fun recordTap() {
        taps += 1
    }
}

/**
 * BEFORE: the bug, recreated on purpose.
 *
 * `remember` keeps the list alive between recompositions, but it is a plain list, not Compose
 * state. `add` changes the list in place, no state object is written, so nothing tells Compose
 * to redraw and the rows stay as they were at the first composition.
 *
 * @param onItemsChanged called after every tap with a copy of the real list, so a test can read
 *   what the list holds even though the screen does not show it.
 */
@Composable
fun PackingListBuggy(
    screen: ScreenState,
    onItemsChanged: (List<String>) -> Unit = {},
) {
    val items = remember {
        mutableListOf<String>()
    }
    Column {
        OutlinedTextField(
            value = screen.tripName,
            onValueChange = { screen.tripName = it },
            label = { Text(stringResource(R.string.trip_label)) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(PackingTags.TRIP_NAME),
        )
        AddItemRow(screen) {
            items.add(Suggestions.at(items.size))
            screen.recordTap()
            onItemsChanged(items.toList())
        }
        if (items.isEmpty()) EmptyHint()
        items.forEach { item -> ItemRow(item) }
    }
}

/**
 * AFTER: the fix.
 *
 * `mutableStateListOf` is a list that Compose can observe: `add` is recorded as a state write,
 * so every composable that read the list is recomposed. Same layout, same `add` call.
 */
@Composable
fun PackingListFixed(
    screen: ScreenState,
    onItemsChanged: (List<String>) -> Unit = {},
) {
    val items = remember {
        mutableStateListOf<String>()
    }
    Column {
        OutlinedTextField(
            value = screen.tripName,
            onValueChange = { screen.tripName = it },
            label = { Text(stringResource(R.string.trip_label)) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(PackingTags.TRIP_NAME),
        )
        AddItemRow(screen) {
            items.add(Suggestions.at(items.size))
            screen.recordTap()
            onItemsChanged(items.toList())
        }
        if (items.isEmpty()) EmptyHint()
        items.forEach { item -> ItemRow(item) }
    }
}

@Composable
private fun EmptyHint() {
    Text(
        text = stringResource(R.string.empty_hint),
        color = PackingColors.Muted,
        modifier = Modifier
            .padding(top = 14.dp)
            .testTag(PackingTags.EMPTY_HINT),
    )
}
