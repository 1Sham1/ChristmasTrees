package com.example.christmastrees.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class MarkerSizeTest {

    @Test
    fun `all MarkerSize entries exist`() {
        assertEquals(3, MarkerSize.values().size)
        assertNotNull(MarkerSize.SMALL)
        assertNotNull(MarkerSize.NORMAL)
        assertNotNull(MarkerSize.BOSS)
    }

    @Test
    fun `SMALL size has correct properties`() {
        val size = MarkerSize.SMALL
        assertEquals("Мелкий", size.label)
        assertEquals(0.1f, size.quantityMultiplier, 0.001f)
        assertEquals(0.7f, size.iconScale, 0.001f)
        assertEquals(70, size.iconSize)
        assertEquals(40, size.emojiTextSize)
        // Colors are defined in enum
        assertNotNull(size.borderColor)
        assertNotNull(size.badgeColor)
    }

    @Test
    fun `NORMAL size has correct properties`() {
        val size = MarkerSize.NORMAL
        assertEquals("Обычный", size.label)
        assertEquals(1.0f, size.quantityMultiplier, 0.001f)
        assertEquals(1.0f, size.iconScale, 0.001f)
        assertEquals(100, size.iconSize)
        assertEquals(56, size.emojiTextSize)
        // Colors are defined in enum
        assertNotNull(size.borderColor)
        assertNotNull(size.badgeColor)
    }

    @Test
    fun `BOSS size has correct properties`() {
        val size = MarkerSize.BOSS
        assertEquals("Босс", size.label)
        assertEquals(1.0f, size.quantityMultiplier, 0.001f)
        assertEquals(1.5f, size.iconScale, 0.001f)
        assertEquals(150, size.iconSize)
        assertEquals(72, size.emojiTextSize)
        // Colors are defined in enum
        assertNotNull(size.borderColor)
        assertNotNull(size.badgeColor)
    }

    @Test
    fun `SMALL has smallest icon size`() {
        assert(MarkerSize.SMALL.iconSize < MarkerSize.NORMAL.iconSize)
        assert(MarkerSize.NORMAL.iconSize < MarkerSize.BOSS.iconSize)
    }

    @Test
    fun `SMALL has smallest icon scale`() {
        assert(MarkerSize.SMALL.iconScale < MarkerSize.NORMAL.iconScale)
        assert(MarkerSize.NORMAL.iconScale < MarkerSize.BOSS.iconScale)
    }

    @Test
    fun `SMALL has smallest emoji text size`() {
        assert(MarkerSize.SMALL.emojiTextSize < MarkerSize.NORMAL.emojiTextSize)
        assert(MarkerSize.NORMAL.emojiTextSize < MarkerSize.BOSS.emojiTextSize)
    }

    @Test
    fun `NORMAL and BOSS have same quantity multiplier`() {
        assertEquals(MarkerSize.NORMAL.quantityMultiplier, MarkerSize.BOSS.quantityMultiplier, 0.001f)
    }
}
