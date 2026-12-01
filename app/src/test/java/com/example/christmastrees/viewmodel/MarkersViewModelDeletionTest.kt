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
class MarkersViewModelDeletionTest {

    private lateinit var context: Application
    private lateinit var viewModel: MarkersViewModel
    private lateinit var marker1: Marker
    private lateinit var marker2: Marker
    private lateinit var marker3: Marker

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
        context.getSharedPreferences("markers_data_TestProfile", Context.MODE_PRIVATE).edit().clear().apply()
        context.getSharedPreferences("app_settings_TestProfile", Context.MODE_PRIVATE).edit().clear().apply()
        context.getSharedPreferences("map_settings_TestProfile", Context.MODE_PRIVATE).edit().clear().apply()
        context.getSharedPreferences("custom_marker_types_TestProfile", Context.MODE_PRIVATE).edit().clear().apply()

        viewModel = MarkersViewModel(context, "TestProfile")
        viewModel.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))
        viewModel.placeMarker(59.9400, 30.3400, MarkerTypeOrCustom.BuiltIn(MarkerType.SNOWMAN))
        viewModel.placeMarker(59.9500, 30.3500, MarkerTypeOrCustom.BuiltIn(MarkerType.CITY_DECORATION))
        marker1 = viewModel.markers[0]
        marker2 = viewModel.markers[1]
        marker3 = viewModel.markers[2]
    }

    @Test
    fun `deleteMarker removes marker from list`() {
        viewModel.deleteMarker(marker2)

        assertEquals(2, viewModel.markers.size)
        assertFalse(viewModel.markers.any { it.id == marker2.id })
    }

    @Test
    fun `deleteMarker updates uiState counts`() {
        assertEquals(1, viewModel.uiState.treesCount)
        assertEquals(1, viewModel.uiState.snowmenCount)
        assertEquals(1, viewModel.uiState.decorationsCount)

        viewModel.deleteMarker(marker2) // snowman

        assertEquals(1, viewModel.uiState.treesCount)
        assertEquals(0, viewModel.uiState.snowmenCount)
        assertEquals(1, viewModel.uiState.decorationsCount)
    }

    @Test
    fun `deleteMarker calls onMarkerDeleted callback`() {
        var callbackId: Long? = null
        viewModel.onMarkerDeleted = { id -> callbackId = id }

        viewModel.deleteMarker(marker2)

        assertEquals(marker2.id, callbackId)
    }

    @Test
    fun `deleteMarker last marker leaves empty list`() {
        viewModel = MarkersViewModel(context, "TestProfile2")
        viewModel.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))
        val onlyMarker = viewModel.markers[0]

        viewModel.deleteMarker(onlyMarker)

        assertTrue(viewModel.markers.isEmpty())
        assertEquals(0, viewModel.uiState.treesCount)
    }

    @Test
    fun `deleteMarker for non-existent marker does not crash`() {
        val fakeMarker = Marker(
            id = 999L,
            latitude = 0.0,
            longitude = 0.0,
            type = "CHRISTMAS_TREE",
            name = "Fake",
            timestamp = System.currentTimeMillis()
        )
        viewModel.deleteMarker(fakeMarker)

        assertEquals(3, viewModel.markers.size) // unchanged
    }

    @Test
    fun `deleteMarker after incrementQuantity removes with updated count`() {
        viewModel.incrementQuantity(marker1.id)
        assertEquals(2, viewModel.markers.find { it.id == marker1.id }!!.quantity)

        viewModel.deleteMarker(marker1)

        assertEquals(0, viewModel.uiState.treesCount)
        assertEquals(2, viewModel.markers.size)
    }

    @Test
    fun `deleteMarker updates treesBossCount when boss tree deleted`() {
        viewModel.updateMarkerSize(marker1.id, MarkerSize.BOSS)
        assertEquals(1, viewModel.uiState.treesBossCount)

        viewModel.deleteMarker(marker1)

        assertEquals(0, viewModel.uiState.treesBossCount)
    }

    @Test
    fun `deleteMarker updates treesSmallCount when small tree deleted`() {
        viewModel.updateMarkerSize(marker1.id, MarkerSize.SMALL)
        viewModel.setMarkerQuantity(marker1.id, 10)
        assertEquals(1, viewModel.uiState.treesCount) // 10/10 = 1
        assertEquals(10, viewModel.uiState.treesSmallCount)

        viewModel.deleteMarker(marker1)

        assertEquals(0, viewModel.uiState.treesCount)
        assertEquals(0, viewModel.uiState.treesSmallCount)
    }

    @Test
    fun `deleteMarker preserves other markers`() {
        viewModel.deleteMarker(marker2)

        val tree = viewModel.markers.find { it.id == marker1.id }
        val decoration = viewModel.markers.find { it.id == marker3.id }

        assertNotNull(tree)
        assertNotNull(decoration)
        assertEquals("CHRISTMAS_TREE", tree!!.type)
        assertEquals("CITY_DECORATION", decoration!!.type)
    }

    @Test
    fun `deleteMarker multiple times in sequence`() {
        viewModel.deleteMarker(marker1)
        viewModel.deleteMarker(marker2)
        viewModel.deleteMarker(marker3)

        assertTrue(viewModel.markers.isEmpty())
        assertEquals(0, viewModel.uiState.treesCount)
        assertEquals(0, viewModel.uiState.snowmenCount)
        assertEquals(0, viewModel.uiState.decorationsCount)
        assertEquals(0, viewModel.uiState.grinchCount)
    }
}
