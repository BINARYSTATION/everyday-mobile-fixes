package io.github.binarystation.packinglist

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.Snapshot
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Proves the cause on the JVM, with no UI: Compose recomposes only for state objects whose value
 * changed. [changedStates] counts how many state objects a block of code changed, which is what
 * the apply observer hands to the recomposer. Zero changed states means zero recompositions.
 */
class StateObservationTest {

    private fun changedStates(block: () -> Unit): Int {
        var changed = 0
        val handle = Snapshot.registerApplyObserver { states, _ -> changed += states.size }
        try {
            Snapshot.withMutableSnapshot(block)
        } finally {
            handle.dispose()
        }
        return changed
    }

    @Test
    fun rememberedPlainList_add_changesNoState() {
        val items = mutableListOf<String>() // what `remember { mutableListOf() }` hands back

        val changed = changedStates { items.add("Passport") }

        assertEquals(0, changed)
        assertEquals(listOf("Passport"), items)
    }

    @Test
    fun plainListInState_add_changesNoState() {
        val items = mutableStateOf(mutableListOf<String>())

        val changed = changedStates { items.value.add("Passport") }

        assertEquals(0, changed)
        assertEquals(listOf("Passport"), items.value) // the list did change, nobody was told
    }

    @Test
    fun plainListInState_assigningTheSameListBack_changesNoState() {
        val items = mutableStateOf(mutableListOf<String>())

        val changed = changedStates {
            items.value.add("Passport")
            items.value = items.value
        }

        assertEquals(0, changed)
    }

    @Test
    fun plainListInState_assigningACopy_changesTheState() {
        val items = mutableStateOf(listOf<String>())

        val changed = changedStates { items.value = items.value + "Passport" }

        assertEquals(1, changed)
        assertEquals(listOf("Passport"), items.value)
    }

    @Test
    fun mutableStateListOf_add_changesTheListState() {
        val items = mutableStateListOf<String>()

        val changed = changedStates { items.add("Passport") }

        assertEquals(1, changed)
        assertEquals(listOf("Passport"), items.toList())
    }

    @Test
    fun mutableStateListOf_threeAdds_inThreeSnapshots_countThree() {
        val items = mutableStateListOf<String>()

        val changed = (0..2).sumOf { changedStates { items.add(Suggestions.at(it)) } }

        assertEquals(3, changed)
        assertEquals(3, items.size)
    }
}
