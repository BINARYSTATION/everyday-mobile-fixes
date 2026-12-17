package io.github.binarystation.billtotal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Optional start order for screenshots, one count per menu item:
        // adb shell am start -n <app>/.MainActivity --es order 0,0,3
        val start = parseOrder(intent.getStringExtra(EXTRA_ORDER))
        setContent {
            BillTotalTheme {
                BillTotalScreen(startQuantities = start)
            }
        }
    }

    private companion object {
        const val EXTRA_ORDER = "order"
    }
}

/** "1,1,0" -> [1, 1, 0]; anything missing or invalid falls back to one coffee and one muffin. */
fun parseOrder(text: String?): List<Int> {
    val default = listOf(1, 1, 0)
    val parts = text?.split(",")?.map { it.trim().toIntOrNull() } ?: return default
    if (parts.size != Menu.size || parts.any { it == null || it < 0 }) return default
    return parts.map { it!! }
}
