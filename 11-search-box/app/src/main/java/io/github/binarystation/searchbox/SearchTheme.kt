package io.github.binarystation.searchbox

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** The app's palette. Background must stay equal to windowBackground in themes.xml. */
object SearchColors {
    val Background = Color(0xFF101418)
    val Surface = Color(0xFF1B2128)
    val Mint = Color(0xFF5FE0B5)
    val Amber = Color(0xFFFFC857)
    val Coral = Color(0xFFFF8A80)
    val Paper = Color(0xFFF1F4F8)
    val Muted = Color(0xFF94A0AE)
}

private val SearchColorScheme = darkColorScheme(
    primary = SearchColors.Amber,
    onPrimary = SearchColors.Background,
    background = SearchColors.Background,
    onBackground = SearchColors.Paper,
    surface = SearchColors.Surface,
    onSurface = SearchColors.Paper,
    surfaceVariant = SearchColors.Surface,
    onSurfaceVariant = SearchColors.Muted,
    outline = SearchColors.Muted.copy(alpha = 0.5f),
)

@Composable
fun SearchTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = SearchColorScheme, content = content)
}
