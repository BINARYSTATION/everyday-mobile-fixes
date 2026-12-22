package io.github.binarystation.passgate

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.lifecycle.Lifecycle
import androidx.test.espresso.Espresso
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test

/** The real Activity and the real system Back key, on a device or emulator. */
class BackFromHomeTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private fun logIn(mode: String) {
        rule.onNodeWithTag(mode).performClick()
        rule.onNodeWithTag("login_button").performClick()
        rule.onNodeWithTag("home_screen").assertIsDisplayed()
    }

    @Test
    fun before_back_from_home_shows_login_again() {
        logIn("mode_before")

        Espresso.pressBackUnconditionally()
        rule.waitForIdle()

        rule.onNodeWithTag("login_screen").assertIsDisplayed()
        rule.onNodeWithTag("home_screen").assertDoesNotExist()
        assertEquals(Lifecycle.State.RESUMED, rule.activityRule.scenario.state)
    }

    @Test
    fun after_back_from_home_leaves_the_app() {
        logIn("mode_after")

        Espresso.pressBackUnconditionally()

        // Depending on how it was started, the Activity is finished or moved to the back.
        rule.waitUntil(5_000) { rule.activityRule.scenario.state != Lifecycle.State.RESUMED }
        assertNotEquals(Lifecycle.State.RESUMED, rule.activityRule.scenario.state)
    }
}
