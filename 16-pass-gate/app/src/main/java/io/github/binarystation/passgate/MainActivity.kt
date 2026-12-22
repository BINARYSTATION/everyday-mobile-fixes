package io.github.binarystation.passgate

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Optional start mode: adb shell am start -n <app>/.MainActivity --es mode after
        val startFixed = intent.getStringExtra(EXTRA_MODE) == MODE_AFTER
        setContent {
            PassGateTheme {
                PassGateApp(startFixed = startFixed)
            }
        }
    }

    private companion object {
        const val EXTRA_MODE = "mode"
        const val MODE_AFTER = "after"
    }
}
