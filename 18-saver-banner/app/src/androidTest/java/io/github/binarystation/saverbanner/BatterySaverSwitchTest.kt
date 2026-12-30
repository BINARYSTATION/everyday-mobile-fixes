package io.github.binarystation.saverbanner

import android.os.ParcelFileDescriptor
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/** Flips the real Battery Saver switch while the app is open. Run it on an emulator. */
class BatterySaverSwitchTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private val banner = "Battery Saver is on"

    @Before
    fun startOnBatteryWithSaverOff() {
        shell("cmd battery unplug") // Battery Saver cannot be on while charging
        setSaver(false)
        waitForBanner(shown = false)
    }

    @After
    fun restore() {
        setSaver(false)
        shell("cmd battery reset")
    }

    @Test
    fun banner_followsTheSwitch_withoutRestart() {
        setSaver(true)
        waitForBanner(shown = true)
        setSaver(false)
        waitForBanner(shown = false)
    }

    @Test
    fun gotIt_hidesTheBanner_untilTheNextTime() {
        setSaver(true)
        waitForBanner(shown = true)
        rule.onNodeWithText("Got it").performClick()
        waitForBanner(shown = false)
        setSaver(false)
        rule.waitUntil(TIMEOUT) { rule.onAllNodesWithText("OFF").fetchSemanticsNodes().isNotEmpty() }
        setSaver(true)
        waitForBanner(shown = true)
    }

    private fun waitForBanner(shown: Boolean) = rule.waitUntil(TIMEOUT) {
        rule.onAllNodesWithText(banner).fetchSemanticsNodes().isNotEmpty() == shown
    }

    private fun setSaver(on: Boolean) = shell("cmd power set-mode ${if (on) 1 else 0}")

    /** Reads the output to the end, so the command has finished when this returns. */
    private fun shell(command: String) {
        val output = InstrumentationRegistry.getInstrumentation().uiAutomation.executeShellCommand(command)
        ParcelFileDescriptor.AutoCloseInputStream(output).use { it.readBytes() }
    }

    private companion object {
        const val TIMEOUT = 5_000L
    }
}
