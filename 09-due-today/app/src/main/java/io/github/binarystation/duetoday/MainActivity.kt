package io.github.binarystation.duetoday

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // For scripted runs:
        // adb shell am start -n <package>/.MainActivity --ez fixed true --es time 01:00
        val startFixed = intent.getBooleanExtra(EXTRA_FIXED, false)
        val startTime = intent.getStringExtra(EXTRA_TIME) ?: DEFAULT_TIME
        // Dark bars with light icons, drawn over the app's own background.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
        )
        setContent {
            DueTheme {
                DueApp(startFixed = startFixed, startTime = startTime)
            }
        }
    }

    companion object {
        /** Boolean extra: start in AFTER mode (days counted on the phone's calendar). */
        const val EXTRA_FIXED = "fixed"

        /** String extra: the demo clock time on 4 Dec 2026, one of [DEMO_TIMES], e.g. "01:00". */
        const val EXTRA_TIME = "time"

        const val DEFAULT_TIME = "01:00"
    }
}
