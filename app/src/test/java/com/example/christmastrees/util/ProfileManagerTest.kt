package com.example.christmastrees.util

import android.app.Application
import android.net.Uri
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [26])
class ProfileManagerTest {

    private lateinit var context: Application

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
        // Reset profiles before each test
        val prefs = context.getSharedPreferences("profiles_data", android.content.Context.MODE_PRIVATE)
        prefs.edit().clear().apply()
    }

    @Test
    fun `init creates Default profile on first run`() {
        ProfileManager.init(context)
        val profiles = ProfileManager.getProfileNames(context)
        assertTrue(profiles.contains("Default"))
        assertEquals("Default", ProfileManager.getActiveProfile(context))
    }

    @Test
    fun `getProfileNames returns list of profiles`() {
        ProfileManager.init(context)
        ProfileManager.createProfile(context, "Profile1")
        ProfileManager.createProfile(context, "Profile2")

        val profiles = ProfileManager.getProfileNames(context)
        assertEquals(3, profiles.size)
        assertTrue(profiles.contains("Default"))
        assertTrue(profiles.contains("Profile1"))
        assertTrue(profiles.contains("Profile2"))
    }

    @Test
    fun `getActiveProfile returns current active profile`() {
        ProfileManager.init(context)
        assertEquals("Default", ProfileManager.getActiveProfile(context))

        ProfileManager.createProfile(context, "NewProfile")
        ProfileManager.setActiveProfile(context, "NewProfile")
        assertEquals("NewProfile", ProfileManager.getActiveProfile(context))

        ProfileManager.setActiveProfile(context, "Default")
        assertEquals("Default", ProfileManager.getActiveProfile(context))
    }

    @Test
    fun `createProfile creates new profile successfully`() {
        ProfileManager.init(context)
        val result = ProfileManager.createProfile(context, "NewProfile")
        assertTrue(result)
        assertTrue(ProfileManager.getProfileNames(context).contains("NewProfile"))
    }

    @Test
    fun `createProfile fails for empty name`() {
        ProfileManager.init(context)
        val result = ProfileManager.createProfile(context, "")
        assertFalse(result)
    }

    @Test
    fun `createProfile fails for blank name`() {
        ProfileManager.init(context)
        val result = ProfileManager.createProfile(context, "   ")
        assertFalse(result)
    }

    @Test
    fun `createProfile fails for Default name`() {
        ProfileManager.init(context)
        val result = ProfileManager.createProfile(context, "Default")
        assertFalse(result)
    }

    @Test
    fun `createProfile fails for duplicate name`() {
        ProfileManager.init(context)
        ProfileManager.createProfile(context, "DupProfile")
        val result = ProfileManager.createProfile(context, "DupProfile")
        assertFalse(result)
    }

    @Test
    fun `deleteProfile deletes successfully`() {
        ProfileManager.init(context)
        ProfileManager.createProfile(context, "ToDelete")
        assertTrue(ProfileManager.getProfileNames(context).contains("ToDelete"))

        val result = ProfileManager.deleteProfile(context, "ToDelete")
        assertTrue(result)
        assertFalse(ProfileManager.getProfileNames(context).contains("ToDelete"))
    }

    @Test
    fun `deleteProfile fails for Default`() {
        ProfileManager.init(context)
        val result = ProfileManager.deleteProfile(context, "Default")
        assertFalse(result)
        assertTrue(ProfileManager.getProfileNames(context).contains("Default"))
    }

    @Test
    fun `deleteProfile switches to Default when deleting active profile`() {
        ProfileManager.init(context)
        ProfileManager.createProfile(context, "ActiveToDelete")
        ProfileManager.setActiveProfile(context, "ActiveToDelete")
        assertEquals("ActiveToDelete", ProfileManager.getActiveProfile(context))

        ProfileManager.deleteProfile(context, "ActiveToDelete")
        assertEquals("Default", ProfileManager.getActiveProfile(context))
    }

    @Test
    fun `renameProfile renames successfully`() {
        ProfileManager.init(context)
        ProfileManager.createProfile(context, "OldName")
        val result = ProfileManager.renameProfile(context, "OldName", "NewName")
        assertTrue(result)
        assertTrue(ProfileManager.getProfileNames(context).contains("NewName"))
        assertFalse(ProfileManager.getProfileNames(context).contains("OldName"))
    }

    @Test
    fun `renameProfile fails for empty name`() {
        ProfileManager.init(context)
        ProfileManager.createProfile(context, "SomeProfile")
        val result = ProfileManager.renameProfile(context, "SomeProfile", "")
        assertFalse(result)
    }

    @Test
    fun `renameProfile fails for Default name`() {
        ProfileManager.init(context)
        ProfileManager.createProfile(context, "SomeProfile")
        val result = ProfileManager.renameProfile(context, "SomeProfile", "Default")
        assertFalse(result)
    }

    @Test
    fun `renameProfile fails for duplicate name`() {
        ProfileManager.init(context)
        ProfileManager.createProfile(context, "Profile1")
        ProfileManager.createProfile(context, "Profile2")
        val result = ProfileManager.renameProfile(context, "Profile1", "Profile2")
        assertFalse(result)
    }

    @Test
    fun `renameProfile preserves active profile reference`() {
        ProfileManager.init(context)
        ProfileManager.createProfile(context, "OldName")
        ProfileManager.setActiveProfile(context, "OldName")
        ProfileManager.renameProfile(context, "OldName", "NewName")
        assertEquals("NewName", ProfileManager.getActiveProfile(context))
    }

    @Test
    fun `renameProfile Default creates new Default`() {
        ProfileManager.init(context)
        ProfileManager.createProfile(context, "Profile1")
        ProfileManager.renameProfile(context, "Default", "CustomDefault")

        val profiles = ProfileManager.getProfileNames(context)
        assertTrue(profiles.contains("CustomDefault"))
        assertTrue(profiles.contains("Default"))
    }

    @Test
    fun `exportProfileToJson exports with markers`() {
        ProfileManager.init(context)

        // Save some markers to the profile's storage
        val markerPrefs = context.getSharedPreferences("markers_data_Default", android.content.Context.MODE_PRIVATE)
        markerPrefs.edit().putString("markers_json", "[{\"id\":1,\"latitude\":59.9343,\"longitude\":30.3351,\"type\":\"CHRISTMAS_TREE\",\"name\":\"Ёлка\",\"timestamp\":1000}]").apply()

        // Create a temp file for export
        val tempFile = File.createTempFile("export", ".json")
        val uri = android.net.Uri.fromFile(tempFile)

        val result = ProfileManager.exportProfileToJson(context, "Default", uri)
        assertTrue(result.isSuccess)

        // Read and verify
        val json = tempFile.readText()
        assertTrue(json.contains("CHRISTMAS_TREE"))
        assertTrue(json.contains("Ёлка"))

        tempFile.delete()
    }

    @Test
    fun `importProfileFromJson imports with validation`() {
        ProfileManager.init(context)
        ProfileManager.createProfile(context, "TargetProfile")

        // Create a valid export JSON
        val json = """
            {
                "version": 2,
                "exportedProfile": "Source",
                "markers": [{"id":1,"latitude":59.9343,"longitude":30.3351,"type":"SNOWMAN","name":"Снеговик","timestamp":1000}],
                "customMarkerTypes": [],
                "musicEnabled": false,
                "snowEnabled": true,
                "mapLat": 59.9343f,
                "mapLon": 30.3351f,
                "mapZoom": 13.0f
            }
        """.trimIndent()

        val tempFile = File.createTempFile("import", ".json")
        tempFile.writeText(json)
        val uri = android.net.Uri.fromFile(tempFile)

        val result = ProfileManager.importProfileFromJson(context, uri, "TargetProfile")
        assertTrue(result.isSuccess)

        // Verify markers were imported
        val markerPrefs = context.getSharedPreferences("markers_data_TargetProfile", android.content.Context.MODE_PRIVATE)
        val markersJson = markerPrefs.getString("markers_json", null)
        assertNotNull(markersJson)
        assertTrue(markersJson!!.contains("SNOWMAN"))

        tempFile.delete()
    }

    @Test
    fun `importProfileFromJson fails for non-existent profile`() {
        ProfileManager.init(context)

        val json = """
            {
                "version": 2,
                "exportedProfile": "Source",
                "markers": [],
                "customMarkerTypes": [],
                "musicEnabled": true,
                "snowEnabled": true,
                "mapLat": 0f,
                "mapLon": 0f,
                "mapZoom": 0f
            }
        """.trimIndent()

        val tempFile = File.createTempFile("import", ".json")
        tempFile.writeText(json)
        val uri = android.net.Uri.fromFile(tempFile)

        val result = ProfileManager.importProfileFromJson(context, uri, "NonExistentProfile")
        assertTrue(result.isFailure)

        tempFile.delete()
    }

    @Test
    fun `importProfileFromJson fails for wrong version`() {
        ProfileManager.init(context)
        ProfileManager.createProfile(context, "TargetProfile")

        val json = """
            {
                "version": 999,
                "exportedProfile": "Source",
                "markers": [],
                "customMarkerTypes": [],
                "musicEnabled": true,
                "snowEnabled": true,
                "mapLat": 0f,
                "mapLon": 0f,
                "mapZoom": 0f
            }
        """.trimIndent()

        val tempFile = File.createTempFile("import", ".json")
        tempFile.writeText(json)
        val uri = android.net.Uri.fromFile(tempFile)

        val result = ProfileManager.importProfileFromJson(context, uri, "TargetProfile")
        assertTrue(result.isFailure)

        tempFile.delete()
    }

    @Test
    fun `migrateDataToProfile migrates existing data`() {
        // Create old-style SharedPreferences (without profile suffix)
        val oldMarkerPrefs = context.getSharedPreferences("markers_data", android.content.Context.MODE_PRIVATE)
        oldMarkerPrefs.edit().putString("markers_json", "[{\"id\":1}]").apply()

        val oldSettingsPrefs = context.getSharedPreferences("app_settings", android.content.Context.MODE_PRIVATE)
        oldSettingsPrefs.edit().putBoolean("music_enabled", false).apply()

        val oldMapPrefs = context.getSharedPreferences("map_settings", android.content.Context.MODE_PRIVATE)
        oldMapPrefs.edit().putFloat("lat", 59.9343f).apply()

        ProfileManager.init(context)
        ProfileManager.migrateDataToProfile(context, "Default")

        // Verify data was migrated
        val migratedMarkerPrefs = context.getSharedPreferences("markers_data_Default", android.content.Context.MODE_PRIVATE)
        assertNotNull(migratedMarkerPrefs.getString("markers_json", null))

        val migratedSettingsPrefs = context.getSharedPreferences("app_settings_Default", android.content.Context.MODE_PRIVATE)
        assertFalse(migratedSettingsPrefs.getBoolean("music_enabled", true))

        val migratedMapPrefs = context.getSharedPreferences("map_settings_Default", android.content.Context.MODE_PRIVATE)
        assertEquals(59.9343f, migratedMapPrefs.getFloat("lat", 0f), 0.001f)
    }
}
