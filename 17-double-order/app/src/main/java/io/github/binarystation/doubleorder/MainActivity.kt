package io.github.binarystation.doubleorder

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

class MainActivity : ComponentActivity() {
    private val viewModel: CheckoutViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Optional start mode: adb shell am start -n <app>/.MainActivity --es mode Guarded
        val startMode = PayMode.entries.find { it.name == intent.getStringExtra(EXTRA_MODE) }
        setContent {
            DoubleOrderTheme {
                val state by viewModel.state.collectAsState()
                var mode by rememberSaveable { mutableStateOf(startMode ?: PayMode.NoGuard) }
                CheckoutScreen(
                    state = state,
                    mode = mode,
                    onModeChange = { mode = it },
                    onPay = { viewModel.pay(mode) },
                )
            }
        }
    }

    companion object {
        const val EXTRA_MODE = "mode"
    }
}
