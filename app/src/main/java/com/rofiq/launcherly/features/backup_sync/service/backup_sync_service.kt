package com.rofiq.launcherly.features.backup_sync.service

import android.content.Context
import android.os.Environment
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.rofiq.launcherly.core.shared_prefs_helper.SharedPrefsHelper
import com.rofiq.launcherly.features.app_management.service.AppPreferencesService
import com.rofiq.launcherly.features.auth.service.AuthGateway
import com.rofiq.launcherly.features.background_settings.service.BackgroundSettingsService
import com.rofiq.launcherly.features.backup_sync.model.LauncherBackupSnapshot
import com.rofiq.launcherly.features.clock_settings.service.ClockSettingsService
import com.rofiq.launcherly.features.favorite_apps.service.FavoriteAppsService
import com.rofiq.launcherly.features.home_layout.service.HomeWidgetSettingsService
import com.rofiq.launcherly.features.home_layout.model.sanitized
import com.rofiq.launcherly.features.parental_controls.service.ParentalControlsService
import com.rofiq.launcherly.features.tv_channels.service.TvChannelsService
import com.rofiq.launcherly.features.weather.model.sanitized
import com.rofiq.launcherly.features.weather.service.WeatherService
import java.io.File
import java.text.DateFormat
import java.util.Date

private val backupGson: Gson = GsonBuilder().setPrettyPrinting().create()

fun serializeBackupSnapshot(snapshot: LauncherBackupSnapshot): String =
    backupGson.toJson(snapshot)

fun deserializeBackupSnapshot(json: String): Result<LauncherBackupSnapshot> {
    if (json.isBlank()) {
        return Result.failure(IllegalArgumentException("Backup JSON is empty"))
    }
    return runCatching {
        val parsed = backupGson.fromJson(json, LauncherBackupSnapshot::class.java)
            ?: throw IllegalArgumentException("Invalid backup payload")
        require(parsed.version >= 1) { "Unsupported backup version ${parsed.version}" }
        parsed.copy(
            widgetSettings = parsed.widgetSettings.sanitized(),
            weatherSettings = parsed.weatherSettings.sanitized()
        )
    }
}

/**
 * Exports and restores Launcherly preferences, favorite apps, custom ordering, hidden apps,
 * Kids Mode allow-list, weather, ambience, and Home Channel settings to both app storage
 * (`Documents/launcherly-backup.json`) and a profile-keyed snapshot in [SharedPrefsHelper].
 */
class BackupSyncService(
    private val context: Context,
    private val sharedPrefs: SharedPrefsHelper,
    private val authGateway: AuthGateway,
    private val homeWidgetSettingsService: HomeWidgetSettingsService,
    private val clockSettingsService: ClockSettingsService,
    private val favoriteAppsService: FavoriteAppsService,
    private val appPreferencesService: AppPreferencesService,
    private val parentalControlsService: ParentalControlsService,
    private val weatherService: WeatherService,
    private val backgroundSettingsService: BackgroundSettingsService,
    private val tvChannelsService: TvChannelsService,
) {

    fun backupFile(): File {
        val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: context.filesDir
        if (!dir.exists()) dir.mkdirs()
        return File(dir, BACKUP_FILE_NAME)
    }

    fun currentAccountLabel(): String {
        val user = authGateway.currentUser()
        return user?.email ?: user?.displayName ?: "Local Profile"
    }

    private fun profileBackupKey(): String {
        val uid = authGateway.currentUser()?.uid?.takeIf { it.isNotBlank() }
        return if (uid != null) "profile_backup_$uid" else "profile_backup_local"
    }

    fun createSnapshot(): LauncherBackupSnapshot {
        return LauncherBackupSnapshot(
            version = 1,
            exportedAtMillis = System.currentTimeMillis(),
            accountId = authGateway.currentUser()?.uid,
            widgetSettings = homeWidgetSettingsService.settings.value,
            clockSettings = clockSettingsService.settings.value,
            favoriteApps = favoriteAppsService.getFavoriteApps(),
            customAppOrder = appPreferencesService.getCustomOrder(),
            hiddenPackages = appPreferencesService.getHiddenPackages().sorted(),
            kidsAllowedPackages = parentalControlsService.loadState().kidsAllowedPackages.sorted(),
            weatherSettings = weatherService.loadSettings(),
            ambienceSettings = backgroundSettingsService.getAmbienceSettings(),
            tvChannelsSettings = tvChannelsService.loadSettings()
        )
    }

    fun exportBackup(): Result<LauncherBackupSnapshot> {
        return runCatching {
            val snapshot = createSnapshot()
            val json = serializeBackupSnapshot(snapshot)
            sharedPrefs.saveString(profileBackupKey(), json)
            backupFile().writeText(json, Charsets.UTF_8)
            snapshot
        }
    }

    fun readLatestBackup(): LauncherBackupSnapshot? {
        val prefsJson = sharedPrefs.getString(profileBackupKey(), "")
        if (prefsJson.isNotBlank()) {
            deserializeBackupSnapshot(prefsJson).getOrNull()?.let { return it }
        }
        val file = backupFile()
        if (file.exists()) {
            val fileJson = runCatching { file.readText(Charsets.UTF_8) }.getOrNull().orEmpty()
            return deserializeBackupSnapshot(fileJson).getOrNull()
        }
        return null
    }

    fun formatSnapshotSummary(snapshot: LauncherBackupSnapshot): String {
        val dateText = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
            .format(Date(snapshot.exportedAtMillis))
        return "Saved $dateText · ${snapshot.favoriteApps.size} favorites · ${snapshot.widgetSettings.launcherTheme.label}"
    }

    fun restoreBackup(): Result<LauncherBackupSnapshot> {
        val snapshot = readLatestBackup()
            ?: return Result.failure(IllegalStateException("No backup found to restore"))

        return runCatching {
            homeWidgetSettingsService.saveAll(snapshot.widgetSettings)
            clockSettingsService.saveAll(snapshot.clockSettings)
            favoriteAppsService.setFavoriteApps(snapshot.favoriteApps)
            appPreferencesService.saveCustomOrder(snapshot.customAppOrder)
            appPreferencesService.setHiddenPackages(snapshot.hiddenPackages.toSet())
            parentalControlsService.setKidsAllowedPackages(snapshot.kidsAllowedPackages.toSet())
            weatherService.saveSettings(snapshot.weatherSettings)
            backgroundSettingsService.saveAmbienceSettings(snapshot.ambienceSettings)
            tvChannelsService.saveSettings(snapshot.tvChannelsSettings)
            snapshot
        }
    }

    companion object {
        private const val BACKUP_FILE_NAME = "launcherly-backup.json"
    }
}
