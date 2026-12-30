package io.github.binarystation.saverbanner

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BannerStateTest {
    @Test
    fun saverOff_noBanner() {
        assertFalse(BannerState(saverOn = false).visible)
    }

    @Test
    fun saverOnAtStart_showsBanner() {
        assertTrue(BannerState(saverOn = true).visible)
    }

    @Test
    fun saverSwitchedOnLater_showsBanner() {
        assertTrue(BannerState(saverOn = false).onSaverChanged(true).visible)
    }

    @Test
    fun saverSwitchedOff_hidesBanner() {
        assertFalse(BannerState(saverOn = true).onSaverChanged(false).visible)
    }

    @Test
    fun dismissed_staysHiddenWhenTheSameValueComesAgain() {
        val dismissed = BannerState(saverOn = true).onDismiss()
        assertFalse(dismissed.visible)
        assertEquals(dismissed, dismissed.onSaverChanged(true))
    }

    @Test
    fun dismissed_comesBackAfterSaverGoesOffAndOn() {
        val state = BannerState(saverOn = true).onDismiss().onSaverChanged(false).onSaverChanged(true)
        assertTrue(state.visible)
    }
}
