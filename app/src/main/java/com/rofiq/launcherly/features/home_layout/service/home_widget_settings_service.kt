package com.rofiq.launcherly.features.home_layout.service

import com.rofiq.launcherly.core.shared_prefs_helper.SharedPrefsHelper
import com.rofiq.launcherly.features.home_layout.model.ClockWidgetPosition
import com.rofiq.launcherly.features.home_layout.model.ClockWidgetStyle
import com.rofiq.launcherly.features.home_layout.model.DateWidgetStyle
import com.rofiq.launcherly.features.home_layout.model.HomeWidgetSettings
import com.rofiq.launcherly.features.home_layout.model.LauncherThemeStyle
import com.rofiq.launcherly.features.home_layout.model.MenuRowPosition
import com.rofiq.launcherly.features.home_layout.model.MenuRowStyle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class HomeWidgetSettingsService(private val sharedPrefs: SharedPrefsHelper) {

    private val _settings = MutableStateFlow(loadFromPrefs())
    val settings: StateFlow<HomeWidgetSettings> = _settings.asStateFlow()

    fun setLauncherTheme(theme: LauncherThemeStyle) {
        sharedPrefs.saveString(KEY_LAUNCHER_THEME, theme.name)
        _settings.value = _settings.value.copy(launcherTheme = theme)
    }

    fun setClockWidgetStyle(style: ClockWidgetStyle) {
        sharedPrefs.saveString(KEY_CLOCK_WIDGET_STYLE, style.name)
        _settings.value = _settings.value.copy(clockWidgetStyle = style)
    }

    fun setDateWidgetStyle(style: DateWidgetStyle) {
        sharedPrefs.saveString(KEY_DATE_WIDGET_STYLE, style.name)
        _settings.value = _settings.value.copy(dateWidgetStyle = style)
    }

    fun setClockPosition(position: ClockWidgetPosition) {
        sharedPrefs.saveString(KEY_CLOCK_WIDGET_POSITION, position.name)
        _settings.value = _settings.value.copy(clockPosition = position)
    }

    fun setMenuRowStyle(style: MenuRowStyle) {
        sharedPrefs.saveString(KEY_MENU_ROW_STYLE, style.name)
        _settings.value = _settings.value.copy(menuRowStyle = style)
    }

    fun setMenuRowPosition(position: MenuRowPosition) {
        sharedPrefs.saveString(KEY_MENU_ROW_POSITION, position.name)
        _settings.value = _settings.value.copy(menuRowPosition = position)
    }

    fun resetDefaults() {
        val defaults = HomeWidgetSettings()
        saveAll(defaults)
    }

    fun saveAll(settings: HomeWidgetSettings) {
        sharedPrefs.saveString(KEY_LAUNCHER_THEME, settings.launcherTheme.name)
        sharedPrefs.saveString(KEY_CLOCK_WIDGET_STYLE, settings.clockWidgetStyle.name)
        sharedPrefs.saveString(KEY_DATE_WIDGET_STYLE, settings.dateWidgetStyle.name)
        sharedPrefs.saveString(KEY_CLOCK_WIDGET_POSITION, settings.clockPosition.name)
        sharedPrefs.saveString(KEY_MENU_ROW_STYLE, settings.menuRowStyle.name)
        sharedPrefs.saveString(KEY_MENU_ROW_POSITION, settings.menuRowPosition.name)
        _settings.value = settings
    }

    fun reloadFromPrefs() {
        _settings.value = loadFromPrefs()
    }

    private fun loadFromPrefs(): HomeWidgetSettings {
        val defaults = HomeWidgetSettings()
        return HomeWidgetSettings(
            launcherTheme = readEnum(KEY_LAUNCHER_THEME, defaults.launcherTheme),
            clockWidgetStyle = readEnum(KEY_CLOCK_WIDGET_STYLE, defaults.clockWidgetStyle),
            dateWidgetStyle = readEnum(KEY_DATE_WIDGET_STYLE, defaults.dateWidgetStyle),
            clockPosition = readEnum(KEY_CLOCK_WIDGET_POSITION, defaults.clockPosition),
            menuRowStyle = readEnum(KEY_MENU_ROW_STYLE, defaults.menuRowStyle),
            menuRowPosition = readEnum(KEY_MENU_ROW_POSITION, defaults.menuRowPosition)
        )
    }

    private inline fun <reified T : Enum<T>> readEnum(key: String, default: T): T {
        val saved = sharedPrefs.getString(key, default.name)
        return runCatching { enumValueOf<T>(saved) }.getOrDefault(default)
    }

    private companion object {
        const val KEY_LAUNCHER_THEME = "widget_launcher_theme"
        const val KEY_CLOCK_WIDGET_STYLE = "widget_clock_style"
        const val KEY_DATE_WIDGET_STYLE = "widget_date_style"
        const val KEY_CLOCK_WIDGET_POSITION = "widget_clock_position"
        const val KEY_MENU_ROW_STYLE = "widget_menu_row_style"
        const val KEY_MENU_ROW_POSITION = "widget_menu_row_position"
    }
}
