package io.github.binarystation.nightlogo

/**
 * The app's two color sets as plain ARGB numbers, so the contrast checks run as JVM unit tests
 * with no Android or Compose classes. NightLogoTheme turns them into Material color schemes.
 */
data class Palette(
    val background: Long,
    val surface: Long,
    val onSurface: Long,
    val muted: Long,
    val accent: Long,
    val bad: Long,
    val good: Long,
) {
    companion object {
        val Light = Palette(
            background = 0xFFFFF8F0,
            surface = 0xFFFFFFFF,
            onSurface = 0xFF1C1B1F,
            muted = 0xFF625B66,
            accent = 0xFFA8481A,
            bad = 0xFFB3261E,
            good = 0xFF146C4B,
        )
        val Dark = Palette(
            background = 0xFF141218,
            surface = 0xFF1D1B20,
            onSurface = 0xFFECE6F0,
            muted = 0xFFB0A8B6,
            accent = 0xFFFFB68A,
            bad = 0xFFFF8A80,
            good = 0xFF5FE0B5,
        )
    }
}
