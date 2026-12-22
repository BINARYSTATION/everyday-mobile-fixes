package io.github.binarystation.passgate

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Looks at what is under Home on the back stack after "Log in". */
class BackStackTest {

    @get:Rule
    val rule = createComposeRule()

    private lateinit var navController: NavHostController

    private fun logIn(fixed: Boolean) {
        rule.setContent {
            navController = rememberNavController()
            PassGateTheme { PassGateApp(startFixed = fixed, navController = navController) }
        }
        rule.onNodeWithTag("login_button").performClick()
        rule.waitForIdle()
    }

    @Test
    fun before_login_is_still_under_home() {
        logIn(fixed = false)

        rule.runOnIdle {
            assertTrue(navController.currentBackStackEntry!!.destination.hasRoute<Home>())
            assertTrue(navController.previousBackStackEntry!!.destination.hasRoute<Login>())
        }
    }

    @Test
    fun after_nothing_is_under_home() {
        logIn(fixed = true)

        rule.runOnIdle {
            assertTrue(navController.currentBackStackEntry!!.destination.hasRoute<Home>())
            assertNull(navController.previousBackStackEntry)
        }
    }
}
