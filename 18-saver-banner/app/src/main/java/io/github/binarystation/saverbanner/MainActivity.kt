package io.github.binarystation.saverbanner

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toArgb

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bars = SystemBarStyle.dark(Night.toArgb())
        enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
        setContent {
            SaverBannerTheme {
                val saverOn = rememberPowerSaveMode()
                var state by remember { mutableStateOf(BannerState(saverOn)) }
                LaunchedEffect(saverOn) { state = state.onSaverChanged(saverOn) }
                SlowAppScreen(
                    state = state,
                    onDismiss = { state = state.onDismiss() },
                    onOpenSettings = ::openBatterySaverSettings,
                )
            }
        }
    }

    /** Some phones have no such page, so fall back to the main Settings screen. */
    private fun openBatterySaverSettings() {
        try {
            startActivity(Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS))
        } catch (_: ActivityNotFoundException) {
            startActivity(Intent(Settings.ACTION_SETTINGS))
        }
    }
}
