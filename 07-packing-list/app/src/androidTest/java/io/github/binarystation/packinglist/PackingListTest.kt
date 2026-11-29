package io.github.binarystation.packinglist

import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Proves the bug and the fix on the real screen: tap "Add item" three times, then count the rows
 * that are on screen and compare with what the list really holds.
 */
@RunWith(AndroidJUnit4::class)
class PackingListTest {

    @get:Rule
    val rule = createComposeRule()

    private val packed = listOf("Passport", "Charger", "Sunscreen")

    @Test
    fun before_threeTaps_listHoldsThreeItems_screenShowsNone() {
        val lists = runScreen(fixed = false)

        Log.i(TAG, "BEFORE list after 3 taps = ${lists.last()}, rows on screen = ${rows()}")
        assertEquals(packed, lists.last())
        rule.onNodeWithTag(PackingTags.TAP_COUNT).assertTextEquals("Taps: 3")
        rule.onAllNodesWithTag(PackingTags.ITEM_ROW).assertCountEquals(0)
        rule.onNodeWithTag(PackingTags.EMPTY_HINT).assertTextEquals("Nothing packed yet")
    }

    @Test
    fun before_typingATripName_makesTheMissingItemsAppear() {
        runScreen(fixed = false)
        rule.onAllNodesWithTag(PackingTags.ITEM_ROW).assertCountEquals(0)

        rule.onNodeWithTag(PackingTags.TRIP_NAME).performTextInput("Goa")

        Log.i(TAG, "BEFORE after typing a trip name: rows on screen = ${rows()}")
        rule.onAllNodesWithTag(PackingTags.ITEM_ROW).assertCountEquals(3)
    }

    @Test
    fun after_threeTaps_screenShowsAllThreeItems() {
        val lists = runScreen(fixed = true)

        Log.i(TAG, "AFTER list after 3 taps = ${lists.last()}, rows on screen = ${rows()}")
        assertEquals(packed, lists.last())
        rule.onNodeWithTag(PackingTags.TAP_COUNT).assertTextEquals("Taps: 3")
        rule.onAllNodesWithTag(PackingTags.ITEM_ROW).assertCountEquals(3)
        rule.onAllNodesWithTag(PackingTags.EMPTY_HINT).assertCountEquals(0)
    }

    /** The five ways to "add an item" side by side: how many rows each one shows after 3 taps. */
    @Test
    fun fiveWaysToAddAnItem_rowsOnScreenAfterThreeTaps() {
        rule.setContent {
            Column {
                Way.entries.forEach { way -> WayDemo(way) }
            }
        }
        Way.entries.forEach { way ->
            repeat(3) { rule.onNodeWithTag(way.addTag).performClick() }
        }
        rule.waitForIdle()
        val rowsByWay = Way.entries.associate { way ->
            way.label to rule.onAllNodesWithTag(way.rowTag).fetchSemanticsNodes().size
        }
        Log.i(TAG, "rows after 3 taps by way: $rowsByWay")

        assertEquals(0, rowsByWay.getValue(Way.REMEMBERED_LIST_ADD.label))
        assertEquals(0, rowsByWay.getValue(Way.PLAIN_LIST_ADD.label))
        assertEquals(0, rowsByWay.getValue(Way.PLAIN_LIST_ADD_THEN_ASSIGN_SAME.label))
        assertEquals(3, rowsByWay.getValue(Way.NEW_COPY.label))
        assertEquals(3, rowsByWay.getValue(Way.STATE_LIST.label))
    }

    /** Opens the real screen and taps "Add item" three times. Returns the list after each tap. */
    private fun runScreen(fixed: Boolean): List<List<String>> {
        val lists = mutableListOf<List<String>>()
        rule.setContent {
            PackingTheme {
                PackingScreen(fixed = fixed, onFixedChange = {}, onItemsChanged = { lists += it })
            }
        }
        repeat(3) { rule.onNodeWithTag(PackingTags.ADD_ITEM).performClick() }
        rule.waitForIdle()
        return lists
    }

    private fun rows(): Int = rule.onAllNodesWithTag(PackingTags.ITEM_ROW).fetchSemanticsNodes().size

    private companion object {
        const val TAG = "PackingListTest"
    }
}

/** The ways compared in the twist, for comparison only; the app uses the first and the last. */
private enum class Way(val label: String) {
    REMEMBERED_LIST_ADD("remember { mutableListOf() } + add"),
    PLAIN_LIST_ADD("mutableStateOf(mutableListOf()) + add"),
    PLAIN_LIST_ADD_THEN_ASSIGN_SAME("add, then assign the same list back"),
    NEW_COPY("mutableStateOf(listOf()) + items = items + item"),
    STATE_LIST("mutableStateListOf() + add");

    val addTag: String get() = "add-$name"
    val rowTag: String get() = "row-$name"
}

/** One button and the rows of one list, packed the way [way] says. */
@Composable
private fun WayDemo(way: Way) {
    val remembered = remember { mutableListOf<String>() }
    var plain by remember { mutableStateOf(mutableListOf<String>()) }
    var copy by remember { mutableStateOf(listOf<String>()) }
    val observable = remember { mutableStateListOf<String>() }

    val shown: List<String> = when (way) {
        Way.REMEMBERED_LIST_ADD -> remembered
        Way.PLAIN_LIST_ADD, Way.PLAIN_LIST_ADD_THEN_ASSIGN_SAME -> plain
        Way.NEW_COPY -> copy
        Way.STATE_LIST -> observable
    }
    Column {
        Button(
            modifier = Modifier.testTag(way.addTag),
            onClick = {
                val next = Suggestions.at(shown.size)
                when (way) {
                    Way.REMEMBERED_LIST_ADD -> remembered.add(next)
                    Way.PLAIN_LIST_ADD -> plain.add(next)
                    Way.PLAIN_LIST_ADD_THEN_ASSIGN_SAME -> {
                        plain.add(next)
                        plain = plain
                    }
                    Way.NEW_COPY -> copy = copy + next
                    Way.STATE_LIST -> observable.add(next)
                }
            },
        ) { Text(way.label) }
        shown.forEach { item -> Text(item, modifier = Modifier.testTag(way.rowTag)) }
    }
}
