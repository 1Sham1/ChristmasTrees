package com.example.christmastrees.data

import com.example.christmastrees.viewmodel.Marker
import com.google.gson.Gson
import org.junit.Assert.*
import org.junit.Test

class ExportProfileTest {

    private val gson = Gson()

    @Test
    fun `ExportProfile serializes and deserializes correctly`() {
        val markers = listOf(
            Marker(1L, 59.9343, 30.3351, "CHRISTMAS_TREE", "Ёлка", System.currentTimeMillis()),
            Marker(2L, 59.9400, 30.3400, "SNOWMAN", "Снеговик", System.currentTimeMillis())
        )
        val customTypes = listOf(
            CustomMarkerType("test-1", "Test", "", 0, 0, 0, "Default")
        )

        val exportProfile = ExportProfile(
            version = EXPORT_VERSION,
            exportedProfile = "TestProfile",
            markers = markers,
            customMarkerTypes = customTypes,
            musicEnabled = false,
            snowEnabled = true,
            mapLat = 59.9343f,
            mapLon = 30.3351f,
            mapZoom = 13.0f
        )

        val json = gson.toJson(exportProfile)
        val deserialized = gson.fromJson(json, ExportProfile::class.java)

        assertEquals(exportProfile.version, deserialized.version)
        assertEquals(exportProfile.exportedProfile, deserialized.exportedProfile)
        assertEquals(exportProfile.markers.size, deserialized.markers.size)
        assertEquals(exportProfile.customMarkerTypes.size, deserialized.customMarkerTypes.size)
        assertEquals(exportProfile.musicEnabled, deserialized.musicEnabled)
        assertEquals(exportProfile.snowEnabled, deserialized.snowEnabled)
        assertEquals(exportProfile.mapLat, deserialized.mapLat, 0.001f)
        assertEquals(exportProfile.mapLon, deserialized.mapLon, 0.001f)
        assertEquals(exportProfile.mapZoom, deserialized.mapZoom, 0.001f)
    }

    @Test
    fun `ExportProfile with empty lists serializes correctly`() {
        val exportProfile = ExportProfile(
            version = EXPORT_VERSION,
            exportedProfile = "EmptyProfile",
            markers = emptyList(),
            customMarkerTypes = emptyList()
        )

        val json = gson.toJson(exportProfile)
        val deserialized = gson.fromJson(json, ExportProfile::class.java)

        assertEquals(exportProfile.exportedProfile, deserialized.exportedProfile)
        assertTrue(deserialized.markers.isEmpty())
        assertTrue(deserialized.customMarkerTypes.isEmpty())
        // Default values
        assertTrue(deserialized.musicEnabled)
        assertTrue(deserialized.snowEnabled)
        assertEquals(0f, deserialized.mapLat, 0.001f)
        assertEquals(0f, deserialized.mapLon, 0.001f)
        assertEquals(0f, deserialized.mapZoom, 0.001f)
    }

    @Test
    fun `ExportProfile default version matches constant`() {
        val exportProfile = ExportProfile(
            version = EXPORT_VERSION,
            exportedProfile = "Test",
            markers = emptyList()
        )
        assertEquals(EXPORT_VERSION, exportProfile.version)
    }

    @Test
    fun `ExportProfile markers roundtrip preserves data`() {
        val originalMarkers = listOf(
            Marker(1L, 59.9343, 30.3351, "CHRISTMAS_TREE", "Ёлка 1", 1000L, quantity = 5, size = "NORMAL"),
            Marker(2L, 59.9400, 30.3400, "SNOWMAN", "Снеговик", 2000L, quantity = 1, size = "SMALL"),
            Marker(3L, 59.9500, 30.3500, "GRINCH", "Гринч", 3000L, quantity = 10, size = "BOSS")
        )

        val exportProfile = ExportProfile(
            version = EXPORT_VERSION,
            exportedProfile = "Test",
            markers = originalMarkers
        )

        val json = gson.toJson(exportProfile)
        val deserialized = gson.fromJson(json, ExportProfile::class.java)

        assertEquals(originalMarkers.size, deserialized.markers.size)
        for (i in originalMarkers.indices) {
            assertEquals(originalMarkers[i].id, deserialized.markers[i].id)
            assertEquals(originalMarkers[i].latitude, deserialized.markers[i].latitude, 0.0001)
            assertEquals(originalMarkers[i].longitude, deserialized.markers[i].longitude, 0.0001)
            assertEquals(originalMarkers[i].type, deserialized.markers[i].type)
            assertEquals(originalMarkers[i].name, deserialized.markers[i].name)
            assertEquals(originalMarkers[i].quantity, deserialized.markers[i].quantity)
            assertEquals(originalMarkers[i].size, deserialized.markers[i].size)
        }
    }
}
