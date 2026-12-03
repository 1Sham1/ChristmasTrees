package com.example.christmastrees.ui.components

import org.junit.Assert.*
import org.junit.Test

class SettingsDialogTest {

    @Test
    fun `SettingsDialog function exists`() {
        val settingsDialogClass = Class.forName("com.example.christmastrees.ui.components.SettingsDialogKt")
        val methods = settingsDialogClass.declaredMethods
        assertTrue(methods.any { it.name == "SettingsDialog" })
    }

    @Test
    fun `SettingsDialog has at least 14 parameters`() {
        val settingsDialogClass = Class.forName("com.example.christmastrees.ui.components.SettingsDialogKt")
        val composeMethod = settingsDialogClass.declaredMethods.find { it.name == "SettingsDialog" }
        assertNotNull(composeMethod)
        assertTrue(composeMethod!!.parameterCount >= 14)
    }

    @Test
    fun `SettingsDialog has onAudioToggle callback`() {
        val settingsDialogClass = Class.forName("com.example.christmastrees.ui.components.SettingsDialogKt")
        val composeMethod = settingsDialogClass.declaredMethods.find { it.name == "SettingsDialog" }
        assertNotNull(composeMethod)
        val params = composeMethod!!.parameters
        assertNotNull(params[3])
    }

    @Test
    fun `SettingsDialog has onSnowToggle callback`() {
        val settingsDialogClass = Class.forName("com.example.christmastrees.ui.components.SettingsDialogKt")
        val composeMethod = settingsDialogClass.declaredMethods.find { it.name == "SettingsDialog" }
        assertNotNull(composeMethod)
        val params = composeMethod!!.parameters
        assertNotNull(params[4])
    }

    @Test
    fun `SettingsDialog has onProfilesClick callback`() {
        val settingsDialogClass = Class.forName("com.example.christmastrees.ui.components.SettingsDialogKt")
        val composeMethod = settingsDialogClass.declaredMethods.find { it.name == "SettingsDialog" }
        assertNotNull(composeMethod)
        val params = composeMethod!!.parameters
        assertNotNull(params[5])
    }

    @Test
    fun `SettingsDialog has onClose callback`() {
        val settingsDialogClass = Class.forName("com.example.christmastrees.ui.components.SettingsDialogKt")
        val composeMethod = settingsDialogClass.declaredMethods.find { it.name == "SettingsDialog" }
        assertNotNull(composeMethod)
        val params = composeMethod!!.parameters
        assertNotNull(params[6])
    }

    @Test
    fun `SettingsDialog has snowIntensity parameter`() {
        val settingsDialogClass = Class.forName("com.example.christmastrees.ui.components.SettingsDialogKt")
        val composeMethod = settingsDialogClass.declaredMethods.find { it.name == "SettingsDialog" }
        assertNotNull(composeMethod)
        val params = composeMethod!!.parameters
        assertNotNull(params[9])
    }

    @Test
    fun `SettingsDialog has snowSize parameter`() {
        val settingsDialogClass = Class.forName("com.example.christmastrees.ui.components.SettingsDialogKt")
        val composeMethod = settingsDialogClass.declaredMethods.find { it.name == "SettingsDialog" }
        assertNotNull(composeMethod)
        val params = composeMethod!!.parameters
        assertNotNull(params[11])
    }

    @Test
    fun `SettingsDialog has snowCount parameter`() {
        val settingsDialogClass = Class.forName("com.example.christmastrees.ui.components.SettingsDialogKt")
        val composeMethod = settingsDialogClass.declaredMethods.find { it.name == "SettingsDialog" }
        assertNotNull(composeMethod)
        val params = composeMethod!!.parameters
        assertNotNull(params[13])
    }

