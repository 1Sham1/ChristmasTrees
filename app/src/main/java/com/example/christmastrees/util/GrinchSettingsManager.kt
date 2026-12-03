package com.example.christmastrees.util

import android.content.Context
import android.content.Context.MODE_PRIVATE

object GrinchSettingsManager {

    private const val KEY_ENABLED = "grinch_enabled"
    private const val KEY_FREQUENCY = "grinch_frequency"
    private const val KEY_COUNT = "grinch_count"

    const val FREQUENCY_OFF = 0
    const val FREQUENCY_LOW = 1
    const val FREQUENCY_MEDIUM = 2
    const val FREQUENCY_HIGH = 3
    const val COUNT_MIN = 1
    const val COUNT_MAX = 3
    const val COUNT_DEFAULT = 1

    fun init(context: Context, profileName: String) {
        val prefs = context.getSharedPreferences("grinch_settings_$profileName", MODE_PRIVATE)
        if (!prefs.contains(KEY_ENABLED)) {
            prefs.edit().putBoolean(KEY_ENABLED, true).apply()
        }
        if (!prefs.contains(KEY_FREQUENCY)) {
            prefs.edit().putInt(KEY_FREQUENCY, FREQUENCY_MEDIUM).apply()
        }
        if (!prefs.contains(KEY_COUNT)) {
            prefs.edit().putInt(KEY_COUNT, COUNT_DEFAULT).apply()
        }
    }

    fun isEnabled(context: Context, profileName: String): Boolean {
        val prefs = context.getSharedPreferences("grinch_settings_$profileName", MODE_PRIVATE)
        return prefs.getBoolean(KEY_ENABLED, true)
    }

    fun saveEnabled(context: Context, enabled: Boolean, profileName: String) {
        val prefs = context.getSharedPreferences("grinch_settings_$profileName", MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_ENABLED, enabled).apply()
    }

    fun getFrequency(context: Context, profileName: String): Int {
        val prefs = context.getSharedPreferences("grinch_settings_$profileName", MODE_PRIVATE)
        return prefs.getInt(KEY_FREQUENCY, FREQUENCY_MEDIUM)
    }

    fun saveFrequency(context: Context, frequency: Int, profileName: String) {
        val prefs = context.getSharedPreferences("grinch_settings_$profileName", MODE_PRIVATE)
        prefs.edit().putInt(KEY_FREQUENCY, frequency).apply()
    }

    fun getCount(context: Context, profileName: String): Int {
        val prefs = context.getSharedPreferences("grinch_settings_$profileName", MODE_PRIVATE)
        return prefs.getInt(KEY_COUNT, COUNT_DEFAULT)
    }

    fun saveCount(context: Context, count: Int, profileName: String) {
        val prefs = context.getSharedPreferences("grinch_settings_$profileName", MODE_PRIVATE)
        prefs.edit().putInt(KEY_COUNT, count.coerceIn(COUNT_MIN, COUNT_MAX)).apply()
    }
}
