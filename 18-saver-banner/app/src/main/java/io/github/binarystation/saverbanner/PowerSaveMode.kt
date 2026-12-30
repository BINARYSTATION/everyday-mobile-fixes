package io.github.binarystation.saverbanner

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.PowerManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

/** True while Battery Saver is on. Updates when the user switches it, with no restart. */
@Composable
fun rememberPowerSaveMode(): Boolean {
    val context = LocalContext.current
    val power = remember(context) { context.getSystemService(PowerManager::class.java) }
    var saverOn by remember(power) { mutableStateOf(power.isPowerSaveMode) }

    DisposableEffect(context, power) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                saverOn = power.isPowerSaveMode
            }
        }
        // Android sends this broadcast only to receivers registered in code, not in the manifest.
        ContextCompat.registerReceiver(
            context,
            receiver,
            IntentFilter(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED),
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        // Read once more: the switch may have moved just before the receiver was ready.
        saverOn = power.isPowerSaveMode
        onDispose { context.unregisterReceiver(receiver) }
    }
    return saverOn
}
