package com.rofiq.launcherly.features.home_layout.service

import com.rofiq.launcherly.core.shared_prefs_helper.SharedPrefsHelper
import com.rofiq.launcherly.features.home_layout.model.ClockWidgetPosition
import com.rofiq.launcherly.features.home_layout.model.ClockWidgetStyle
import com.rofiq.launcherly.features.home_layout.model.CombinedHeroStyle
import com.rofiq.launcherly.features.home_layout.model.DateWidgetStyle
import com.rofiq.launcherly.features.home_layout.model.HomeWidgetSettings
import com.rofiq.launcherly.features.home_layout.model.LauncherThemeStyle
import com.rofiq.launcherly.features.home_layout.model.MenuRowPosition
import com.rofiq.launcherly.features.home_layout.model.MenuRowStyle
import com.rofiq.launcherly.features.home_layout.model.sanitized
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

    fun setCombinedHeroStyle(style: CombinedHeroStyle) {
        sharedPrefs.saveString(KEY_COMBINED_HERO_STYLE, style.name)
        _settings.value = _settings.value.copy(combinedHeroStyle = style)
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
        val safe = settings.sanitized()
        sharedPrefs.saveString(KEY_LAUNCHER_THEME, safe.launcherTheme.name)
        sharedPrefs.saveString(KEY_COMBINED_HERO_STYLE, safe.combinedHeroStyle.name)
        sharedPrefs.saveString(KEY_CLOCK_WIDGET_STYLE, safe.clockWidgetStyle.name)
        sharedPrefs.saveString(KEY_DATE_WIDGET_STYLE, safe.dateWidgetStyle.name)
        sharedPrefs.saveString(KEY_CLOCK_WIDGET_POSITION, safe.clockPosition.name)
        sharedPrefs.saveString(KEY_MENU_ROW_STYLE, safe.menuRowStyle.name)
        sharedPrefs.saveString(KEY_MENU_ROW_POSITION, safe.menuRowPosition.name)
        _settings.value = safe
    }

    fun reloadFromPrefs() {
        _settings.value = loadFromPrefs()
    }

    private fun loadFromPrefs(): HomeWidgetSettings {
        val defaults = HomeWidgetSettings()
        return HomeWidgetSettings(
            launcherTheme = readEnum(KEY_LAUNCHER_THEME, defaults.launcherTheme),
            combinedHeroStyle = readEnum(KEY_COMBINED_HERO_STYLE, defaults.combinedHeroStyle),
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
        const val KEY_COMBINED_HERO_STYLE = "widget_combined_hero_style"
        const val KEY_CLOCK_WIDGET_STYLE = "widget_clock_style"
        const val KEY_DATE_WIDGET_STYLE = "widget_date_style"
        const val KEY_CLOCK_WIDGET_POSITION = "widget_clock_position"
        const val KEY_MENU_ROW_STYLE = "widget_menu_row_style"
        const val KEY_MENU_ROW_POSITION = "widget_menu_row_position"
    }
}
