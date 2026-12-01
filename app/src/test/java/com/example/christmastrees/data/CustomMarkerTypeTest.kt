package com.example.christmastrees.data

import com.example.christmastrees.viewmodel.Marker
import org.junit.Assert.*
import org.junit.Test

class CustomMarkerTypeTest {

    private fun createTestCustomType(): CustomMarkerType {
        return CustomMarkerType(
            id = "test-123",
            name = "Test Marker",
            iconBase64 = "",
            bgColor = 0xFF1B5E20.toInt(),
            borderColor = 0xFFF2C94C.toInt(),
            accentColor = 0xFFE53935.toInt(),
            profileName = "Default"
        )
    }

    private fun createTestMarker(type: String): Marker {
        return Marker(
            id = 1L,
            latitude = 59.9343,
            longitude = 30.3351,
            type = type,
            name = "Test",
            timestamp = System.currentTimeMillis()
        )
    }

    @Test
    fun `fromMarker returns null for non-custom marker`() {
        val marker = createTestMarker("CHRISTMAS_TREE")
        val result = CustomMarkerType.fromMarker(marker, emptyList())
        assertNull(result)
    }

    @Test
    fun `fromMarker returns null for unknown custom type`() {
        val marker = createTestMarker("CUSTOM_unknown-id")
        val customTypes = listOf(createTestCustomType())
        val result = CustomMarkerType.fromMarker(marker, customTypes)
        assertNull(result)
    }

    @Test
    fun `fromMarker returns correct custom type`() {
        val customType = createTestCustomType()
        val marker = createTestMarker("CUSTOM_test-123")
        val result = CustomMarkerType.fromMarker(marker, listOf(customType))
        assertNotNull(result)
        assertEquals(customType.id, result?.id)
        assertEquals(customType.name, result?.name)
    }

    @Test
    fun `MarkerTypeOrCustom BuiltIn label returns type label`() {
        val builtIn = MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE)
        assertEquals("Ёлка", builtIn.label)
    }

    @Test
    fun `MarkerTypeOrCustom Custom label returns custom name`() {
        val customType = createTestCustomType()
        val custom = MarkerTypeOrCustom.Custom(customType)
        assertEquals("Test Marker", custom.label)
    }

    @Test
    fun `MarkerTypeOrCustom BuiltIn bgColor returns type bgColor`() {
        val builtIn = MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE)
        assertEquals(MarkerType.CHRISTMAS_TREE.bgColor, builtIn.bgColor)
    }

    @Test
    fun `MarkerTypeOrCustom Custom bgColor returns custom bgColor`() {
        val customType = createTestCustomType()
        val custom = MarkerTypeOrCustom.Custom(customType)
        assertEquals(customType.bgColor, custom.bgColor)
    }

    @Test
    fun `MarkerTypeOrCustom BuiltIn borderColor returns type borderColor`() {
        val builtIn = MarkerTypeOrCustom.BuiltIn(MarkerType.SNOWMAN)
        assertEquals(MarkerType.SNOWMAN.borderColor, builtIn.borderColor)
    }

    @Test
    fun `MarkerTypeOrCustom Custom borderColor returns custom borderColor`() {
        val customType = createTestCustomType()
        val custom = MarkerTypeOrCustom.Custom(customType)
        assertEquals(customType.borderColor, custom.borderColor)
    }

    @Test
    fun `MarkerTypeOrCustom BuiltIn accentColor returns type accentColor`() {
        val builtIn = MarkerTypeOrCustom.BuiltIn(MarkerType.GRINCH)
        assertEquals(MarkerType.GRINCH.accentColor, builtIn.accentColor)
    }

    @Test
    fun `MarkerTypeOrCustom Custom accentColor returns custom accentColor`() {
        val customType = createTestCustomType()
        val custom = MarkerTypeOrCustom.Custom(customType)
        assertEquals(customType.accentColor, custom.accentColor)
    }

    @Test
    fun `MarkerTypeOrCustom BuiltIn emoji returns type emoji`() {
        val builtIn = MarkerTypeOrCustom.BuiltIn(MarkerType.CITY_DECORATION)
        assertEquals("🎁", builtIn.emoji)
    }

    @Test
    fun `MarkerTypeOrCustom Custom emoji returns pin`() {
        val customType = createTestCustomType()
        val custom = MarkerTypeOrCustom.Custom(customType)
        assertEquals("📌", custom.emoji)
    }

    @Test
    fun `MarkerTypeOrCustom BuiltIn category returns type category`() {
        val builtIn = MarkerTypeOrCustom.BuiltIn(MarkerType.SNOWMAN)
        assertEquals(Category.SNOWMEN, builtIn.category)
    }

    @Test
    fun `MarkerTypeOrCustom Custom category returns CUSTOM`() {
        val customType = createTestCustomType()
        val custom = MarkerTypeOrCustom.Custom(customType)
        assertEquals(Category.CUSTOM, custom.category)
    }

    @Test
    fun `MarkerTypeOrCustom BuiltIn id returns type name`() {
        val builtIn = MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE)
        assertEquals("CHRISTMAS_TREE", builtIn.id)
    }

    @Test
    fun `MarkerTypeOrCustom Custom id returns custom id`() {
        val customType = createTestCustomType()
        val custom = MarkerTypeOrCustom.Custom(customType)
        assertEquals("test-123", custom.id)
    }
}
