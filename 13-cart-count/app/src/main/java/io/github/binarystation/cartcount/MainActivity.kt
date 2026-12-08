package io.github.binarystation.cartcount

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Optional start count for screenshots: adb shell am start -n <app>/.MainActivity --ei count 1
        val start = intent.getIntExtra(EXTRA_COUNT, 1).coerceAtLeast(0)
        setContent {
            CartCountTheme {
                CartCountScreen(startCount = start)
            }
        }
    }

    private companion object {
        const val EXTRA_COUNT = "count"
    }
}
