package com.rofiq.launcherly

import com.rofiq.launcherly.features.background_settings.model.AmbienceSettings
import com.rofiq.launcherly.features.background_settings.model.NightDimmingMode
import com.rofiq.launcherly.features.background_settings.model.WallpaperRotationInterval
import com.rofiq.launcherly.features.backup_sync.model.LauncherBackupSnapshot
import com.rofiq.launcherly.features.backup_sync.service.deserializeBackupSnapshot
import com.rofiq.launcherly.features.backup_sync.service.serializeBackupSnapshot
import com.rofiq.launcherly.features.clock_settings.model.ClockSettings
import com.rofiq.launcherly.features.clock_settings.model.ClockStyle
import com.rofiq.launcherly.features.clock_settings.model.DateStyle
import com.rofiq.launcherly.features.favorite_apps.model.FavoriteAppModel
import com.rofiq.launcherly.features.home_layout.model.CombinedHeroStyle
import com.rofiq.launcherly.features.home_layout.model.HomeWidgetSettings
import com.rofiq.launcherly.features.home_layout.model.LauncherThemeStyle
import com.rofiq.launcherly.features.weather.model.WeatherSettings
import com.rofiq.launcherly.features.weather.model.WeatherWidgetPosition
import com.rofiq.launcherly.features.weather.model.WeatherWidgetStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupSyncServiceTest {

    @Test
    fun `serialize and deserialize backup snapshot round-trips cleanly`() {
        val original = LauncherBackupSnapshot(
            version = 1,
            exportedAtMillis = 123456789L,
            accountId = "user-42",
            widgetSettings = HomeWidgetSettings(
                launcherTheme = LauncherThemeStyle.TIZEN_OS,
                combinedHeroStyle = CombinedHeroStyle.FORECAST_PANORAMA
            ),
            clockSettings = ClockSettings(ClockStyle.TWENTY_FOUR_HOUR, DateStyle.NUMERIC, false),
            favoriteApps = listOf(FavoriteAppModel("Netflix", "com.netflix.ninja")),
            customAppOrder = listOf("com.netflix.ninja", "com.google.android.youtube.tv"),
            hiddenPackages = listOf("com.bloatware"),
            kidsAllowedPackages = listOf("com.google.android.youtube.tv"),
            weatherSettings = WeatherSettings(
                enabled = true,
                cityName = "Tokyo",
                latitude = 35.6762,
                longitude = 139.6503,
                useFahrenheit = false,
                widgetStyle = WeatherWidgetStyle.HOURLY_FORECAST,
                widgetPosition = WeatherWidgetPosition.BOTTOM_RIGHT
            ),
            ambienceSettings = AmbienceSettings(WallpaperRotationInterval.EVERY_30_MIN, NightDimmingMode.AUTO)
        )

        val json = serializeBackupSnapshot(original)
        val restored = deserializeBackupSnapshot(json)
        assertTrue(restored.isSuccess)
        assertEquals(original, restored.getOrThrow())
    }

    @Test
    fun `deserializeBackupSnapshot fills safe defaults for legacy weatherSettings without style or position`() {
        val legacyJson = """
            {
              "version": 1,
              "exportedAtMillis": 123456789,
              "widgetSettings": {"launcherTheme": "GLASSMORPHISM"},
              "clockSettings": {"clockStyle": "TWELVE_HOUR", "dateStyle": "FULL", "hideDateTime": false},
              "favoriteApps": [],
              "customAppOrder": [],
              "hiddenPackages": [],
              "kidsAllowedPackages": [],
              "weatherSettings": {"enabled": true, "cityName": "Tokyo", "latitude": 35.6762, "longitude": 139.6503, "useFahrenheit": false},
              "ambienceSettings": {"wallpaperInterval": "MANUAL", "nightDimmingMode": "OFF"},
              "tvChannelsSettings": {"showChannelsOnHome": true, "disabledChannelIds": []}
            }
        """.trimIndent()

        val restored = deserializeBackupSnapshot(legacyJson)
        assertTrue(restored.isSuccess)
        val snapshot = restored.getOrThrow()
        assertEquals(CombinedHeroStyle.SEPARATE, snapshot.widgetSettings.combinedHeroStyle)
        val weather = snapshot.weatherSettings
        assertEquals(WeatherWidgetStyle.COMPACT_PILL, weather.widgetStyle)
        assertEquals(WeatherWidgetPosition.WITH_CLOCK, weather.widgetPosition)
    }

    @Test
    fun `deserializeBackupSnapshot rejects blank or malformed payloads`() {
        assertTrue(deserializeBackupSnapshot("").isFailure)
        assertTrue(deserializeBackupSnapshot("{not valid").isFailure)
    }
}
