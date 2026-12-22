package io.github.binarystation.dayorder

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Optional start length for screenshots:
        // adb shell am start -n <app>/.MainActivity --es days 9
        val start = parseDays(intent.getStringExtra(EXTRA_DAYS))
        setContent {
            DayOrderTheme {
                DayOrderScreen(startDays = start)
            }
        }
    }

    private companion object {
        const val EXTRA_DAYS = "days"
    }
}

/** "9" -> 9; anything missing, invalid or outside MIN_DAYS..MAX_DAYS falls back to 12 days. */
fun parseDays(text: String?): Int {
    val days = text?.trim()?.toIntOrNull() ?: return DEFAULT_DAYS
    return if (days in MIN_DAYS..MAX_DAYS) days else DEFAULT_DAYS
}
