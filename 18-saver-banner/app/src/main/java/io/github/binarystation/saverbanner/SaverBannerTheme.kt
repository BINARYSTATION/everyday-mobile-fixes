package io.github.binarystation.saverbanner

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Night = Color(0xFF10141F)
val Panel = Color(0xFF1C2333)
val Paper = Color(0xFFF4F1E8)
val Amber = Color(0xFFFFB020)
val Mint = Color(0xFF5BE0A0)

@Composable
fun SaverBannerTheme(content: @Composable () -> Unit) {
    val scheme = darkColorScheme(
        primary = Paper,
        onPrimary = Night,
        background = Night,
        onBackground = Paper,
        surface = Panel,
        onSurface = Paper,
        onSurfaceVariant = Color(0xFFB4BCCD),
    )
    MaterialTheme(colorScheme = scheme, content = content)
}
