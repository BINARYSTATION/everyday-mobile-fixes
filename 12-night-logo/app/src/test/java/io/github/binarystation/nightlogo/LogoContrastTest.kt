package io.github.binarystation.nightlogo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LogoContrastTest {

    @Test
    fun blackOnWhite_is21to1_andSameColor_is1to1() {
        assertEquals(21.0, Contrast.ratio(0xFF000000, 0xFFFFFFFF), 0.01)
        assertEquals(1.0, Contrast.ratio(0xFF1D1B20, 0xFF1D1B20), 0.0001)
    }

    @Test
    fun ratio_doesNotDependOnOrder() {
        assertEquals(
            Contrast.ratio(0xFF1C1B1F, 0xFFFFF8F0),
            Contrast.ratio(0xFFFFF8F0, 0xFF1C1B1F),
            0.0001,
        )
    }

    @Test
    fun before_exportedLogo_looksFineInLightMode() {
        assertTrue(Contrast.passes(logoColor(fixed = false, Palette.Light), Palette.Light.surface))
    }

    @Test
    fun before_exportedLogo_disappearsInDarkMode() {
        val ratio = logoContrast(fixed = false, Palette.Dark)
        assertTrue("expected under 1.1 : 1, was $ratio", ratio < 1.1)
        assertFalse(Contrast.passes(logoColor(fixed = false, Palette.Dark), Palette.Dark.surface))
    }

    @Test
    fun after_tintedLogo_passesInBothThemes() {
        for (palette in listOf(Palette.Light, Palette.Dark)) {
            assertTrue(logoContrast(fixed = true, palette) >= Contrast.MINIMUM)
        }
    }

    @Test
    fun after_logoUsesTheSameColorAsTheStoreName() {
        assertEquals(Palette.Dark.onSurface, logoColor(fixed = true, Palette.Dark))
        assertEquals(Palette.Light.onSurface, logoColor(fixed = true, Palette.Light))
    }

    @Test
    fun printNumbersForTheReadme() {
        for ((name, palette) in listOf("Light" to Palette.Light, "Dark" to Palette.Dark)) {
            println("$name before %.2f after %.2f".format(logoContrast(false, palette), logoContrast(true, palette)))
        }
    }
}
