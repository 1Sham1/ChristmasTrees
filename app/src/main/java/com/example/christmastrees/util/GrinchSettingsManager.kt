package com.example.christmastrees.util

import android.content.Context
import android.content.Context.MODE_PRIVATE

object GrinchSettingsManager {

    private const val KEY_ENABLED = "grinch_enabled"
    private const val KEY_FREQUENCY = "grinch_frequency"

    const val FREQUENCY_OFF = 0
    const val FREQUENCY_LOW = 1
    const val FREQUENCY_MEDIUM = 2
    const val FREQUENCY_HIGH = 3

    fun init(context: Context, profileName: String) {
        val prefs = context.getSharedPreferences("grinch_settings_$profileName", MODE_PRIVATE)
        if (!prefs.contains(KEY_ENABLED)) {
            prefs.edit().putBoolean(KEY_ENABLED, true).apply()
        }
        if (!prefs.contains(KEY_FREQUENCY)) {
            prefs.edit().putInt(KEY_FREQUENCY, FREQUENCY_MEDIUM).apply()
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
}
