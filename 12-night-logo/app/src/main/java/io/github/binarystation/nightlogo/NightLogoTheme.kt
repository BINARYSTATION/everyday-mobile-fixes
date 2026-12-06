package io.github.binarystation.nightlogo

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** The plain palette of the current theme, for the contrast numbers on screen. */
val LocalPalette = staticCompositionLocalOf { Palette.Light }

private fun Long.toColor() = Color(this.toInt())

@Composable
fun NightLogoTheme(
    dark: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val p = if (dark) Palette.Dark else Palette.Light
    val base = if (dark) darkColorScheme() else lightColorScheme()
    val scheme = base.copy(
        primary = p.accent.toColor(),
        background = p.background.toColor(),
        onBackground = p.onSurface.toColor(),
        surface = p.surface.toColor(),
        onSurface = p.onSurface.toColor(),
        onSurfaceVariant = p.muted.toColor(),
        error = p.bad.toColor(),
        tertiary = p.good.toColor(),
    )
    CompositionLocalProvider(LocalPalette provides p) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
