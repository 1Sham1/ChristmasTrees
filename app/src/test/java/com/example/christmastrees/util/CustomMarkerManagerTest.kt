package com.example.christmastrees.util

import android.app.Application
import com.example.christmastrees.data.CustomMarkerType
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [26])
class CustomMarkerManagerTest {

    private lateinit var context: Application

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
    }

    private fun createTestCustomType(id: String = "test-1"): CustomMarkerType {
        return CustomMarkerType(
            id = id,
            name = "Test Marker",
            iconBase64 = "",
            bgColor = 0xFF1B5E20.toInt(),
            borderColor = 0xFFF2C94C.toInt(),
            accentColor = 0xFFE53935.toInt(),
            profileName = "TestProfile"
        )
    }

    @Test
    fun `saveCustomTypes and loadCustomTypes roundtrip`() {
        val types = listOf(createTestCustomType("type-1"), createTestCustomType("type-2"))
        CustomMarkerManager.saveCustomTypes(context, "TestProfile", types)

        val loaded = CustomMarkerManager.loadCustomTypes(context, "TestProfile")

        assertEquals(2, loaded.size)
        assertEquals("type-1", loaded[0].id)
        assertEquals("Test Marker", loaded[0].name)
        assertEquals("type-2", loaded[1].id)
    }

    @Test
    fun `loadCustomTypes returns empty list when nothing saved`() {
        val loaded = CustomMarkerManager.loadCustomTypes(context, "EmptyProfile")
        assertTrue(loaded.isEmpty())
    }

    @Test
    fun `addCustomType adds to existing list`() {
        val existing = listOf(createTestCustomType("existing"))
        CustomMarkerManager.saveCustomTypes(context, "TestProfile", existing)

        val newType = createTestCustomType("new")
        CustomMarkerManager.addCustomType(context, "TestProfile", newType)

        val loaded = CustomMarkerManager.loadCustomTypes(context, "TestProfile")
        assertEquals(2, loaded.size)
        assertTrue(loaded.any { it.id == "existing" })
        assertTrue(loaded.any { it.id == "new" })
    }

    @Test
    fun `deleteCustomType removes type by id`() {
        val types = listOf(
            createTestCustomType("keep-1"),
            createTestCustomType("delete-1"),
            createTestCustomType("keep-2")
        )
        CustomMarkerManager.saveCustomTypes(context, "TestProfile", types)

        CustomMarkerManager.deleteCustomType(context, "TestProfile", "delete-1")

        val loaded = CustomMarkerManager.loadCustomTypes(context, "TestProfile")
        assertEquals(2, loaded.size)
        assertFalse(loaded.any { it.id == "delete-1" })
        assertTrue(loaded.any { it.id == "keep-1" })
        assertTrue(loaded.any { it.id == "keep-2" })
    }

    @Test
    fun `deleteCustomType does nothing for non-existent id`() {
        val types = listOf(createTestCustomType("only-one"))
        CustomMarkerManager.saveCustomTypes(context, "TestProfile", types)

        CustomMarkerManager.deleteCustomType(context, "TestProfile", "non-existent")

        val loaded = CustomMarkerManager.loadCustomTypes(context, "TestProfile")
        assertEquals(1, loaded.size)
        assertEquals("only-one", loaded[0].id)
    }

    @Test
    fun `updateCustomType updates name and colors`() {
        val original = createTestCustomType("update-me")
        CustomMarkerManager.saveCustomTypes(context, "TestProfile", listOf(original))

        val updated = original.copy(name = "Updated Name", bgColor = 0xFFFF0000.toInt())
        CustomMarkerManager.updateCustomType(context, "TestProfile", updated)

        val loaded = CustomMarkerManager.loadCustomTypes(context, "TestProfile")
        assertEquals(1, loaded.size)
        assertEquals("update-me", loaded[0].id)
        assertEquals("Updated Name", loaded[0].name)
        assertEquals(0xFFFF0000.toInt(), loaded[0].bgColor)
    }

    @Test
    fun `updateCustomType does nothing for non-existent id`() {
        val original = createTestCustomType("only-one")
        CustomMarkerManager.saveCustomTypes(context, "TestProfile", listOf(original))

        // Try to update a type with a different id that doesn't exist
        val nonExistent = CustomMarkerType(
            id = "non-existent",
            name = "Should not change",
            iconBase64 = "",
            bgColor = 0,
            borderColor = 0,
            accentColor = 0,
            profileName = "TestProfile"
        )
        CustomMarkerManager.updateCustomType(context, "TestProfile", nonExistent)

        val loaded = CustomMarkerManager.loadCustomTypes(context, "TestProfile")
        assertEquals("only-one", loaded[0].id)
        assertEquals("Test Marker", loaded[0].name) // unchanged
    }

    @Test
    fun `getCustomType returns correct type`() {
        val types = listOf(createTestCustomType("find-me"))
        CustomMarkerManager.saveCustomTypes(context, "TestProfile", types)

        val found = CustomMarkerManager.getCustomType(context, "TestProfile", "find-me")
        assertNotNull(found)
        assertEquals("find-me", found!!.id)
        assertEquals("Test Marker", found.name)
    }

    @Test
    fun `getCustomType returns null for non-existent id`() {
        CustomMarkerManager.saveCustomTypes(context, "TestProfile", emptyList())
        val found = CustomMarkerManager.getCustomType(context, "TestProfile", "non-existent")
        assertNull(found)
    }

    @Test
    fun `clearProfile removes all custom types`() {
        val types = listOf(createTestCustomType("type-1"), createTestCustomType("type-2"))
        CustomMarkerManager.saveCustomTypes(context, "TestProfile", types)

        CustomMarkerManager.clearProfile(context, "TestProfile")

        val loaded = CustomMarkerManager.loadCustomTypes(context, "TestProfile")
        assertTrue(loaded.isEmpty())
    }

    @Test
    fun `different profiles have separate custom types`() {
        CustomMarkerManager.saveCustomTypes(context, "ProfileA", listOf(createTestCustomType("a-1")))
        CustomMarkerManager.saveCustomTypes(context, "ProfileB", listOf(createTestCustomType("b-1")))

        val typesA = CustomMarkerManager.loadCustomTypes(context, "ProfileA")
        val typesB = CustomMarkerManager.loadCustomTypes(context, "ProfileB")

        assertEquals(1, typesA.size)
        assertEquals("a-1", typesA[0].id)
        assertEquals(1, typesB.size)
        assertEquals("b-1", typesB[0].id)
    }
}
