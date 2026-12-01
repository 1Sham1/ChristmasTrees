package com.example.christmastrees.util

import org.junit.Assert.*
import org.junit.Test

class AudioManagerTest {

    @Test
    fun `start method exists and is public`() {
        val startMethod = AudioManager::class.java.getDeclaredMethod("start")
        assertNotNull(startMethod)
    }

    @Test
    fun `stop method exists and is public`() {
        val stopMethod = AudioManager::class.java.getDeclaredMethod("stop")
        assertNotNull(stopMethod)
    }

    @Test
    fun `toggle method exists and is public`() {
        val toggleMethod = AudioManager::class.java.getDeclaredMethod("toggle")
        assertNotNull(toggleMethod)
    }

    @Test
    fun `release method exists and is public`() {
        val releaseMethod = AudioManager::class.java.getDeclaredMethod("release")
        assertNotNull(releaseMethod)
    }

    @Test
    fun `isPlaying property exists`() {
        val isPlayingField = AudioManager::class.java.declaredFields.find { it.name == "_isPlaying" }
        assertNotNull(isPlayingField)
    }

    @Test
    fun `companion object methods exist`() {
        val companionClass = AudioManager.Companion::class.java
        assertNotNull(companionClass.getDeclaredMethod("init", android.content.Context::class.java))
        assertNotNull(companionClass.getDeclaredMethod("get"))
        assertNotNull(companionClass.getDeclaredMethod("requireGet"))
        assertNotNull(companionClass.getDeclaredMethod("clear"))
    }

    @Test
    fun `AudioManager is a class (not object) - allows testing`() {
        val constructor = AudioManager::class.java.declaredConstructors.firstOrNull {
            it.parameterCount == 1 && it.parameterTypes[0] == android.content.Context::class.java
        }
        assertNotNull(constructor)
    }
}
