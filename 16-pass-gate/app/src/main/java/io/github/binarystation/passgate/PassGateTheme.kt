package io.github.binarystation.passgate

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Pine = Color(0xFF12372A)
val Lime = Color(0xFFC6F36B)
val Cream = Color(0xFFFBF6EC)
val Bad = Color(0xFFC4361F)

@Composable
fun PassGateTheme(content: @Composable () -> Unit) {
    val scheme = lightColorScheme(
        primary = Pine,
        onPrimary = Color.White,
        background = Cream,
        onBackground = Pine,
        surface = Cream,
        onSurface = Pine,
        onSurfaceVariant = Color(0xFF55655D),
    )
    MaterialTheme(colorScheme = scheme, content = content)
}
