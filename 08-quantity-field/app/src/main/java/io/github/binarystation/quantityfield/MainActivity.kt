package io.github.binarystation.quantityfield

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
        // adb shell am start -n <package>/.MainActivity --ez fixed true --es text 0
        val startFixed = intent.getBooleanExtra(EXTRA_FIXED, false)
        val startText = intent.getStringExtra(EXTRA_TEXT) ?: DEFAULT_TEXT
        // Dark bars with light icons, drawn over the app's own background.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
        )
        setContent {
            QuantityTheme {
                QuantityApp(startFixed = startFixed, startText = startText)
            }
        }
    }

    companion object {
        /** Boolean extra: start in AFTER mode (the field uses parseQuantity). */
        const val EXTRA_FIXED = "fixed"

        /** String extra: the text the Quantity field starts with. */
        const val EXTRA_TEXT = "text"

        const val DEFAULT_TEXT = "3"
    }
}
