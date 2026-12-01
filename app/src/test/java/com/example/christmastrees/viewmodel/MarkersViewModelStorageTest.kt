package com.example.christmastrees.viewmodel

import android.app.Application
import android.content.Context
import com.example.christmastrees.data.CustomMarkerType
import com.example.christmastrees.data.MarkerSize
import com.example.christmastrees.data.MarkerType
import com.example.christmastrees.data.MarkerTypeOrCustom
import com.google.gson.Gson
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [26])
class MarkersViewModelStorageTest {

    private lateinit var context: Application
    private val profileName = "StorageTestProfile"

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
        // Clear all storage for this profile
        context.getSharedPreferences("markers_data_$profileName", Context.MODE_PRIVATE).edit().clear().apply()
        context.getSharedPreferences("app_settings_$profileName", Context.MODE_PRIVATE).edit().clear().apply()
        context.getSharedPreferences("map_settings_$profileName", Context.MODE_PRIVATE).edit().clear().apply()
        context.getSharedPreferences("custom_marker_types_$profileName", Context.MODE_PRIVATE).edit().clear().apply()
    }

    @Test
    fun `init with empty storage has empty markers`() {
        val viewModel = MarkersViewModel(context, profileName)
        assertTrue(viewModel.markers.isEmpty())
    }

    @Test
    fun `placeMarker and reload preserves markers`() {
        val viewModel1 = MarkersViewModel(context, profileName)
        viewModel1.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))
        viewModel1.placeMarker(59.9400, 30.3400, MarkerTypeOrCustom.BuiltIn(MarkerType.SNOWMAN))

        // Create new VM - should load from storage
        val viewModel2 = MarkersViewModel(context, profileName)

        assertEquals(2, viewModel2.markers.size)
        assertEquals("CHRISTMAS_TREE", viewModel2.markers[0].type)
        assertEquals("SNOWMAN", viewModel2.markers[1].type)
    }

    @Test
    fun `placeMarker multiple and reload preserves all`() {
        val viewModel1 = MarkersViewModel(context, profileName)
        viewModel1.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))
        viewModel1.placeMarker(59.9400, 30.3400, MarkerTypeOrCustom.BuiltIn(MarkerType.SNOWMAN))
        viewModel1.placeMarker(59.9500, 30.3500, MarkerTypeOrCustom.BuiltIn(MarkerType.CITY_DECORATION))
        viewModel1.placeMarker(59.9600, 30.3600, MarkerTypeOrCustom.BuiltIn(MarkerType.GRINCH))

        val viewModel2 = MarkersViewModel(context, profileName)

        assertEquals(4, viewModel2.markers.size)
    }

    @Test
    fun `deleteMarker and reload removes marker`() {
        val viewModel1 = MarkersViewModel(context, profileName)
        viewModel1.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))
        viewModel1.placeMarker(59.9400, 30.3400, MarkerTypeOrCustom.BuiltIn(MarkerType.SNOWMAN))
        val snowman = viewModel1.markers[1]

        viewModel1.deleteMarker(snowman)

        val viewModel2 = MarkersViewModel(context, profileName)
        assertEquals(1, viewModel2.markers.size)
        assertEquals("CHRISTMAS_TREE", viewModel2.markers[0].type)
    }

    @Test
    fun `setMarkerQuantity and reload preserves quantity`() {
        val viewModel1 = MarkersViewModel(context, profileName)
        viewModel1.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))
        viewModel1.setMarkerQuantity(1L, 10)

        val viewModel2 = MarkersViewModel(context, profileName)
        assertEquals(10, viewModel2.markers[0].quantity)
        assertEquals(10, viewModel2.uiState.treesCount)
    }

    @Test
    fun `updateMarkerSize and reload preserves size`() {
        val viewModel1 = MarkersViewModel(context, profileName)
        viewModel1.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))
        viewModel1.updateMarkerSize(1L, MarkerSize.SMALL)

        val viewModel2 = MarkersViewModel(context, profileName)
        assertEquals(MarkerSize.SMALL.name, viewModel2.markers[0].size)
    }

    @Test
    fun `updateMarkerName and reload preserves name`() {
        val viewModel1 = MarkersViewModel(context, profileName)
        viewModel1.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))
        viewModel1.updateMarkerName(1L, "Моя супер ёлка")

        val viewModel2 = MarkersViewModel(context, profileName)
        assertEquals("Моя супер ёлка", viewModel2.markers[0].name)
    }

    @Test
    fun `moveMarker and reload preserves coordinates`() {
        val viewModel1 = MarkersViewModel(context, profileName)
        viewModel1.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))
        viewModel1.moveMarker(1L, 59.9500, 30.3500)

        val viewModel2 = MarkersViewModel(context, profileName)
        assertEquals(59.9500, viewModel2.markers[0].latitude, 0.0001)
        assertEquals(30.3500, viewModel2.markers[0].longitude, 0.0001)
    }

    @Test
    fun `full cycle save and reload preserves all changes`() {
        val viewModel1 = MarkersViewModel(context, profileName)
        viewModel1.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))

        // Apply multiple changes
        viewModel1.setMarkerQuantity(1L, 5)
        viewModel1.updateMarkerName(1L, "Большая ёлка")
        viewModel1.updateMarkerSize(1L, MarkerSize.BOSS)
        viewModel1.moveMarker(1L, 59.9600, 30.3600)

        val viewModel2 = MarkersViewModel(context, profileName)
        val marker = viewModel2.markers[0]

        assertEquals(5, marker.quantity)
        assertEquals("Большая ёлка", marker.name)
        assertEquals(MarkerSize.BOSS.name, marker.size)
        assertEquals(59.9600, marker.latitude, 0.0001)
        assertEquals(30.3600, marker.longitude, 0.0001)
    }

    @Test
    fun `nextId after load is larger than existing ids`() {
        val viewModel1 = MarkersViewModel(context, profileName)
        viewModel1.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))
        viewModel1.placeMarker(59.9400, 30.3400, MarkerTypeOrCustom.BuiltIn(MarkerType.SNOWMAN))

        val viewModel2 = MarkersViewModel(context, profileName)
        viewModel2.placeMarker(59.9500, 30.3500, MarkerTypeOrCustom.BuiltIn(MarkerType.CITY_DECORATION))

        // New marker should have id = 3, not overwrite existing
        assertEquals(3, viewModel2.markers[2].id)
    }

    @Test
    fun `invalid JSON in storage returns empty list`() {
        // Write invalid JSON directly to storage
        val prefs = context.getSharedPreferences("markers_data_$profileName", Context.MODE_PRIVATE)
        prefs.edit().putString("markers_json", "invalid json {{{").apply()

        val viewModel = MarkersViewModel(context, profileName)
        assertTrue(viewModel.markers.isEmpty())
    }

    @Test
    fun `custom types persist and reload`() {
        val viewModel1 = MarkersViewModel(context, profileName)
        viewModel1.addCustomType("Custom Type 1", "", 0, 0, 0)
        viewModel1.addCustomType("Custom Type 2", "", 0, 0, 0)

        val viewModel2 = MarkersViewModel(context, profileName)
        assertEquals(2, viewModel2.customTypes.size)
        assertEquals("Custom Type 1", viewModel2.customTypes[0].name)
        assertEquals("Custom Type 2", viewModel2.customTypes[1].name)
    }

    @Test
    fun `delete custom type and reload removes it`() {
        val viewModel1 = MarkersViewModel(context, profileName)
        viewModel1.addCustomType("Type To Delete", "", 0, 0, 0)
        viewModel1.addCustomType("Type To Keep", "", 0, 0, 0)
        val toDelete = viewModel1.customTypes[0]

        viewModel1.deleteCustomType(toDelete.id)

        val viewModel2 = MarkersViewModel(context, profileName)
        assertEquals(1, viewModel2.customTypes.size)
        assertEquals("Type To Keep", viewModel2.customTypes[0].name)
    }

    @Test
    fun `markers with different sizes persist correctly`() {
        val viewModel1 = MarkersViewModel(context, profileName)
        viewModel1.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))
        viewModel1.updateMarkerSize(1L, MarkerSize.SMALL)

        viewModel1.placeMarker(59.9400, 30.3400, MarkerTypeOrCustom.BuiltIn(MarkerType.SNOWMAN))
        viewModel1.updateMarkerSize(2L, MarkerSize.BOSS)

        val viewModel2 = MarkersViewModel(context, profileName)
        assertEquals(MarkerSize.SMALL.name, viewModel2.markers[0].size)
        assertEquals(MarkerSize.BOSS.name, viewModel2.markers[1].size)
    }

    @Test
    fun `markers with different quantities persist correctly`() {
        val viewModel1 = MarkersViewModel(context, profileName)
        viewModel1.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))
        viewModel1.setMarkerQuantity(1L, 15)

        viewModel1.placeMarker(59.9400, 30.3400, MarkerTypeOrCustom.BuiltIn(MarkerType.SNOWMAN))
        viewModel1.incrementQuantity(2L)
        viewModel1.incrementQuantity(2L)

        val viewModel2 = MarkersViewModel(context, profileName)
        assertEquals(15, viewModel2.markers[0].quantity)
        assertEquals(3, viewModel2.markers[1].quantity)
    }

    @Test
    fun `empty storage does not crash on init`() {
        // Already cleared in setUp
        val viewModel = MarkersViewModel(context, profileName)
        assertNotNull(viewModel)
        assertTrue(viewModel.markers.isEmpty())
    }
}
