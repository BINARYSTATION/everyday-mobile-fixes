package io.github.binarystation.passgate

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

/** Made-up member name, filled in so the demo needs no typing. */
const val DEMO_NAME = "Alex"

@Composable
fun PassGateApp(
    startFixed: Boolean = false,
    navController: NavHostController = rememberNavController(),
) {
    var fixed by rememberSaveable { mutableStateOf(startFixed) }
    var name by rememberSaveable { mutableStateOf(DEMO_NAME) }

    NavHost(navController = navController, startDestination = Login) {
        composable<Login> {
            LoginScreen(
                fixed = fixed,
                onFixedChange = { fixed = it },
                name = name,
                onNameChange = { name = it },
                onLogIn = { openHome(navController, fixed) },
            )
        }
        composable<Home> {
            HomeScreen(name = name.trim(), fixed = fixed)
        }
    }
}
