package com.example.christmastrees.ui.theme

import org.junit.Assert.*
import org.junit.Test

class ThemeTest {

    @Test
    fun `all ChristmasGreen colors are defined`() {
        assertNotNull(ChristmasGreen)
        assertNotNull(ChristmasGreenLight)
        assertNotNull(ChristmasGreenDark)
        assertNotEquals(0, ChristmasGreen.value)
        assertNotEquals(0, ChristmasGreenLight.value)
        assertNotEquals(0, ChristmasGreenDark.value)
    }

    @Test
    fun `all ChristmasRed colors are defined`() {
        assertNotNull(ChristmasRed)
        assertNotNull(ChristmasRedLight)
        assertNotNull(ChristmasRedDark)
        assertNotEquals(0, ChristmasRed.value)
        assertNotEquals(0, ChristmasRedLight.value)
        assertNotEquals(0, ChristmasRedDark.value)
    }

    @Test
    fun `all ChristmasGold colors are defined`() {
        assertNotNull(ChristmasGold)
        assertNotNull(ChristmasGoldLight)
        assertNotNull(ChristmasGoldDark)
        assertNotEquals(0, ChristmasGold.value)
        assertNotEquals(0, ChristmasGoldLight.value)
        assertNotEquals(0, ChristmasGoldDark.value)
    }

    @Test
    fun `background colors are defined`() {
        assertNotNull(ChristmasDark)
        assertNotNull(ForestDark)
        assertNotNull(ChristmasCream)
        assertNotNull(SnowWhite)
    }

    @Test
    fun `accent colors are defined`() {
        assertNotNull(FrostBlue)
        assertNotNull(BerryRed)
    }

    @Test
    fun `surface colors are defined`() {
        assertNotNull(ChristmasSurface)
        assertNotNull(ChristmasSurfaceDark)
    }

    @Test
    fun `state colors are defined`() {
        assertNotNull(ChristmasGreenPressed)
        assertNotNull(ChristmasRedPressed)
        assertNotNull(ChristmasGoldPressed)
    }

    @Test
    fun `Typography is defined`() {
        assertNotNull(Typography)
    }
}
