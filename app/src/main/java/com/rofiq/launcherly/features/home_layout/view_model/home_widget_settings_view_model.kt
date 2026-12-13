package com.rofiq.launcherly.features.home_layout.view_model

import androidx.lifecycle.ViewModel
import com.rofiq.launcherly.features.home_layout.model.HomeWidgetSettings
import com.rofiq.launcherly.features.home_layout.model.LauncherThemeStyle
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
        val current = settings.value
        val nextTheme = current.launcherTheme.next()
        service.setLauncherTheme(nextTheme)
        when (nextTheme) {
            LauncherThemeStyle.TIZEN_OS -> service.setMenuRowStyle(MenuRowStyle.TIZEN_SQUIRCLE)
            LauncherThemeStyle.FIRE_TV -> service.setMenuRowStyle(MenuRowStyle.FIRE_TV_BANNER)
            LauncherThemeStyle.GLASSMORPHISM -> {
                if (current.menuRowStyle == MenuRowStyle.TIZEN_SQUIRCLE ||
                    current.menuRowStyle == MenuRowStyle.FIRE_TV_BANNER
                ) {
                    service.setMenuRowStyle(MenuRowStyle.GLASS_RECT)
                }
            }
        }
    }

    fun cycleClockWidgetStyle() {
        service.setClockWidgetStyle(settings.value.clockWidgetStyle.next())
    }

    fun cycleDateWidgetStyle() {
        service.setDateWidgetStyle(settings.value.dateWidgetStyle.next())
    }

    fun cycleClockPosition() {
        service.setClockPosition(settings.value.clockPosition.next())
    }

    fun cycleMenuRowStyle() {
        service.setMenuRowStyle(settings.value.menuRowStyle.next())
    }

    fun cycleMenuRowPosition() {
        service.setMenuRowPosition(settings.value.menuRowPosition.next())
    }

    fun resetDefaults() {
        service.resetDefaults()
    }
}
