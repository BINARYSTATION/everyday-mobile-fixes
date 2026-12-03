package io.github.binarystation.duetoday

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** The app's palette. Background must stay equal to windowBackground in themes.xml. */
object DueColors {
    val Background = Color(0xFF101418)
    val Surface = Color(0xFF1B2128)
    val Mint = Color(0xFF5FE0B5)
    val Amber = Color(0xFFFFC857)
    val Coral = Color(0xFFFF8A80)
    val Paper = Color(0xFFF1F4F8)
    val Muted = Color(0xFF94A0AE)
}

private val DueColorScheme = darkColorScheme(
    primary = DueColors.Mint,
    onPrimary = DueColors.Background,
    background = DueColors.Background,
    onBackground = DueColors.Paper,
    surface = DueColors.Surface,
    onSurface = DueColors.Paper,
    surfaceVariant = DueColors.Surface,
    onSurfaceVariant = DueColors.Muted,
    outline = DueColors.Muted.copy(alpha = 0.5f),
)

@Composable
fun DueTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = DueColorScheme, content = content)
}
