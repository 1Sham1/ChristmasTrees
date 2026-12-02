package com.example.christmastrees.viewmodel

import android.content.Context
import com.example.christmastrees.util.SettingsManager
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [26])
class MarkersViewModelSnowSettingsTest {

    private lateinit var context: android.app.Application
    private val profileName = "SnowSettingsProfile"

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
        context.getSharedPreferences("app_settings_$profileName", Context.MODE_PRIVATE).edit().clear().apply()
    }

    @Test
    fun `init loads default snow settings`() {
        val viewModel = MarkersViewModel(context, profileName)
        assertTrue(viewModel.uiState.isSnowEnabled)
        assertEquals(0, viewModel.uiState.snowIntensity)
        assertEquals(0, viewModel.uiState.snowSize)
        assertEquals(0, viewModel.uiState.snowCount)
    }

    @Test
    fun `setSnowIntensity updates state and persists`() {
        val viewModel = MarkersViewModel(context, profileName)
        viewModel.setSnowIntensity(3)

        assertEquals(3, viewModel.uiState.snowIntensity)
        assertEquals(3, SettingsManager.getSnowIntensity(context, profileName))
    }

    @Test
    fun `setSnowSize updates state and persists`() {
        val viewModel = MarkersViewModel(context, profileName)
        viewModel.setSnowSize(2)

        assertEquals(2, viewModel.uiState.snowSize)
        assertEquals(2, SettingsManager.getSnowSize(context, profileName))
    }

    @Test
    fun `setSnowCount updates state and persists`() {
        val viewModel = MarkersViewModel(context, profileName)
        viewModel.setSnowCount(4)

        assertEquals(4, viewModel.uiState.snowCount)
        assertEquals(4, SettingsManager.getSnowCount(context, profileName))
    }

    @Test
    fun `toggleSnow toggles state and persists`() {
        val viewModel = MarkersViewModel(context, profileName)
        assertTrue(viewModel.uiState.isSnowEnabled)

        viewModel.toggleSnow()
        assertFalse(viewModel.uiState.isSnowEnabled)
        assertFalse(SettingsManager.isSnowEnabled(context, profileName))

        viewModel.toggleSnow()
        assertTrue(viewModel.uiState.isSnowEnabled)
        assertTrue(SettingsManager.isSnowEnabled(context, profileName))
    }

    @Test
    fun `snow settings persist across ViewModel recreation`() {
        val viewModel1 = MarkersViewModel(context, profileName)
        viewModel1.setSnowIntensity(3)
        viewModel1.setSnowSize(2)
        viewModel1.setSnowCount(4)
        viewModel1.toggleSnow()

        val viewModel2 = MarkersViewModel(context, profileName)
        assertFalse(viewModel2.uiState.isSnowEnabled)
        assertEquals(3, viewModel2.uiState.snowIntensity)
        assertEquals(2, viewModel2.uiState.snowSize)
        assertEquals(4, viewModel2.uiState.snowCount)
    }

    @Test
    fun `snow settings are per-profile`() {
        val vmA = MarkersViewModel(context, "SnowProfileA")
        val vmB = MarkersViewModel(context, "SnowProfileB")

        vmA.setSnowIntensity(4)
        vmB.setSnowIntensity(0)

        assertEquals(4, vmA.uiState.snowIntensity)
        assertEquals(0, vmB.uiState.snowIntensity)

        assertEquals(4, SettingsManager.getSnowIntensity(context, "SnowProfileA"))
        assertEquals(0, SettingsManager.getSnowIntensity(context, "SnowProfileB"))
    }

    @Test
    fun `init loads default snow opacity and confetti`() {
        val viewModel = MarkersViewModel(context, profileName)
        assertEquals(0, viewModel.uiState.snowOpacity)
        assertFalse(viewModel.uiState.isSnowConfettiEnabled)
    }

    @Test
    fun `setSnowOpacity updates state and persists`() {
        val viewModel = MarkersViewModel(context, profileName)
        viewModel.setSnowOpacity(3)

        assertEquals(3, viewModel.uiState.snowOpacity)
        assertEquals(3, com.example.christmastrees.util.SettingsManager.getSnowOpacity(context, profileName))
    }

    @Test
    fun `setSnowConfetti updates state and persists`() {
        val viewModel = MarkersViewModel(context, profileName)
        viewModel.setSnowConfetti(true)

        assertTrue(viewModel.uiState.isSnowConfettiEnabled)
        assertTrue(com.example.christmastrees.util.SettingsManager.isSnowConfettiEnabled(context, profileName))
    }

    @Test
    fun `snow opacity and confetti persist across ViewModel recreation`() {
        val viewModel1 = MarkersViewModel(context, profileName)
        viewModel1.setSnowOpacity(2)
        viewModel1.setSnowConfetti(true)

        val viewModel2 = MarkersViewModel(context, profileName)
        assertEquals(2, viewModel2.uiState.snowOpacity)
        assertTrue(viewModel2.uiState.isSnowConfettiEnabled)
    }
}
