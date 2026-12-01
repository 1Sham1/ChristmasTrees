package com.example.christmastrees.viewmodel

import android.app.Application
import android.content.Context
import com.example.christmastrees.data.CustomMarkerType
import com.example.christmastrees.data.CUSTOM_MARKER_PREFIX
import com.example.christmastrees.data.MarkerSize
import com.example.christmastrees.data.MarkerType
import com.example.christmastrees.data.MarkerTypeOrCustom
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [26])
class MarkersViewModelCustomTypesTest {

    private lateinit var context: Application
    private lateinit var viewModel: MarkersViewModel

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
        context.getSharedPreferences("markers_data_TestProfile", Context.MODE_PRIVATE).edit().clear().apply()
        context.getSharedPreferences("app_settings_TestProfile", Context.MODE_PRIVATE).edit().clear().apply()
        context.getSharedPreferences("map_settings_TestProfile", Context.MODE_PRIVATE).edit().clear().apply()
        context.getSharedPreferences("custom_marker_types_TestProfile", Context.MODE_PRIVATE).edit().clear().apply()

        viewModel = MarkersViewModel(context, "TestProfile")
    }

    @Test
    fun `init with no custom types has empty list`() {
        assertTrue(viewModel.customTypes.isEmpty())
    }

    @Test
    fun `addCustomType adds to customTypes list`() {
        viewModel.addCustomType(
            name = "Test Marker",
            iconBase64 = "",
            bgColor = 0xFF1B5E20.toInt(),
            borderColor = 0xFFF2C94C.toInt(),
            accentColor = 0xFFE53935.toInt()
        )

        assertEquals(1, viewModel.customTypes.size)
        assertEquals("Test Marker", viewModel.customTypes[0].name)
        assertEquals("TestProfile", viewModel.customTypes[0].profileName)
    }

    @Test
    fun `addCustomType generates unique UUID`() {
        viewModel.addCustomType("Marker1", "", 0, 0, 0)
        val id1 = viewModel.customTypes[0].id

        viewModel.addCustomType("Marker2", "", 0, 0, 0)
        val id2 = viewModel.customTypes[1].id

        assertNotEquals(id1, id2)
    }

    @Test
    fun `addCustomType multiple types`() {
        viewModel.addCustomType("Type1", "", 0, 0, 0)
        viewModel.addCustomType("Type2", "", 0, 0, 0)
        viewModel.addCustomType("Type3", "", 0, 0, 0)

        assertEquals(3, viewModel.customTypes.size)
    }

    @Test
    fun `deleteCustomType removes type from list`() {
        viewModel.addCustomType("Type1", "", 0, 0, 0)
        viewModel.addCustomType("Type2", "", 0, 0, 0)
        val typeToDelete = viewModel.customTypes[0]

        viewModel.deleteCustomType(typeToDelete.id)

        assertEquals(1, viewModel.customTypes.size)
        assertFalse(viewModel.customTypes.any { it.id == typeToDelete.id })
    }

    @Test
    fun `deleteCustomType removes all markers of that type`() {
        // Create custom type manually in storage
        val customType = CustomMarkerType(
            id = "custom-1",
            name = "Custom",
            iconBase64 = "",
            bgColor = 0,
            borderColor = 0,
            accentColor = 0,
            profileName = "TestProfile"
        )
        com.example.christmastrees.util.CustomMarkerManager.saveCustomTypes(
            context.applicationContext,
            "TestProfile",
            listOf(customType)
        )

        // Reload VM to pick up custom type
        viewModel = MarkersViewModel(context, "TestProfile")

        // Place custom markers
        viewModel.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.Custom(customType))
        viewModel.placeMarker(59.9400, 30.3400, MarkerTypeOrCustom.Custom(customType))
        viewModel.placeMarker(59.9500, 30.3500, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))

        assertEquals(3, viewModel.markers.size)

        viewModel.deleteCustomType("custom-1")

        assertEquals(0, viewModel.customTypes.size)
        assertEquals(1, viewModel.markers.size)
        assertEquals("CHRISTMAS_TREE", viewModel.markers[0].type)
    }

    @Test
    fun `placeMarker custom type has correct type string`() {
        val customType = CustomMarkerType(
            id = "my-custom",
            name = "My Custom",
            iconBase64 = "",
            bgColor = 0,
            borderColor = 0,
            accentColor = 0,
            profileName = "TestProfile"
        )
        viewModel.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.Custom(customType))

        val marker = viewModel.markers[0]
        assertEquals(CUSTOM_MARKER_PREFIX + "my-custom", marker.type)
        assertEquals("My Custom", marker.name)
    }

    @Test
    fun `markerTypeOrCustom for built-in returns BuiltIn`() {
        val marker = Marker(
            id = 1L,
            latitude = 59.9343,
            longitude = 30.3351,
            type = "CHRISTMAS_TREE",
            name = "Ёлка",
            timestamp = System.currentTimeMillis()
        )

        val result = marker.markerTypeOrCustom(emptyList())
        assertTrue(result is MarkerTypeOrCustom.BuiltIn)
        assertEquals(MarkerType.CHRISTMAS_TREE, (result as MarkerTypeOrCustom.BuiltIn).type)
    }

    @Test
    fun `markerTypeOrCustom for custom returns Custom`() {
        val customType = CustomMarkerType(
            id = "my-custom",
            name = "My Custom",
            iconBase64 = "",
            bgColor = 0xFF1B5E20.toInt(),
            borderColor = 0,
            accentColor = 0,
            profileName = "TestProfile"
        )
        val marker = Marker(
            id = 1L,
            latitude = 59.9343,
            longitude = 30.3351,
            type = CUSTOM_MARKER_PREFIX + "my-custom",
            name = "My Custom",
            timestamp = System.currentTimeMillis()
        )

        val result = marker.markerTypeOrCustom(listOf(customType))
        assertTrue(result is MarkerTypeOrCustom.Custom)
        assertEquals("my-custom", (result as MarkerTypeOrCustom.Custom).custom.id)
    }

    @Test
    fun `markerTypeOrCustom for missing custom type defaults to CHRISTMAS_TREE`() {
        val marker = Marker(
            id = 1L,
            latitude = 59.9343,
            longitude = 30.3351,
            type = CUSTOM_MARKER_PREFIX + "non-existent",
            name = "Unknown",
            timestamp = System.currentTimeMillis()
        )

        val result = marker.markerTypeOrCustom(emptyList())
        assertTrue(result is MarkerTypeOrCustom.BuiltIn)
        assertEquals(MarkerType.CHRISTMAS_TREE, (result as MarkerTypeOrCustom.BuiltIn).type)
    }

    @Test
    fun `custom marker with custom types in uiState`() {
        // Add custom type via public API
        viewModel.addCustomType("Custom Star", "", 0, 0, 0)
        val addedType = viewModel.customTypes[0]
        val addedTypeId = addedType.id

        // Verify custom type was added
        assertEquals(1, viewModel.customTypes.size)
        assertEquals("Custom Star", viewModel.customTypes[0].name)

        // Place marker with custom type
        viewModel.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.Custom(addedType))
        assertEquals(1, viewModel.markers.size)
        assertTrue(viewModel.markers[0].type.startsWith(CUSTOM_MARKER_PREFIX))

        // Set quantity and size
        viewModel.setMarkerQuantity(viewModel.markers[0].id, 5)
        viewModel.updateMarkerSize(viewModel.markers[0].id, MarkerSize.NORMAL)

        // Verify custom counts
        assertEquals(1, viewModel.uiState.customMarkerCounts.size)
        assertEquals(addedTypeId, viewModel.uiState.customMarkerCounts[0].customId)
        assertEquals(5, viewModel.uiState.customMarkerCounts[0].total)
        assertEquals(5, viewModel.uiState.customMarkerCounts[0].normal)
    }

    @Test
    fun `customTypes persists after add and reload`() {
        viewModel.addCustomType("Persistent Type", "", 0, 0, 0)
        assertEquals(1, viewModel.customTypes.size)

        // Simulate reloading from storage
        val loaded = com.example.christmastrees.util.CustomMarkerManager.loadCustomTypes(
            context.applicationContext,
            "TestProfile"
        )
        assertEquals(1, loaded.size)
        assertEquals("Persistent Type", loaded[0].name)
    }
}
