package com.example.christmastrees.util

import android.app.Application
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [26])
class SettingsManagerTest {

    private lateinit var context: Application

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
    }

    @Test
    fun `init sets default values for music and snow`() {
        SettingsManager.init(context)
        assertTrue(SettingsManager.isMusicEnabled(context, "TestProfile"))
        assertTrue(SettingsManager.isSnowEnabled(context, "TestProfile"))
    }

    @Test
    fun `saveMusicEnabled and isMusicEnabled roundtrip`() {
        SettingsManager.saveMusicEnabled(context, false, "TestProfile")
        assertFalse(SettingsManager.isMusicEnabled(context, "TestProfile"))

        SettingsManager.saveMusicEnabled(context, true, "TestProfile")
        assertTrue(SettingsManager.isMusicEnabled(context, "TestProfile"))
    }

    @Test
    fun `saveSnowEnabled and isSnowEnabled roundtrip`() {
        SettingsManager.saveSnowEnabled(context, false, "TestProfile")
        assertFalse(SettingsManager.isSnowEnabled(context, "TestProfile"))

        SettingsManager.saveSnowEnabled(context, true, "TestProfile")
        assertTrue(SettingsManager.isSnowEnabled(context, "TestProfile"))
    }

    @Test
    fun `saveMapPosition and loadMapPosition roundtrip`() {
        val lat = 59.9343f
        val lon = 30.3351f
        val zoom = 13.5f

        SettingsManager.saveMapPosition(context, lat, lon, zoom, "TestProfile")
        val position = SettingsManager.loadMapPosition(context, "TestProfile")

        assertNotNull(position)
        assertEquals(lat, position!!.lat, 0.001f)
        assertEquals(lon, position.lon, 0.001f)
        assertEquals(zoom, position.zoom, 0.001f)
    }

    @Test
    fun `loadMapPosition returns null when no position saved`() {
        val position = SettingsManager.loadMapPosition(context, "EmptyProfile")
        assertNull(position)
    }

    @Test
    fun `saveWorldMapEnabled and isWorldMapEnabled roundtrip`() {
        assertFalse(SettingsManager.isWorldMapEnabled(context, "TestProfile"))

        SettingsManager.saveWorldMapEnabled(context, true, "TestProfile")
        assertTrue(SettingsManager.isWorldMapEnabled(context, "TestProfile"))

        SettingsManager.saveWorldMapEnabled(context, false, "TestProfile")
        assertFalse(SettingsManager.isWorldMapEnabled(context, "TestProfile"))
    }

    @Test
    fun `getMapStyle returns default when not set`() {
        val style = SettingsManager.getMapStyle(context, "TestProfile")
        assertEquals(SettingsManager.MAP_STYLE_DEFAULT, style)
    }

    @Test
    fun `saveMapStyle and getMapStyle roundtrip for all styles`() {
        for (style in listOf(
            SettingsManager.MAP_STYLE_DEFAULT,
            SettingsManager.MAP_STYLE_LIGHT,
            SettingsManager.MAP_STYLE_DARK,
            SettingsManager.MAP_STYLE_NATURE
        )) {
            SettingsManager.saveMapStyle(context, style, "TestProfile")
            assertEquals(style, SettingsManager.getMapStyle(context, "TestProfile"))
        }
    }

    @Test
    fun `isLayerEnabled returns true by default for all categories`() {
        for (category in listOf("trees", "snowmen", "decorations", "characters", "custom")) {
            assertTrue(SettingsManager.isLayerEnabled(context, category, "TestProfile"))
        }
        // Unknown category also returns true
        assertTrue(SettingsManager.isLayerEnabled(context, "unknown", "TestProfile"))
    }

    @Test
    fun `saveLayerEnabled and isLayerEnabled roundtrip for all categories`() {
        for (category in listOf("trees", "snowmen", "decorations", "characters", "custom")) {
            SettingsManager.saveLayerEnabled(context, category, false, "TestProfile")
            assertFalse(SettingsManager.isLayerEnabled(context, category, "TestProfile"))

            SettingsManager.saveLayerEnabled(context, category, true, "TestProfile")
            assertTrue(SettingsManager.isLayerEnabled(context, category, "TestProfile"))
        }
    }

    @Test
    fun `loadAllLayerFilters returns all categories`() {
        // Disable some layers
        SettingsManager.saveLayerEnabled(context, "trees", false, "TestProfile")
        SettingsManager.saveLayerEnabled(context, "snowmen", false, "TestProfile")

        val filters = SettingsManager.loadAllLayerFilters(context, "TestProfile")

        assertEquals(5, filters.size)
        assertFalse(filters["trees"]!!)
        assertFalse(filters["snowmen"]!!)
        assertTrue(filters["decorations"]!!)
        assertTrue(filters["characters"]!!)
        assertTrue(filters["custom"]!!)
    }

    @Test
    fun `different profiles have separate settings`() {
        // Profile A
        SettingsManager.saveMusicEnabled(context, false, "ProfileA")
        SettingsManager.saveSnowEnabled(context, false, "ProfileA")
        SettingsManager.saveMapPosition(context, 1.0f, 2.0f, 3.0f, "ProfileA")

        // Profile B
        SettingsManager.saveMusicEnabled(context, true, "ProfileB")
        SettingsManager.saveSnowEnabled(context, true, "ProfileB")
        SettingsManager.saveMapPosition(context, 10.0f, 20.0f, 30.0f, "ProfileB")

        // Verify Profile A
        assertFalse(SettingsManager.isMusicEnabled(context, "ProfileA"))
        assertFalse(SettingsManager.isSnowEnabled(context, "ProfileA"))
        val posA = SettingsManager.loadMapPosition(context, "ProfileA")
        assertEquals(1.0f, posA!!.lat, 0.001f)
        assertEquals(2.0f, posA.lon, 0.001f)
        assertEquals(3.0f, posA.zoom, 0.001f)

        // Verify Profile B
        assertTrue(SettingsManager.isMusicEnabled(context, "ProfileB"))
        assertTrue(SettingsManager.isSnowEnabled(context, "ProfileB"))
        val posB = SettingsManager.loadMapPosition(context, "ProfileB")
        assertEquals(10.0f, posB!!.lat, 0.001f)
        assertEquals(20.0f, posB.lon, 0.001f)
        assertEquals(30.0f, posB.zoom, 0.001f)
    }

    @Test
    fun `getSnowIntensity returns default 0 when not set`() {
        val intensity = SettingsManager.getSnowIntensity(context, "TestProfile")
        assertEquals(0, intensity)
    }

    @Test
    fun `saveSnowIntensity and getSnowIntensity roundtrip`() {
        for (level in 0..4) {
            SettingsManager.saveSnowIntensity(context, level, "TestProfile")
            assertEquals(level, SettingsManager.getSnowIntensity(context, "TestProfile"))
        }
    }

    @Test
    fun `getSnowSize returns default 0 when not set`() {
        val size = SettingsManager.getSnowSize(context, "TestProfile")
        assertEquals(0, size)
    }

    @Test
    fun `saveSnowSize and getSnowSize roundtrip`() {
        for (level in 0..4) {
            SettingsManager.saveSnowSize(context, level, "TestProfile")
            assertEquals(level, SettingsManager.getSnowSize(context, "TestProfile"))
        }
    }

    @Test
    fun `getSnowCount returns default 0 when not set`() {
        val count = SettingsManager.getSnowCount(context, "TestProfile")
        assertEquals(0, count)
    }

    @Test
    fun `saveSnowCount and getSnowCount roundtrip`() {
        for (level in 0..4) {
            SettingsManager.saveSnowCount(context, level, "TestProfile")
            assertEquals(level, SettingsManager.getSnowCount(context, "TestProfile"))
        }
    }

    @Test
    fun `snow settings are per-profile`() {
        SettingsManager.saveSnowIntensity(context, 4, "ProfileA")
        SettingsManager.saveSnowSize(context, 3, "ProfileA")
        SettingsManager.saveSnowCount(context, 2, "ProfileA")

        SettingsManager.saveSnowIntensity(context, 0, "ProfileB")
        SettingsManager.saveSnowSize(context, 0, "ProfileB")
        SettingsManager.saveSnowCount(context, 0, "ProfileB")

        assertEquals(4, SettingsManager.getSnowIntensity(context, "ProfileA"))
        assertEquals(3, SettingsManager.getSnowSize(context, "ProfileA"))
        assertEquals(2, SettingsManager.getSnowCount(context, "ProfileA"))

        assertEquals(0, SettingsManager.getSnowIntensity(context, "ProfileB"))
        assertEquals(0, SettingsManager.getSnowSize(context, "ProfileB"))
        assertEquals(0, SettingsManager.getSnowCount(context, "ProfileB"))
    }

    @Test
    fun `getSnowOpacity returns default 0 when not set`() {
        val opacity = SettingsManager.getSnowOpacity(context, "TestProfile")
        assertEquals(0, opacity)
    }

    @Test
    fun `saveSnowOpacity and getSnowOpacity roundtrip`() {
        for (level in 0..10) {
            SettingsManager.saveSnowOpacity(context, level, "TestProfile")
            assertEquals(level, SettingsManager.getSnowOpacity(context, "TestProfile"))
        }
    }

    @Test
    fun `isSnowConfettiEnabled returns default false when not set`() {
        assertFalse(SettingsManager.isSnowConfettiEnabled(context, "TestProfile"))
    }

    @Test
    fun `saveSnowConfettiEnabled and isSnowConfettiEnabled roundtrip`() {
        SettingsManager.saveSnowConfettiEnabled(context, true, "TestProfile")
        assertTrue(SettingsManager.isSnowConfettiEnabled(context, "TestProfile"))

        SettingsManager.saveSnowConfettiEnabled(context, false, "TestProfile")
        assertFalse(SettingsManager.isSnowConfettiEnabled(context, "TestProfile"))
    }

    @Test
    fun `snow opacity and confetti settings are per-profile`() {
        SettingsManager.saveSnowOpacity(context, 3, "ProfileA")
        SettingsManager.saveSnowConfettiEnabled(context, true, "ProfileA")
        SettingsManager.saveSnowOpacity(context, 0, "ProfileB")
        SettingsManager.saveSnowConfettiEnabled(context, false, "ProfileB")

        assertEquals(3, SettingsManager.getSnowOpacity(context, "ProfileA"))
        assertTrue(SettingsManager.isSnowConfettiEnabled(context, "ProfileA"))
        assertEquals(0, SettingsManager.getSnowOpacity(context, "ProfileB"))
        assertFalse(SettingsManager.isSnowConfettiEnabled(context, "ProfileB"))
    }
}
