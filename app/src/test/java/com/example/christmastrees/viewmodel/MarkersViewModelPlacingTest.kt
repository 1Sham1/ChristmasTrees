package com.example.christmastrees.viewmodel

import android.app.Application
import android.content.Context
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
class MarkersViewModelPlacingTest {

    private lateinit var context: Application
    private lateinit var viewModel: MarkersViewModel

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
        // Clear storage before each test
        context.getSharedPreferences("markers_data_TestProfile", Context.MODE_PRIVATE).edit().clear().apply()
        context.getSharedPreferences("app_settings_TestProfile", Context.MODE_PRIVATE).edit().clear().apply()
        context.getSharedPreferences("map_settings_TestProfile", Context.MODE_PRIVATE).edit().clear().apply()
        context.getSharedPreferences("custom_marker_types_TestProfile", Context.MODE_PRIVATE).edit().clear().apply()

        viewModel = MarkersViewModel(context, "TestProfile")
    }

    @Test
    fun `init with empty storage has empty markers`() {
        assertTrue(viewModel.markers.isEmpty())
        assertEquals(0, viewModel.uiState.treesCount)
        assertEquals(0, viewModel.uiState.snowmenCount)
    }

    @Test
    fun `placeMarker CHRISTMAS_TREE adds marker with correct properties`() {
        viewModel.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))

        assertEquals(1, viewModel.markers.size)
        val marker = viewModel.markers[0]
        assertEquals(1L, marker.id)
        assertEquals(59.9343, marker.latitude, 0.0001)
        assertEquals(30.3351, marker.longitude, 0.0001)
        assertEquals("CHRISTMAS_TREE", marker.type)
        assertEquals("Ёлка", marker.name)
        assertEquals(1, marker.quantity)
        assertEquals(MarkerSize.NORMAL.name, marker.size)
    }

    @Test
    fun `placeMarker updates uiState correctly`() {
        viewModel.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))
        assertEquals(1, viewModel.uiState.markers.size)
    }

    @Test
    fun `placeMarker SNOWMAN adds marker with correct name`() {
        viewModel.placeMarker(59.9400, 30.3400, MarkerTypeOrCustom.BuiltIn(MarkerType.SNOWMAN))

        val marker = viewModel.markers[0]
        assertEquals("SNOWMAN", marker.type)
        assertEquals("Снеговик", marker.name)
    }

    @Test
    fun `placeMarker CITY_DECORATION adds marker with correct name`() {
        viewModel.placeMarker(59.9500, 30.3500, MarkerTypeOrCustom.BuiltIn(MarkerType.CITY_DECORATION))

        val marker = viewModel.markers[0]
        assertEquals("CITY_DECORATION", marker.type)
        assertEquals("Украшения", marker.name)
    }

    @Test
    fun `placeMarker GRINCH adds marker with correct name`() {
        viewModel.placeMarker(59.9600, 30.3600, MarkerTypeOrCustom.BuiltIn(MarkerType.GRINCH))

        val marker = viewModel.markers[0]
        assertEquals("GRINCH", marker.type)
        assertEquals("Гринч", marker.name)
    }

    @Test
    fun `placeMarker second marker has incremented id`() {
        viewModel.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))
        viewModel.placeMarker(59.9400, 30.3400, MarkerTypeOrCustom.BuiltIn(MarkerType.SNOWMAN))

        assertEquals(2, viewModel.markers.size)
        assertEquals(1L, viewModel.markers[0].id)
        assertEquals(2L, viewModel.markers[1].id)
    }

    @Test
    fun `placeMarker updates uiState markers count`() {
        viewModel.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))

        assertEquals(1, viewModel.uiState.markers.size)
    }

    @Test
    fun `placeMarker CHRISTMAS_TREE updates treesCount`() {
        viewModel.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))

        assertEquals(1, viewModel.uiState.treesCount)
        assertEquals(0, viewModel.uiState.snowmenCount)
        assertEquals(0, viewModel.uiState.decorationsCount)
        assertEquals(0, viewModel.uiState.grinchCount)
    }

    @Test
    fun `placeMarker SNOWMAN updates snowmenCount`() {
        viewModel.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.SNOWMAN))

        assertEquals(0, viewModel.uiState.treesCount)
        assertEquals(1, viewModel.uiState.snowmenCount)
    }

    @Test
    fun `placeMarker CITY_DECORATION updates decorationsCount`() {
        viewModel.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.CITY_DECORATION))

        assertEquals(0, viewModel.uiState.treesCount)
        assertEquals(0, viewModel.uiState.snowmenCount)
        assertEquals(1, viewModel.uiState.decorationsCount)
    }

    @Test
    fun `placeMarker GRINCH updates grinchCount`() {
        viewModel.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.GRINCH))

        assertEquals(0, viewModel.uiState.treesCount)
        assertEquals(0, viewModel.uiState.snowmenCount)
        assertEquals(0, viewModel.uiState.decorationsCount)
        assertEquals(1, viewModel.uiState.grinchCount)
    }

    @Test
    fun `startPlaceMarker and cancelPlaceMarker work`() {
        viewModel.startPlaceMarker(MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))
        viewModel.cancelPlaceMarker()
        // No exception means it worked
    }

    @Test
    fun `placeMarker multiple trees sums correctly`() {
        viewModel.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))
        viewModel.placeMarker(59.9400, 30.3400, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))
        viewModel.placeMarker(59.9500, 30.3500, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))

        assertEquals(3, viewModel.markers.size)
        assertEquals(3, viewModel.uiState.treesCount)
    }

    @Test
    fun `placeMarker mixed types updates all counts`() {
        viewModel.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))
        viewModel.placeMarker(59.9400, 30.3400, MarkerTypeOrCustom.BuiltIn(MarkerType.SNOWMAN))
        viewModel.placeMarker(59.9500, 30.3500, MarkerTypeOrCustom.BuiltIn(MarkerType.CITY_DECORATION))
        viewModel.placeMarker(59.9600, 30.3600, MarkerTypeOrCustom.BuiltIn(MarkerType.GRINCH))

        assertEquals(4, viewModel.markers.size)
        assertEquals(1, viewModel.uiState.treesCount)
        assertEquals(1, viewModel.uiState.snowmenCount)
        assertEquals(1, viewModel.uiState.decorationsCount)
        assertEquals(1, viewModel.uiState.grinchCount)
    }

    @Test
    fun `onMarkerAdded callback is set`() {
        var callbackCalled = false
        var receivedMarker: Marker? = null
        viewModel.onMarkerAdded = { marker ->
            callbackCalled = true
            receivedMarker = marker
        }

        viewModel.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))

        assertTrue(callbackCalled)
        assertNotNull(receivedMarker)
        assertEquals(1L, receivedMarker!!.id)
    }
}
