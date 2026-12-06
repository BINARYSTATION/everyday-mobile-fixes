package io.github.binarystation.nightlogo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Status and navigation bar icons follow the phone theme (dark icons in light mode and back).
        enableEdgeToEdge()
        setContent {
            NightLogoTheme {
                NightLogoScreen()
            }
        }
    }
}
