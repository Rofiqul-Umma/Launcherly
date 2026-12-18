package com.rofiq.launcherly.features.home_layout.view_model

import androidx.lifecycle.ViewModel
import com.rofiq.launcherly.features.home_layout.model.ClockWidgetPosition
import com.rofiq.launcherly.features.home_layout.model.ClockWidgetStyle
import com.rofiq.launcherly.features.home_layout.model.HomeWidgetSettings
import com.rofiq.launcherly.features.home_layout.model.LauncherThemeStyle
import com.rofiq.launcherly.features.home_layout.model.MenuRowPosition
import com.rofiq.launcherly.features.home_layout.model.MenuRowStyle
import com.rofiq.launcherly.features.home_layout.service.HomeWidgetSettingsService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class HomeWidgetSettingsViewModel @Inject constructor(
    private val service: HomeWidgetSettingsService
) : ViewModel() {

    val settings: StateFlow<HomeWidgetSettings> = service.settings

    fun cycleLauncherTheme() {
        applyLauncherTheme(settings.value.launcherTheme.next())
    }

    fun previousLauncherTheme() {
        applyLauncherTheme(settings.value.launcherTheme.prev())
    }

    private fun applyLauncherTheme(nextTheme: LauncherThemeStyle) {
        val current = settings.value
        service.setLauncherTheme(nextTheme)
        when (nextTheme) {
            LauncherThemeStyle.TIZEN_OS -> {
                service.setMenuRowStyle(MenuRowStyle.TIZEN_SQUIRCLE)
                if (current.clockWidgetStyle == ClockWidgetStyle.ZEN_SERENE) {
                    service.setClockWidgetStyle(ClockWidgetStyle.MINIMAL)
                }
            }
            LauncherThemeStyle.FIRE_TV -> {
                service.setMenuRowStyle(MenuRowStyle.FIRE_TV_BANNER)
                if (current.clockWidgetStyle == ClockWidgetStyle.ZEN_SERENE) {
                    service.setClockWidgetStyle(ClockWidgetStyle.MINIMAL)
                }
            }
            LauncherThemeStyle.GLASSMORPHISM -> {
                if (current.menuRowStyle == MenuRowStyle.TIZEN_SQUIRCLE ||
                    current.menuRowStyle == MenuRowStyle.FIRE_TV_BANNER ||
                    current.menuRowStyle == MenuRowStyle.ZEN_STONE
                ) {
                    service.setMenuRowStyle(MenuRowStyle.GLASS_RECT)
                }
                if (current.clockWidgetStyle == ClockWidgetStyle.ZEN_SERENE) {
                    service.setClockWidgetStyle(ClockWidgetStyle.MINIMAL)
                }
            }
            LauncherThemeStyle.ZEN_MODE -> {
                service.setMenuRowStyle(MenuRowStyle.ZEN_STONE)
                service.setClockWidgetStyle(ClockWidgetStyle.ZEN_SERENE)
                service.setClockPosition(ClockWidgetPosition.TOP_LEFT)
                service.setMenuRowPosition(MenuRowPosition.BOTTOM_CENTER)
            }
        }
    }

    fun cycleCombinedHeroStyle() {
        service.setCombinedHeroStyle(settings.value.combinedHeroStyle.next())
    }

    fun previousCombinedHeroStyle() {
        service.setCombinedHeroStyle(settings.value.combinedHeroStyle.prev())
    }

    fun cycleClockWidgetStyle() {
        service.setClockWidgetStyle(settings.value.clockWidgetStyle.next())
    }

    fun previousClockWidgetStyle() {
        service.setClockWidgetStyle(settings.value.clockWidgetStyle.prev())
    }

    fun cycleDateWidgetStyle() {
        service.setDateWidgetStyle(settings.value.dateWidgetStyle.next())
    }

    fun previousDateWidgetStyle() {
        service.setDateWidgetStyle(settings.value.dateWidgetStyle.prev())
    }

    fun cycleClockPosition() {
        service.setClockPosition(settings.value.clockPosition.next())
    }

    fun previousClockPosition() {
        service.setClockPosition(settings.value.clockPosition.prev())
    }

    fun cycleMenuRowStyle() {
        service.setMenuRowStyle(settings.value.menuRowStyle.next())
    }

    fun previousMenuRowStyle() {
        service.setMenuRowStyle(settings.value.menuRowStyle.prev())
    }

    fun cycleMenuRowPosition() {
        service.setMenuRowPosition(settings.value.menuRowPosition.next())
    }

    fun previousMenuRowPosition() {
        service.setMenuRowPosition(settings.value.menuRowPosition.prev())
    }

    fun resetDefaults() {
        service.resetDefaults()
    }

    fun reloadFromPrefs() {
        service.reloadFromPrefs()
    }
}
