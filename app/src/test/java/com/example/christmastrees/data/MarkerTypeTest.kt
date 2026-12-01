package com.example.christmastrees.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class MarkerTypeTest {

    @Test
    fun `fromString returns correct type for CHRISTMAS_TREE`() {
        val result = MarkerType.fromString("CHRISTMAS_TREE")
        assertEquals(MarkerType.CHRISTMAS_TREE, result)
    }

    @Test
    fun `fromString returns correct type for SNOWMAN`() {
        val result = MarkerType.fromString("SNOWMAN")
        assertEquals(MarkerType.SNOWMAN, result)
    }

    @Test
    fun `fromString returns correct type for CITY_DECORATION`() {
        val result = MarkerType.fromString("CITY_DECORATION")
        assertEquals(MarkerType.CITY_DECORATION, result)
    }

    @Test
    fun `fromString returns correct type for GRINCH`() {
        val result = MarkerType.fromString("GRINCH")
        assertEquals(MarkerType.GRINCH, result)
    }

    @Test
    fun `fromString defaults to CHRISTMAS_TREE for unknown type`() {
        val result = MarkerType.fromString("UNKNOWN_TYPE")
        assertEquals(MarkerType.CHRISTMAS_TREE, result)
    }

    @Test
    fun `fromString defaults to CHRISTMAS_TREE for empty string`() {
        val result = MarkerType.fromString("")
        assertEquals(MarkerType.CHRISTMAS_TREE, result)
    }

    @Test
    fun `all marker types have non-empty label`() {
        for (type in MarkerType.values()) {
            assertNotNull(type.label)
            assert(type.label.isNotEmpty())
        }
    }

    @Test
    fun `all marker types have emoji`() {
        assertEquals("🎄", MarkerType.CHRISTMAS_TREE.emoji)
        assertEquals("☃️", MarkerType.SNOWMAN.emoji)
        assertEquals("🎁", MarkerType.CITY_DECORATION.emoji)
        assertEquals("🧌", MarkerType.GRINCH.emoji)
    }

    @Test
    fun `all marker types have correct categories`() {
        assertEquals(Category.TREES, MarkerType.CHRISTMAS_TREE.category)
        assertEquals(Category.SNOWMEN, MarkerType.SNOWMAN.category)
        assertEquals(Category.DECORATIONS, MarkerType.CITY_DECORATION.category)
        assertEquals(Category.CHARACTERS, MarkerType.GRINCH.category)
    }

    @Test
    fun `all marker types have colors defined`() {
        for (type in MarkerType.values()) {
            // Colors are defined in the enum - just verify they exist
            assertNotNull(type.bgColor)
            assertNotNull(type.borderColor)
            assertNotNull(type.accentColor)
        }
    }

    @Test
    fun `Category enum has all expected values`() {
        assertEquals(5, Category.values().size)
        assertEquals("Ёлки", Category.TREES.displayName)
        assertEquals("Снеговики", Category.SNOWMEN.displayName)
        assertEquals("Украшения", Category.DECORATIONS.displayName)
        assertEquals("Персонажи", Category.CHARACTERS.displayName)
        assertEquals("Кастомные", Category.CUSTOM.displayName)
    }

    @Test
    fun `Category emoji returns correct emoji for each category`() {
        assertEquals("🎄", Category.TREES.emoji)
        assertEquals("☃️", Category.SNOWMEN.emoji)
        assertEquals("🎁", Category.DECORATIONS.emoji)
        assertEquals("🧌", Category.CHARACTERS.emoji)
        assertEquals("📌", Category.CUSTOM.emoji)
    }
}
