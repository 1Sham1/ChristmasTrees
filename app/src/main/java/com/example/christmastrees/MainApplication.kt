package com.example.christmastrees

import android.app.Application
import com.example.christmastrees.util.AudioManager
import com.example.christmastrees.util.ProfileManager
import com.example.christmastrees.util.SettingsManager
import org.osmdroid.config.Configuration

class MainApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        
        // Инициализация SettingsManager для сохранения настроек приложения
        SettingsManager.init(this)

        // Инициализация ProfileManager для управления профилями
        ProfileManager.init(this)

        // Инициализация конфигурации osmdroid напрямую без load()
        // чтобы избежать проблем с регистрацией lifecycle observer
        val config = Configuration.getInstance()
        config.setUserAgentValue("ChristmasTrees/1.0")
        config.tileFileSystemCacheMaxBytes = 50L * 1024 * 1024 * 1024

        // Инициализация AudioManager для фоновой музыки
        AudioManager.init(this)
    }
}
