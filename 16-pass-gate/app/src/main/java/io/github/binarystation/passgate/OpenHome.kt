package io.github.binarystation.passgate

import androidx.navigation.NavController

/** Called by the "Log in" button. [fixed] picks the AFTER navigation. */
fun openHome(navController: NavController, fixed: Boolean) {
    if (!fixed) {
        // BEFORE: Login stays on the back stack, under Home.
        navController.navigate(Home)
    } else {
        // AFTER: Login is popped on the way to Home.
        navController.navigate(Home) {
            popUpTo<Login> { inclusive = true }
        }
    }
}
