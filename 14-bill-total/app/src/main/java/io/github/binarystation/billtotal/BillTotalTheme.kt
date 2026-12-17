package io.github.binarystation.billtotal

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Accent = Color(0xFF2F6BFF)
val Bad = Color(0xFFC62828)
val Good = Color(0xFF1B7F4B)

@Composable
fun BillTotalTheme(content: @Composable () -> Unit) {
    val scheme = lightColorScheme(
        primary = Accent,
        secondaryContainer = Color(0xFFDCE6FF),
        onSecondaryContainer = Color(0xFF0B2A73),
        background = Color(0xFFF4F6FA),
        surface = Color.White,
        onSurface = Color(0xFF111827),
        onSurfaceVariant = Color(0xFF5B6472),
        error = Bad,
        tertiary = Good,
    )
    MaterialTheme(colorScheme = scheme, content = content)
}
