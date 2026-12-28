package com.hiddeck.app.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class AppSettings(
    val touchpadSensitivity: Float = 1.4f,
    val scrollSpeed: Float = 1.2f,
    val airMouseSensitivity: Float = 1.4f,
    val sPenDrawMode: Boolean = true,
    val naturalScroll: Boolean = false,
    val hapticFeedback: Boolean = true,
    val keepScreenOn: Boolean = true,
    val autoReconnect: Boolean = true
)

class SettingsRepository(context: Context) {
    private val prefs = context.getSharedPreferences("hiddeck_settings", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(
        AppSettings(
            touchpadSensitivity = prefs.getFloat("sensitivity", 1.4f),
            scrollSpeed = prefs.getFloat("scroll_speed", 1.2f),
            airMouseSensitivity = prefs.getFloat("air_mouse_sensitivity", 1.4f),
            sPenDrawMode = prefs.getBoolean("spen_draw_mode", true),
            naturalScroll = prefs.getBoolean("natural_scroll", false),
            hapticFeedback = prefs.getBoolean("haptic", true),
            keepScreenOn = prefs.getBoolean("keep_screen_on", true),
            autoReconnect = prefs.getBoolean("auto_reconnect", true)
        )
    )
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    fun update(transform: (AppSettings) -> AppSettings) {
        _settings.update { current ->
            val next = transform(current)
            prefs.edit()
                .putFloat("sensitivity", next.touchpadSensitivity)
                .putFloat("scroll_speed", next.scrollSpeed)
                .putFloat("air_mouse_sensitivity", next.airMouseSensitivity)
                .putBoolean("spen_draw_mode", next.sPenDrawMode)
                .putBoolean("natural_scroll", next.naturalScroll)
                .putBoolean("haptic", next.hapticFeedback)
                .putBoolean("keep_screen_on", next.keepScreenOn)
                .putBoolean("auto_reconnect", next.autoReconnect)
                .apply()
            next
        }
    }
}