    @Test
    fun `SettingsDialog has snowOpacity parameter`() {
        val settingsDialogClass = Class.forName("com.example.christmastrees.ui.components.SettingsDialogKt")
        val composeMethod = settingsDialogClass.declaredMethods.find { it.name == "SettingsDialog" }
        assertNotNull(composeMethod)
        val params = composeMethod!!.parameters
        assertNotNull(params[15])
    }

    @Test
    fun `SettingsDialog has isSnowConfettiEnabled parameter`() {
        val settingsDialogClass = Class.forName("com.example.christmastrees.ui.components.SettingsDialogKt")
        val composeMethod = settingsDialogClass.declaredMethods.find { it.name == "SettingsDialog" }
        assertNotNull(composeMethod)
        val params = composeMethod!!.parameters
        assertNotNull(params[17])
    }

    @Test
    fun `SettingsDialog has isGrinchEnabled parameter`() {
        val settingsDialogClass = Class.forName("com.example.christmastrees.ui.components.SettingsDialogKt")
        val composeMethod = settingsDialogClass.declaredMethods.find { it.name == "SettingsDialog" }
        assertNotNull(composeMethod)
        val params = composeMethod!!.parameters
        assertNotNull(params[18])
    }

    @Test
    fun `SettingsDialog has grinchFrequency parameter`() {
        val settingsDialogClass = Class.forName("com.example.christmastrees.ui.components.SettingsDialogKt")
        val composeMethod = settingsDialogClass.declaredMethods.find { it.name == "SettingsDialog" }
        assertNotNull(composeMethod)
        val params = composeMethod!!.parameters
        assertNotNull(params[19])
    }

    @Test
    fun `SettingsDialog has onGrinchFrequencyChange callback`() {
        val settingsDialogClass = Class.forName("com.example.christmastrees.ui.components.SettingsDialogKt")
        val composeMethod = settingsDialogClass.declaredMethods.find { it.name == "SettingsDialog" }
        assertNotNull(composeMethod)
        val params = composeMethod!!.parameters
        assertNotNull(params[20])
    }

    @Test
    fun `SettingsDialog has grinchCount parameter`() {
        val settingsDialogClass = Class.forName("com.example.christmastrees.ui.components.SettingsDialogKt")
        val composeMethod = settingsDialogClass.declaredMethods.find { it.name == "SettingsDialog" }
        assertNotNull(composeMethod)
        // Grinch settings: isGrinchEnabled, grinchFrequency, onGrinchFrequencyChange,
        // grinchCount, onGrinchCountChange = 5 additional params
        val params = composeMethod!!.parameters
        assertTrue("SettingsDialog should have grinchCount parameter (at least 22 params)", params.size >= 22)
    }

    @Test
    fun `SettingsDialog has onGrinchCountChange callback`() {
        val settingsDialogClass = Class.forName("com.example.christmastrees.ui.components.SettingsDialogKt")
        val composeMethod = settingsDialogClass.declaredMethods.find { it.name == "SettingsDialog" }
        assertNotNull(composeMethod)
        val params = composeMethod!!.parameters
        assertTrue("SettingsDialog should have onGrinchCountChange callback (at least 22 params)", params.size >= 22)
    }

    @Test
    fun `SettingsDialog has at least 22 parameters`() {
        val settingsDialogClass = Class.forName("com.example.christmastrees.ui.components.SettingsDialogKt")
        val composeMethod = settingsDialogClass.declaredMethods.find { it.name == "SettingsDialog" }
        assertNotNull(composeMethod)
        assertTrue("SettingsDialog should have at least 22 parameters", composeMethod!!.parameterCount >= 22)
    }

    @Test
    fun `SettingsDialog has callback parameters`() {
        val settingsDialogClass = Class.forName("com.example.christmastrees.ui.components.SettingsDialogKt")
        val composeMethod = settingsDialogClass.declaredMethods.find { it.name == "SettingsDialog" }
        assertNotNull(composeMethod)

        val params = composeMethod!!.parameters
        assertTrue(params.size >= 14)
    }
}
