package com.example.christmastrees.util

import android.content.Context
import android.content.Context.MODE_PRIVATE

object SettingsManager {

    private const val PREFS_NAME = "app_settings"
    private const val KEY_MUSIC_ENABLED = "music_enabled"
    private const val KEY_SNOW_ENABLED = "snow_enabled"
    private const val KEY_SNOW_INTENSITY = "snow_intensity"
    private const val KEY_SNOW_SIZE = "snow_size"
    private const val KEY_SNOW_COUNT = "snow_count"
    private const val KEY_SNOW_OPACITY = "snow_opacity"
    private const val KEY_SNOW_CONFETTI = "snow_confetti"

    private const val MAP_PREFS_NAME = "map_settings"
    private const val KEY_MAP_LAT = "lat"
    private const val KEY_MAP_LON = "lon"
    private const val KEY_MAP_ZOOM = "zoom"
    private const val KEY_WORLD_MAP_MODE = "world_map_mode"
    private const val KEY_MAP_STYLE = "map_style"

    // Layer filter keys
    private const val KEY_LAYER_TREES = "layer_trees"
    private const val KEY_LAYER_SNOWMEN = "layer_snowmen"
    private const val KEY_LAYER_DECORATIONS = "layer_decorations"
    private const val KEY_LAYER_CHARACTERS = "layer_characters"
    private const val KEY_LAYER_CUSTOM = "layer_custom"

    const val MAP_STYLE_DEFAULT = "default"
    const val MAP_STYLE_LIGHT = "light"
    const val MAP_STYLE_DARK = "dark"
    const val MAP_STYLE_NATURE = "nature"

    fun init(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        if (!prefs.contains(KEY_MUSIC_ENABLED)) {
            prefs.edit().putBoolean(KEY_MUSIC_ENABLED, true).apply()
        }
        if (!prefs.contains(KEY_SNOW_ENABLED)) {
            prefs.edit().putBoolean(KEY_SNOW_ENABLED, true).apply()
        }
        if (!prefs.contains(KEY_SNOW_INTENSITY)) {
            prefs.edit().putInt(KEY_SNOW_INTENSITY, 0).apply()
        }
        if (!prefs.contains(KEY_SNOW_SIZE)) {
            prefs.edit().putInt(KEY_SNOW_SIZE, 0).apply()
        }
        if (!prefs.contains(KEY_SNOW_COUNT)) {
            prefs.edit().putInt(KEY_SNOW_COUNT, 0).apply()
        }
        if (!prefs.contains(KEY_SNOW_OPACITY)) {
            prefs.edit().putInt(KEY_SNOW_OPACITY, 0).apply()
        }
        if (!prefs.contains(KEY_SNOW_CONFETTI)) {
            prefs.edit().putBoolean(KEY_SNOW_CONFETTI, false).apply()
        }
    }

    fun isMusicEnabled(context: Context, profileName: String): Boolean {
        val prefs = context.getSharedPreferences("app_settings_$profileName", MODE_PRIVATE)
        return prefs.getBoolean(KEY_MUSIC_ENABLED, true)
    }

    fun saveMusicEnabled(context: Context, enabled: Boolean, profileName: String) {
        val prefs = context.getSharedPreferences("app_settings_$profileName", MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_MUSIC_ENABLED, enabled).apply()
    }

    fun isSnowEnabled(context: Context, profileName: String): Boolean {
        val prefs = context.getSharedPreferences("app_settings_$profileName", MODE_PRIVATE)
        return prefs.getBoolean(KEY_SNOW_ENABLED, true)
    }

    fun saveSnowEnabled(context: Context, enabled: Boolean, profileName: String) {
        val prefs = context.getSharedPreferences("app_settings_$profileName", MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_SNOW_ENABLED, enabled).apply()
    }

    fun getSnowIntensity(context: Context, profileName: String): Int {
        val prefs = context.getSharedPreferences("app_settings_$profileName", MODE_PRIVATE)
        return prefs.getInt(KEY_SNOW_INTENSITY, 0)
    }

    fun saveSnowIntensity(context: Context, intensity: Int, profileName: String) {
        val prefs = context.getSharedPreferences("app_settings_$profileName", MODE_PRIVATE)
        prefs.edit().putInt(KEY_SNOW_INTENSITY, intensity).apply()
    }

    fun getSnowSize(context: Context, profileName: String): Int {
        val prefs = context.getSharedPreferences("app_settings_$profileName", MODE_PRIVATE)
        return prefs.getInt(KEY_SNOW_SIZE, 0)
    }

    fun saveSnowSize(context: Context, size: Int, profileName: String) {
        val prefs = context.getSharedPreferences("app_settings_$profileName", MODE_PRIVATE)
        prefs.edit().putInt(KEY_SNOW_SIZE, size).apply()
    }

    fun getSnowCount(context: Context, profileName: String): Int {
        val prefs = context.getSharedPreferences("app_settings_$profileName", MODE_PRIVATE)
        return prefs.getInt(KEY_SNOW_COUNT, 0)
    }

    fun saveSnowCount(context: Context, count: Int, profileName: String) {
        val prefs = context.getSharedPreferences("app_settings_$profileName", MODE_PRIVATE)
        prefs.edit().putInt(KEY_SNOW_COUNT, count).apply()
    }

