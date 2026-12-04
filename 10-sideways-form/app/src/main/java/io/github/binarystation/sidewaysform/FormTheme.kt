package io.github.binarystation.sidewaysform

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** The app's palette. Background must stay equal to windowBackground in themes.xml. */
object FormColors {
    val Background = Color(0xFF101418)
    val Surface = Color(0xFF1B2128)
    val Mint = Color(0xFF5FE0B5)
    val Amber = Color(0xFFFFC857)
    val Coral = Color(0xFFFF8A80)
    val Paper = Color(0xFFF1F4F8)
    val Muted = Color(0xFF94A0AE)
}

private val FormColorScheme = darkColorScheme(
    primary = FormColors.Amber,
    onPrimary = FormColors.Background,
    background = FormColors.Background,
    onBackground = FormColors.Paper,
    surface = FormColors.Surface,
    onSurface = FormColors.Paper,
    surfaceVariant = FormColors.Surface,
    onSurfaceVariant = FormColors.Muted,
    outline = FormColors.Muted.copy(alpha = 0.5f),
)

@Composable
fun FormTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = FormColorScheme, content = content)
}
