package com.rofiq.launcherly.features.backup_sync.model

import androidx.compose.runtime.Immutable
import com.rofiq.launcherly.features.background_settings.model.AmbienceSettings
import com.rofiq.launcherly.features.clock_settings.model.ClockSettings
import com.rofiq.launcherly.features.clock_settings.model.ClockStyle
import com.rofiq.launcherly.features.clock_settings.model.DateStyle
import com.rofiq.launcherly.features.favorite_apps.model.FavoriteAppModel
import com.rofiq.launcherly.features.home_layout.model.HomeWidgetSettings
import com.rofiq.launcherly.features.tv_channels.model.TvChannelsSettings
import com.rofiq.launcherly.features.weather.model.WeatherSettings

@Immutable
data class LauncherBackupSnapshot(
    val version: Int = 1,
    val exportedAtMillis: Long = System.currentTimeMillis(),
    val accountId: String? = null,
    val widgetSettings: HomeWidgetSettings = HomeWidgetSettings(),
    val clockSettings: ClockSettings = ClockSettings(ClockStyle.TWELVE_HOUR, DateStyle.FULL, false),
    val favoriteApps: List<FavoriteAppModel> = emptyList(),
    val customAppOrder: List<String> = emptyList(),
    val hiddenPackages: List<String> = emptyList(),
    val kidsAllowedPackages: List<String> = emptyList(),
    val weatherSettings: WeatherSettings = WeatherSettings(),
    val ambienceSettings: AmbienceSettings = AmbienceSettings(),
    val tvChannelsSettings: TvChannelsSettings = TvChannelsSettings(),
)

@Immutable
data class BackupUiState(
    val accountLabel: String = "Local Profile",
    val hasBackup: Boolean = false,
    val lastBackupSummary: String? = null,
    val statusMessage: String? = null,
    val backupFilePath: String = "",
)
