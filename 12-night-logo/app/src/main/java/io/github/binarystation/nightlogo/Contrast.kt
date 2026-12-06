package io.github.binarystation.nightlogo

import kotlin.math.pow

/**
 * Contrast ratio between two opaque colors, from 1 (same color) to 21 (black on white),
 * using the relative luminance formula from WCAG 2.
 */
object Contrast {

    /** The bar this demo uses for the logo: 3 : 1, the WCAG level for UI graphics. */
    const val MINIMUM = 3.0

    fun ratio(first: Long, second: Long): Double {
        val a = luminance(first)
        val b = luminance(second)
        return (maxOf(a, b) + 0.05) / (minOf(a, b) + 0.05)
    }

    fun passes(foreground: Long, background: Long): Boolean =
        ratio(foreground, background) >= MINIMUM

    /** Relative luminance of an ARGB color (alpha is ignored). */
    fun luminance(argb: Long): Double {
        val r = channel((argb shr 16) and 0xFF)
        val g = channel((argb shr 8) and 0xFF)
        val b = channel(argb and 0xFF)
        return 0.2126 * r + 0.7152 * g + 0.0722 * b
    }

    private fun channel(value: Long): Double {
        val c = value / 255.0
        return if (c <= 0.04045) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
    }
}
