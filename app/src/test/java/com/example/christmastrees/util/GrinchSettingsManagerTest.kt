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
class GrinchSettingsManagerTest {

    private lateinit var context: Application
    private val testProfile = "test_profile_grinch"

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
        // Очищаем настройки перед каждым тестом
        context.getSharedPreferences("grinch_settings_$testProfile", android.content.Context.MODE_PRIVATE)
            .edit()
            .clear()
            .apply()
    }

    @Test
    fun `init sets default enabled to true`() {
        GrinchSettingsManager.init(context, testProfile)
        assertTrue(GrinchSettingsManager.isEnabled(context, testProfile))
    }

    @Test
    fun `init sets default frequency to medium`() {
        GrinchSettingsManager.init(context, testProfile)
        assertEquals(GrinchSettingsManager.FREQUENCY_MEDIUM, GrinchSettingsManager.getFrequency(context, testProfile))
    }

    @Test
    fun `save and load enabled`() {
        GrinchSettingsManager.init(context, testProfile)

        GrinchSettingsManager.saveEnabled(context, false, testProfile)
        assertFalse(GrinchSettingsManager.isEnabled(context, testProfile))

        GrinchSettingsManager.saveEnabled(context, true, testProfile)
        assertTrue(GrinchSettingsManager.isEnabled(context, testProfile))
    }

    @Test
    fun `save and load frequency`() {
        GrinchSettingsManager.init(context, testProfile)

        GrinchSettingsManager.saveFrequency(context, GrinchSettingsManager.FREQUENCY_OFF, testProfile)
        assertEquals(GrinchSettingsManager.FREQUENCY_OFF, GrinchSettingsManager.getFrequency(context, testProfile))

        GrinchSettingsManager.saveFrequency(context, GrinchSettingsManager.FREQUENCY_LOW, testProfile)
        assertEquals(GrinchSettingsManager.FREQUENCY_LOW, GrinchSettingsManager.getFrequency(context, testProfile))

        GrinchSettingsManager.saveFrequency(context, GrinchSettingsManager.FREQUENCY_MEDIUM, testProfile)
        assertEquals(GrinchSettingsManager.FREQUENCY_MEDIUM, GrinchSettingsManager.getFrequency(context, testProfile))

        GrinchSettingsManager.saveFrequency(context, GrinchSettingsManager.FREQUENCY_HIGH, testProfile)
        assertEquals(GrinchSettingsManager.FREQUENCY_HIGH, GrinchSettingsManager.getFrequency(context, testProfile))
    }

    @Test
    fun `default values without init`() {
        // Без init должны вернуться значения по умолчанию
        assertFalse(context.getSharedPreferences("grinch_settings_$testProfile", android.content.Context.MODE_PRIVATE).contains("grinch_enabled"))
        assertFalse(context.getSharedPreferences("grinch_settings_$testProfile", android.content.Context.MODE_PRIVATE).contains("grinch_frequency"))
    }

    @Test
    fun `frequency constants have correct values`() {
        assertEquals(0, GrinchSettingsManager.FREQUENCY_OFF)
        assertEquals(1, GrinchSettingsManager.FREQUENCY_LOW)
        assertEquals(2, GrinchSettingsManager.FREQUENCY_MEDIUM)
        assertEquals(3, GrinchSettingsManager.FREQUENCY_HIGH)
    }

    @Test
    fun `settings are profile-specific`() {
        val profile1 = "profile_a"
        val profile2 = "profile_b"

        GrinchSettingsManager.init(context, profile1)
        GrinchSettingsManager.init(context, profile2)

        GrinchSettingsManager.saveEnabled(context, false, profile1)
        GrinchSettingsManager.saveFrequency(context, GrinchSettingsManager.FREQUENCY_LOW, profile1)

        // Профиль 1 должен иметь сохранённые значения
        assertFalse(GrinchSettingsManager.isEnabled(context, profile1))
        assertEquals(GrinchSettingsManager.FREQUENCY_LOW, GrinchSettingsManager.getFrequency(context, profile1))

        // Профиль 2 должен иметь значения по умолчанию
        assertTrue(GrinchSettingsManager.isEnabled(context, profile2))
        assertEquals(GrinchSettingsManager.FREQUENCY_MEDIUM, GrinchSettingsManager.getFrequency(context, profile2))
    }

    @Test
    fun `enabled persists across reads`() {
        GrinchSettingsManager.init(context, testProfile)

        // Устанавливаем false
        GrinchSettingsManager.saveEnabled(context, false, testProfile)
        assertFalse(GrinchSettingsManager.isEnabled(context, testProfile))

        // Читаем несколько раз
        val read1 = GrinchSettingsManager.isEnabled(context, testProfile)
        val read2 = GrinchSettingsManager.isEnabled(context, testProfile)
        val read3 = GrinchSettingsManager.isEnabled(context, testProfile)

        assertFalse(read1)
        assertFalse(read2)
        assertFalse(read3)
    }

    @Test
    fun `frequency persists across reads`() {
        GrinchSettingsManager.init(context, testProfile)

        GrinchSettingsManager.saveFrequency(context, GrinchSettingsManager.FREQUENCY_HIGH, testProfile)

        val read1 = GrinchSettingsManager.getFrequency(context, testProfile)
        val read2 = GrinchSettingsManager.getFrequency(context, testProfile)

        assertEquals(GrinchSettingsManager.FREQUENCY_HIGH, read1)
        assertEquals(GrinchSettingsManager.FREQUENCY_HIGH, read2)
    }
}
