package com.example.christmastrees.viewmodel

import android.app.Application
import android.content.Context
import com.example.christmastrees.data.CustomMarkerType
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
class MarkersViewModelCountsTest {

    private lateinit var context: Application
    private lateinit var viewModel: MarkersViewModel
    private val profileName = "CountsTestProfile"

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
        context.getSharedPreferences("markers_data_$profileName", Context.MODE_PRIVATE).edit().clear().apply()
        context.getSharedPreferences("app_settings_$profileName", Context.MODE_PRIVATE).edit().clear().apply()
        context.getSharedPreferences("map_settings_$profileName", Context.MODE_PRIVATE).edit().clear().apply()
        context.getSharedPreferences("custom_marker_types_$profileName", Context.MODE_PRIVATE).edit().clear().apply()
    }

    @Test
    fun `empty markers all counts zero`() {
        viewModel = MarkersViewModel(context, profileName)
        assertEquals(0, viewModel.uiState.treesCount)
        assertEquals(0, viewModel.uiState.snowmenCount)
        assertEquals(0, viewModel.uiState.decorationsCount)
        assertEquals(0, viewModel.uiState.grinchCount)
    }

    @Test
    fun `one NORMAL tree quantity equals count`() {
        viewModel = MarkersViewModel(context, profileName)
        viewModel.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))
        viewModel.setMarkerQuantity(1L, 5)
        assertEquals(5, viewModel.uiState.treesCount)
    }

    @Test
    fun `one BOSS tree quantity equals count`() {
        viewModel = MarkersViewModel(context, profileName)
        viewModel.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))
        viewModel.updateMarkerSize(1L, MarkerSize.BOSS)
        viewModel.setMarkerQuantity(1L, 3)
        assertEquals(3, viewModel.uiState.treesCount)
    }

    @Test
    fun `one SMALL tree quantity divided by 10`() {
        viewModel = MarkersViewModel(context, profileName)
        viewModel.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))
        viewModel.updateMarkerSize(1L, MarkerSize.SMALL)
        viewModel.setMarkerQuantity(1L, 10)
        assertEquals(1, viewModel.uiState.treesCount)
        assertEquals(10, viewModel.uiState.treesSmallCount)
    }

    @Test
    fun `SMALL tree quantity 25 divided by 10`() {
        viewModel = MarkersViewModel(context, profileName)
        viewModel.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))
        viewModel.updateMarkerSize(1L, MarkerSize.SMALL)
        viewModel.setMarkerQuantity(1L, 25)
        assertEquals(2, viewModel.uiState.treesCount)
        assertEquals(25, viewModel.uiState.treesSmallCount)
    }

    @Test
    fun `NORMAL snowman quantity equals count`() {
        viewModel = MarkersViewModel(context, profileName)
        viewModel.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.SNOWMAN))
        viewModel.setMarkerQuantity(1L, 7)
        assertEquals(7, viewModel.uiState.snowmenCount)
    }

    @Test
    fun `BOSS decoration quantity equals count`() {
        viewModel = MarkersViewModel(context, profileName)
        viewModel.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.CITY_DECORATION))
        viewModel.updateMarkerSize(1L, MarkerSize.BOSS)
        viewModel.setMarkerQuantity(1L, 2)
        assertEquals(2, viewModel.uiState.decorationsCount)
    }

    @Test
    fun `NORMAL grinch quantity equals count`() {
        viewModel = MarkersViewModel(context, profileName)
        viewModel.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.GRINCH))
        viewModel.setMarkerQuantity(1L, 4)
        assertEquals(4, viewModel.uiState.grinchCount)
    }

    @Test
    fun `multiple markers different types sums correctly`() {
        viewModel = MarkersViewModel(context, profileName)
        viewModel.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))
        viewModel.setMarkerQuantity(1L, 3)
        viewModel.placeMarker(59.9400, 30.3400, MarkerTypeOrCustom.BuiltIn(MarkerType.SNOWMAN))
        viewModel.setMarkerQuantity(2L, 5)
        viewModel.placeMarker(59.9500, 30.3500, MarkerTypeOrCustom.BuiltIn(MarkerType.CITY_DECORATION))
        viewModel.setMarkerQuantity(3L, 2)
        viewModel.placeMarker(59.9600, 30.3600, MarkerTypeOrCustom.BuiltIn(MarkerType.GRINCH))
        viewModel.setMarkerQuantity(4L, 1)
        assertEquals(3, viewModel.uiState.treesCount)
        assertEquals(5, viewModel.uiState.snowmenCount)
        assertEquals(2, viewModel.uiState.decorationsCount)
        assertEquals(1, viewModel.uiState.grinchCount)
    }

    @Test
    fun `multiple markers same type sums quantities`() {
        viewModel = MarkersViewModel(context, profileName)
        viewModel.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))
        viewModel.setMarkerQuantity(1L, 3)
        viewModel.placeMarker(59.9400, 30.3400, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))
        viewModel.setMarkerQuantity(2L, 4)
        viewModel.placeMarker(59.9500, 30.3500, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))
        viewModel.setMarkerQuantity(3L, 2)
        assertEquals(9, viewModel.uiState.treesCount)
    }

    @Test
    fun `SMALL and NORMAL together separate counts`() {
        viewModel = MarkersViewModel(context, profileName)
        viewModel.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))
        viewModel.updateMarkerSize(1L, MarkerSize.SMALL)
        viewModel.setMarkerQuantity(1L, 10)
        viewModel.placeMarker(59.9400, 30.3400, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))
        viewModel.setMarkerQuantity(2L, 5)
        assertEquals(6, viewModel.uiState.treesCount)
        assertEquals(10, viewModel.uiState.treesSmallCount)
        assertEquals(5, viewModel.uiState.treesNormalCount)
    }

    @Test
    fun `custom marker NORMAL adds to custom counts`() {
        viewModel = MarkersViewModel(context, profileName)
        val customType = CustomMarkerType("custom-1", "Custom", "", 0, 0, 0, profileName)
        viewModel.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.Custom(customType))
        viewModel.setMarkerQuantity(1L, 5)
        assertEquals(1, viewModel.uiState.customMarkerCounts.size)
        assertEquals(5, viewModel.uiState.customMarkerCounts[0].total)
        assertEquals(5, viewModel.uiState.customMarkerCounts[0].normal)
    }

    @Test
    fun `custom marker SMALL divides by 10`() {
        viewModel = MarkersViewModel(context, profileName)
        val customType = CustomMarkerType("custom-1", "Custom", "", 0, 0, 0, profileName)
        viewModel.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.Custom(customType))
        viewModel.updateMarkerSize(1L, MarkerSize.SMALL)
        viewModel.setMarkerQuantity(1L, 20)
        assertEquals(1, viewModel.uiState.customMarkerCounts.size)
        assertEquals(2, viewModel.uiState.customMarkerCounts[0].total)
        assertEquals(20, viewModel.uiState.customMarkerCounts[0].small)
    }

    @Test
    fun `custom marker BOSS sets boss count`() {
        viewModel = MarkersViewModel(context, profileName)
        val customType = CustomMarkerType("custom-1", "Custom", "", 0, 0, 0, profileName)
        viewModel.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.Custom(customType))
        viewModel.updateMarkerSize(1L, MarkerSize.BOSS)
        viewModel.setMarkerQuantity(1L, 3)
        assertEquals(1, viewModel.uiState.customMarkerCounts.size)
        assertEquals(1, viewModel.uiState.customMarkerCounts[0].boss)
        assertEquals(3, viewModel.uiState.customMarkerCounts[0].total)
    }

    @Test
    fun `tree size breakdown correct`() {
        viewModel = MarkersViewModel(context, profileName)
        viewModel.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))
        viewModel.updateMarkerSize(1L, MarkerSize.SMALL)
        viewModel.setMarkerQuantity(1L, 10)
        viewModel.placeMarker(59.9400, 30.3400, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))
        viewModel.setMarkerQuantity(2L, 5)
        viewModel.placeMarker(59.9500, 30.3500, MarkerTypeOrCustom.BuiltIn(MarkerType.CHRISTMAS_TREE))
        viewModel.updateMarkerSize(3L, MarkerSize.BOSS)
        viewModel.setMarkerQuantity(3L, 2)
        assertEquals(10, viewModel.uiState.treesSmallCount)
        assertEquals(5, viewModel.uiState.treesNormalCount)
        assertEquals(2, viewModel.uiState.treesBossCount)
    }

    @Test
    fun `snowman size breakdown correct`() {
        viewModel = MarkersViewModel(context, profileName)
        viewModel.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.SNOWMAN))
        viewModel.updateMarkerSize(1L, MarkerSize.SMALL)
        viewModel.setMarkerQuantity(1L, 8)
        viewModel.placeMarker(59.9400, 30.3400, MarkerTypeOrCustom.BuiltIn(MarkerType.SNOWMAN))
        viewModel.setMarkerQuantity(2L, 4)
        viewModel.placeMarker(59.9500, 30.3500, MarkerTypeOrCustom.BuiltIn(MarkerType.SNOWMAN))
        viewModel.updateMarkerSize(3L, MarkerSize.BOSS)
        viewModel.setMarkerQuantity(3L, 3)
        assertEquals(8, viewModel.uiState.snowmenSmallCount)
        assertEquals(4, viewModel.uiState.snowmenNormalCount)
        assertEquals(3, viewModel.uiState.snowmenBossCount)
    }

    @Test
    fun `decoration size breakdown correct`() {
        viewModel = MarkersViewModel(context, profileName)
        viewModel.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.CITY_DECORATION))
        viewModel.updateMarkerSize(1L, MarkerSize.SMALL)
        viewModel.setMarkerQuantity(1L, 6)
        viewModel.placeMarker(59.9400, 30.3400, MarkerTypeOrCustom.BuiltIn(MarkerType.CITY_DECORATION))
        viewModel.setMarkerQuantity(2L, 3)
        viewModel.placeMarker(59.9500, 30.3500, MarkerTypeOrCustom.BuiltIn(MarkerType.CITY_DECORATION))
        viewModel.updateMarkerSize(3L, MarkerSize.BOSS)
        viewModel.setMarkerQuantity(3L, 2)
        assertEquals(6, viewModel.uiState.decorationsSmallCount)
        assertEquals(3, viewModel.uiState.decorationsNormalCount)
        assertEquals(2, viewModel.uiState.decorationsBossCount)
    }

    @Test
    fun `grinch size breakdown correct`() {
        viewModel = MarkersViewModel(context, profileName)
        viewModel.placeMarker(59.9343, 30.3351, MarkerTypeOrCustom.BuiltIn(MarkerType.GRINCH))
        viewModel.updateMarkerSize(1L, MarkerSize.SMALL)
        viewModel.setMarkerQuantity(1L, 9)
        viewModel.placeMarker(59.9400, 30.3400, MarkerTypeOrCustom.BuiltIn(MarkerType.GRINCH))
        viewModel.setMarkerQuantity(2L, 5)
        viewModel.placeMarker(59.9500, 30.3500, MarkerTypeOrCustom.BuiltIn(MarkerType.GRINCH))
        viewModel.updateMarkerSize(3L, MarkerSize.BOSS)
        viewModel.setMarkerQuantity(3L, 1)
        assertEquals(9, viewModel.uiState.grinchSmallCount)
        assertEquals(5, viewModel.uiState.grinchNormalCount)
        assertEquals(1, viewModel.uiState.grinchBossCount)
    }
}
