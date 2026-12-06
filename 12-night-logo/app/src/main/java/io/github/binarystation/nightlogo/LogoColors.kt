package io.github.binarystation.nightlogo

/** The fill color baked into res/drawable/logo.xml. Keep the two equal. */
const val EXPORTED_LOGO_FILL = 0xFF1C1B1F

/**
 * The color the logo is actually drawn in.
 * BEFORE (fixed = false): the exported fill, the same in every theme.
 * AFTER (fixed = true): the theme's onSurface color, the same one the store name uses.
 */
fun logoColor(fixed: Boolean, palette: Palette): Long =
    if (fixed) palette.onSurface else EXPORTED_LOGO_FILL

/** Contrast of the logo against the card it sits on. */
fun logoContrast(fixed: Boolean, palette: Palette): Double =
    Contrast.ratio(logoColor(fixed, palette), palette.surface)
