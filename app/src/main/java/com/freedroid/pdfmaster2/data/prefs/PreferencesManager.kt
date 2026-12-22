package com.freedroid.pdfmaster2.data.prefs

import android.content.Context
import android.content.SharedPreferences
import com.freedroid.pdfmaster2.data.model.LaserColor
import com.freedroid.pdfmaster2.data.model.ReaderMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class PageTransition(val key: String, val label: String) {
    NONE("none", "Instant"),
    SUBTLE_FADE("fade", "Subtle Fade");

    companion object {
        fun fromKey(key: String?): PageTransition =
            entries.firstOrNull { it.key == key } ?: NONE
    }
}

enum class AutoAdvanceInterval(val key: String, val label: String, val seconds: Long) {
    OFF("off", "Off", 0L),
    SEC_5("5s", "5 Seconds", 5L),
    SEC_10("10s", "10 Seconds", 10L),
    SEC_15("15s", "15 Seconds", 15L),
    SEC_30("30s", "30 Seconds", 30L),
    SEC_60("60s", "1 Minute", 60L);

    companion object {
        fun fromKey(key: String?): AutoAdvanceInterval =
            entries.firstOrNull { it.key == key } ?: OFF
    }
}

data class AppPreferences(
    val keepScreenAwake: Boolean = true,
    val volumeNavigation: Boolean = true,
    val autoHideControls: Boolean = true,
    val autoHideTimeoutSec: Int = 3,
    val pageTransition: PageTransition = PageTransition.NONE,
    val showPresenterTimer: Boolean = true,
    val laserColor: LaserColor = LaserColor.EMERALD,
    val invertColors: Boolean = false,
    val autoAdvanceInterval: AutoAdvanceInterval = AutoAdvanceInterval.OFF,
    val defaultReaderMode: ReaderMode = ReaderMode.CONTINUOUS_VERTICAL
)

class PreferencesManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("pdfmaster2_prefs", Context.MODE_PRIVATE)

    private val _preferences = MutableStateFlow(loadPreferences())
    val preferences: StateFlow<AppPreferences> = _preferences.asStateFlow()

    private fun loadPreferences(): AppPreferences {
        return AppPreferences(
            keepScreenAwake = prefs.getBoolean(KEY_KEEP_SCREEN_AWAKE, true),
            volumeNavigation = prefs.getBoolean(KEY_VOLUME_NAV, true),
            autoHideControls = prefs.getBoolean(KEY_AUTO_HIDE_CONTROLS, true),
            autoHideTimeoutSec = prefs.getInt(KEY_AUTO_HIDE_SEC, 3),
            pageTransition = PageTransition.fromKey(prefs.getString(KEY_PAGE_TRANSITION, PageTransition.NONE.key)),
            showPresenterTimer = prefs.getBoolean(KEY_SHOW_TIMER, true),
            laserColor = LaserColor.entries.firstOrNull { it.name == prefs.getString(KEY_LASER_COLOR, LaserColor.EMERALD.name) } ?: LaserColor.EMERALD,
            invertColors = prefs.getBoolean(KEY_INVERT_COLORS, false),
            autoAdvanceInterval = AutoAdvanceInterval.fromKey(prefs.getString(KEY_AUTO_ADVANCE, AutoAdvanceInterval.OFF.key)),
            defaultReaderMode = if (prefs.getString(KEY_READER_MODE, "CONTINUOUS") == "SINGLE") ReaderMode.SINGLE_PAGE else ReaderMode.CONTINUOUS_VERTICAL
        )
    }

    fun setKeepScreenAwake(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_KEEP_SCREEN_AWAKE, enabled).apply()
        _preferences.value = _preferences.value.copy(keepScreenAwake = enabled)
    }

    fun setVolumeNavigation(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_VOLUME_NAV, enabled).apply()
        _preferences.value = _preferences.value.copy(volumeNavigation = enabled)
    }

    fun setAutoHideControls(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_HIDE_CONTROLS, enabled).apply()
        _preferences.value = _preferences.value.copy(autoHideControls = enabled)
    }

    fun setPageTransition(transition: PageTransition) {
        prefs.edit().putString(KEY_PAGE_TRANSITION, transition.key).apply()
        _preferences.value = _preferences.value.copy(pageTransition = transition)
    }

    fun setLaserColor(color: LaserColor) {
        prefs.edit().putString(KEY_LASER_COLOR, color.name).apply()
        _preferences.value = _preferences.value.copy(laserColor = color)
    }

    fun setInvertColors(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_INVERT_COLORS, enabled).apply()
        _preferences.value = _preferences.value.copy(invertColors = enabled)
    }

    fun setAutoAdvanceInterval(interval: AutoAdvanceInterval) {
        prefs.edit().putString(KEY_AUTO_ADVANCE, interval.key).apply()
        _preferences.value = _preferences.value.copy(autoAdvanceInterval = interval)
    }

    fun setDefaultReaderMode(mode: ReaderMode) {
        prefs.edit().putString(KEY_READER_MODE, if (mode == ReaderMode.SINGLE_PAGE) "SINGLE" else "CONTINUOUS").apply()
        _preferences.value = _preferences.value.copy(defaultReaderMode = mode)
    }

    companion object {
        private const val KEY_KEEP_SCREEN_AWAKE = "keep_screen_awake"
        private const val KEY_VOLUME_NAV = "volume_nav"
        private const val KEY_AUTO_HIDE_CONTROLS = "auto_hide_controls"
        private const val KEY_AUTO_HIDE_SEC = "auto_hide_sec"
        private const val KEY_PAGE_TRANSITION = "page_transition"
        private const val KEY_SHOW_TIMER = "show_presenter_timer"
        private const val KEY_LASER_COLOR = "laser_color"
        private const val KEY_INVERT_COLORS = "invert_colors"
        private const val KEY_AUTO_ADVANCE = "auto_advance"
        private const val KEY_READER_MODE = "default_reader_mode"
    }
}
