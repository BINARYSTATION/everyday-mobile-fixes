package io.github.binarystation.doubleorder

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Navy = Color(0xFF16324F)
val DuckYellow = Color(0xFFFFC928)
val BathBlue = Color(0xFFE3F1FA)
val Bad = Color(0xFFC93A2B)
val Good = Color(0xFF1E7A55)
val Halfway = Color(0xFF8A5A00)

@Composable
fun DoubleOrderTheme(content: @Composable () -> Unit) {
    val scheme = lightColorScheme(
        primary = Navy,
        onPrimary = Color.White,
        background = BathBlue,
        onBackground = Navy,
        surface = Color.White,
        onSurface = Navy,
        onSurfaceVariant = Color(0xFF4A6075),
    )
    MaterialTheme(colorScheme = scheme, content = content)
}
