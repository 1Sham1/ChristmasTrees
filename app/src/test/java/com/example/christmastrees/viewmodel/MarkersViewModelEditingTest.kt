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
class MarkersViewModelEditingTest {

    private lateinit var context: Application
    private lateinit var viewModel: MarkersViewModel
    private lateinit var marker: Marker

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
    fun `setMarkerQuantity sets quantity correctly`() {
        viewModel.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))
        val markerId = viewModel.markers[0].id
        viewModel.setMarkerQuantity(markerId, 10)

        val updated = viewModel.markers.find { it.id == markerId }
        assertEquals(10, updated!!.quantity)
        assertEquals(10, viewModel.uiState.treesCount)
    }

    @Test
    fun `setMarkerQuantity minimum value 1`() {
        viewModel.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))
        val markerId = viewModel.markers[0].id
        viewModel.setMarkerQuantity(markerId, 1)

        val updated = viewModel.markers.find { it.id == markerId }
        assertEquals(1, updated!!.quantity)
    }

    @Test
    fun `setMarkerQuantity ignores value less than 1`() {
        viewModel.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))
        val markerId = viewModel.markers[0].id
        viewModel.setMarkerQuantity(markerId, 0)

        val updated = viewModel.markers.find { it.id == markerId }
        assertEquals(1, updated!!.quantity) // unchanged
    }

    @Test
    fun `incrementQuantity increases by 1`() {
        viewModel.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))
        val markerId = viewModel.markers[0].id
        viewModel.incrementQuantity(markerId)

        val updated = viewModel.markers.find { it.id == markerId }
        assertEquals(2, updated!!.quantity)
    }

    @Test
    fun `incrementQuantity updates count`() {
        viewModel.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))
        val markerId = viewModel.markers[0].id
        viewModel.incrementQuantity(markerId)

        assertEquals(2, viewModel.uiState.treesCount)
    }

    @Test
    fun `decrementQuantity decreases by 1`() {
        viewModel.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))
        val markerId = viewModel.markers[0].id
        viewModel.setMarkerQuantity(markerId, 5)
        viewModel.decrementQuantity(markerId)

        val updated = viewModel.markers.find { it.id == markerId }
        assertEquals(4, updated!!.quantity)
    }

    @Test
    fun `decrementQuantity at quantity 1 does nothing`() {
        viewModel.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))
        val markerId = viewModel.markers[0].id
        viewModel.decrementQuantity(markerId)

        val updated = viewModel.markers.find { it.id == markerId }
        assertEquals(1, updated!!.quantity) // unchanged
    }

    @Test
    fun `updateMarkerName changes name`() {
        viewModel.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))
        val markerId = viewModel.markers[0].id
        viewModel.updateMarkerName(markerId, "Моя ёлка")

        val updated = viewModel.markers.find { it.id == markerId }
        assertEquals("Моя ёлка", updated!!.name)
    }

    @Test
    fun `updateMarkerSize to SMALL changes size`() {
        viewModel.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))
        val markerId = viewModel.markers[0].id
        viewModel.updateMarkerSize(markerId, MarkerSize.SMALL)

        val updated = viewModel.markers.find { it.id == markerId }
        assertEquals(MarkerSize.SMALL.name, updated!!.size)
    }

    @Test
    fun `updateMarkerSize to BOSS changes size`() {
        viewModel.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))
        val markerId = viewModel.markers[0].id
        viewModel.updateMarkerSize(markerId, MarkerSize.BOSS)

        val updated = viewModel.markers.find { it.id == markerId }
        assertEquals(MarkerSize.BOSS.name, updated!!.size)
    }

    @Test
    fun `updateMarkerSize updates size counts`() {
        viewModel.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))
        val markerId = viewModel.markers[0].id
        viewModel.updateMarkerSize(markerId, MarkerSize.SMALL)

        assertEquals(1, viewModel.uiState.treesSmallCount)
        assertEquals(0, viewModel.uiState.treesNormalCount)
        assertEquals(0, viewModel.uiState.treesBossCount)
    }

    @Test
    fun `moveMarker updates coordinates`() {
        viewModel.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))
        val markerId = viewModel.markers[0].id
        viewModel.moveMarker(markerId, 59.9500, 30.3500)

        val updated = viewModel.markers.find { it.id == markerId }
        assertEquals(59.9500, updated!!.latitude, 0.0001)
        assertEquals(30.3500, updated!!.longitude, 0.0001)
    }

    @Test
    fun `full cycle place increment edit name and save`() {
        // Place marker
        viewModel.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))
        val markerId = viewModel.markers[0].id

        // Increment quantity
        viewModel.incrementQuantity(markerId)
        assertEquals(2, viewModel.markers[0].quantity)
        assertEquals(2, viewModel.uiState.treesCount)

        // Update name (doesn't call syncUiState, but markers are updated)
        viewModel.updateMarkerName(markerId, "Большая ёлка")
        assertEquals("Большая ёлка", viewModel.markers[0].name)

        // Update size (calls syncUiState)
        viewModel.updateMarkerSize(markerId, MarkerSize.BOSS)
        assertEquals(MarkerSize.BOSS.name, viewModel.markers[0].size)

        // Verify uiState reflects all changes after sync
        assertEquals(2, viewModel.uiState.treesCount)
        assertEquals(0, viewModel.uiState.treesSmallCount)
        assertEquals(0, viewModel.uiState.treesNormalCount)
        assertEquals(1, viewModel.uiState.treesBossCount)
    }

    @Test
    fun `full cycle place set quantity and move`() {
        viewModel.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.SNOWMAN))
        val markerId = viewModel.markers[0].id

        // Set quantity
        viewModel.setMarkerQuantity(markerId, 7)
        assertEquals(7, viewModel.markers[0].quantity)
        assertEquals(7, viewModel.uiState.snowmenCount)

        // Move (doesn't call syncUiState but updates coordinates)
        viewModel.moveMarker(markerId, 59.9600, 30.3600)
        assertEquals(59.9600, viewModel.markers[0].latitude, 0.0001)
    }

    @Test
    fun `setMarkerQuantity for non-existent marker does nothing`() {
        viewModel.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))
        val existingId = viewModel.markers[0].id
        viewModel.setMarkerQuantity(999L, 10)

        // Should not crash, existing marker unchanged
        assertEquals(1, viewModel.markers.size)
        assertEquals(1, viewModel.markers.find { it.id == existingId }!!.quantity)
    }

    @Test
    fun `incrementQuantity for non-existent marker does nothing`() {
        viewModel.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))
        val existingId = viewModel.markers[0].id
        viewModel.incrementQuantity(999L)

        assertEquals(1, viewModel.markers.find { it.id == existingId }!!.quantity)
    }

    @Test
    fun `decrementQuantity for non-existent marker does nothing`() {
        viewModel.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))
        val existingId = viewModel.markers[0].id
        viewModel.decrementQuantity(999L)

        assertEquals(1, viewModel.markers.find { it.id == existingId }!!.quantity)
    }
}