    fun getSnowOpacity(context: Context, profileName: String): Int {
        val prefs = context.getSharedPreferences("app_settings_$profileName", MODE_PRIVATE)
        return prefs.getInt(KEY_SNOW_OPACITY, 0)
    }

    fun saveSnowOpacity(context: Context, opacity: Int, profileName: String) {
        val prefs = context.getSharedPreferences("app_settings_$profileName", MODE_PRIVATE)
        prefs.edit().putInt(KEY_SNOW_OPACITY, opacity).apply()
    }

    fun isSnowConfettiEnabled(context: Context, profileName: String): Boolean {
        val prefs = context.getSharedPreferences("app_settings_$profileName", MODE_PRIVATE)
        return prefs.getBoolean(KEY_SNOW_CONFETTI, false)
    }

    fun saveSnowConfettiEnabled(context: Context, enabled: Boolean, profileName: String) {
        val prefs = context.getSharedPreferences("app_settings_$profileName", MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_SNOW_CONFETTI, enabled).apply()
    }

    fun saveMapPosition(context: Context, lat: Float, lon: Float, zoom: Float, profileName: String) {
        val prefs = context.getSharedPreferences("map_settings_$profileName", MODE_PRIVATE)
        prefs.edit()
            .putFloat(KEY_MAP_LAT, lat)
            .putFloat(KEY_MAP_LON, lon)
            .putFloat(KEY_MAP_ZOOM, zoom)
            .apply()
    }

    fun loadMapPosition(context: Context, profileName: String): MapPosition? {
        val prefs = context.getSharedPreferences("map_settings_$profileName", MODE_PRIVATE)
        val lat = prefs.getFloat(KEY_MAP_LAT, 0f)
        val lon = prefs.getFloat(KEY_MAP_LON, 0f)
        val zoom = prefs.getFloat(KEY_MAP_ZOOM, 0f)
        if (lat == 0f && lon == 0f && zoom == 0f) return null
        return MapPosition(lat, lon, zoom)
    }

    data class MapPosition(
        val lat: Float,
        val lon: Float,
        val zoom: Float
    )

    fun isWorldMapEnabled(context: Context, profileName: String): Boolean {
        val prefs = context.getSharedPreferences("app_settings_$profileName", MODE_PRIVATE)
        return prefs.getBoolean(KEY_WORLD_MAP_MODE, false)
    }

    fun saveWorldMapEnabled(context: Context, enabled: Boolean, profileName: String) {
        val prefs = context.getSharedPreferences("app_settings_$profileName", MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_WORLD_MAP_MODE, enabled).apply()
    }

    fun getMapStyle(context: Context, profileName: String): String {
        val prefs = context.getSharedPreferences("app_settings_$profileName", MODE_PRIVATE)
        return prefs.getString(KEY_MAP_STYLE, MAP_STYLE_DEFAULT) ?: MAP_STYLE_DEFAULT
    }

    fun saveMapStyle(context: Context, style: String, profileName: String) {
        val prefs = context.getSharedPreferences("app_settings_$profileName", MODE_PRIVATE)
        prefs.edit().putString(KEY_MAP_STYLE, style).apply()
    }

    // Layer filter helpers
    fun isLayerEnabled(context: Context, category: String, profileName: String): Boolean {
        val prefs = context.getSharedPreferences("app_settings_$profileName", MODE_PRIVATE)
        val defaultValue = true
        return when (category) {
            "trees" -> prefs.getBoolean(KEY_LAYER_TREES, defaultValue)
            "snowmen" -> prefs.getBoolean(KEY_LAYER_SNOWMEN, defaultValue)
            "decorations" -> prefs.getBoolean(KEY_LAYER_DECORATIONS, defaultValue)
            "characters" -> prefs.getBoolean(KEY_LAYER_CHARACTERS, defaultValue)
            "custom" -> prefs.getBoolean(KEY_LAYER_CUSTOM, defaultValue)
            else -> defaultValue
        }
    }

    fun saveLayerEnabled(context: Context, category: String, enabled: Boolean, profileName: String) {
        val prefs = context.getSharedPreferences("app_settings_$profileName", MODE_PRIVATE)
        val edit = prefs.edit()
        when (category) {
            "trees" -> edit.putBoolean(KEY_LAYER_TREES, enabled)
            "snowmen" -> edit.putBoolean(KEY_LAYER_SNOWMEN, enabled)
            "decorations" -> edit.putBoolean(KEY_LAYER_DECORATIONS, enabled)
            "characters" -> edit.putBoolean(KEY_LAYER_CHARACTERS, enabled)
            "custom" -> edit.putBoolean(KEY_LAYER_CUSTOM, enabled)
        }
        edit.apply()
    }

    fun loadAllLayerFilters(context: Context, profileName: String): Map<String, Boolean> {
        return mapOf(
            "trees" to isLayerEnabled(context, "trees", profileName),
            "snowmen" to isLayerEnabled(context, "snowmen", profileName),
            "decorations" to isLayerEnabled(context, "decorations", profileName),
            "characters" to isLayerEnabled(context, "characters", profileName),
            "custom" to isLayerEnabled(context, "custom", profileName)
        )
    }
}
