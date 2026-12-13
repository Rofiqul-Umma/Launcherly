package com.rofiq.launcherly.features.tv_channels.service

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.database.Cursor
import android.net.Uri
import android.util.Log
import androidx.core.content.ContextCompat
import com.rofiq.launcherly.core.shared_prefs_helper.SharedPrefsHelper
import com.rofiq.launcherly.features.tv_channels.model.TvChannelProgram
import com.rofiq.launcherly.features.tv_channels.model.TvChannelRow
import com.rofiq.launcherly.features.tv_channels.model.TvChannelsSettings
import com.rofiq.launcherly.features.tv_channels.model.posterAspectRatioFromCode

/**
 * Queries Android TV's `TvProvider` for published preview channels and Watch Next programs,
 * persists channel visibility settings, and launches program intents.
 */
class TvChannelsService(
    private val context: Context,
    private val sharedPrefs: SharedPrefsHelper,
) {
    fun hasTvListingsPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            PERMISSION_READ_TV_LISTINGS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun loadSettings(): TvChannelsSettings {
        val showOnHome = sharedPrefs.getBoolean(KEY_SHOW_ON_HOME, true)
        val rawHidden = sharedPrefs.getString(KEY_HIDDEN_CHANNEL_KEYS, "")
        val hiddenKeys = rawHidden
            .lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toSet()
        return TvChannelsSettings(
            showChannelsOnHome = showOnHome,
            hiddenChannelKeys = hiddenKeys
        )
    }

    fun saveSettings(settings: TvChannelsSettings) {
        sharedPrefs.saveBoolean(KEY_SHOW_ON_HOME, settings.showChannelsOnHome)
        sharedPrefs.saveString(
            KEY_HIDDEN_CHANNEL_KEYS,
            settings.hiddenChannelKeys.sorted().joinToString("\n")
        )
    }

    fun fetchChannels(): List<TvChannelRow> {
        if (!hasTvListingsPermission()) return emptyList()

        val channels = mutableListOf<TvChannelRow>()
        val watchNextPrograms = queryWatchNextPrograms()
        if (watchNextPrograms.isNotEmpty()) {
            channels.add(
                TvChannelRow(
                    id = -1L,
                    packageName = "android.media.tv",
                    appName = "Continue Watching",
                    displayName = "Watch Next",
                    isWatchNext = true,
                    programs = watchNextPrograms
                )
            )
        }

        val previewChannels = queryPreviewChannels()
        for (channel in previewChannels) {
            val programs = queryChannelPrograms(channel.id, channel.packageName)
            if (programs.isNotEmpty()) {
                channels.add(channel.copy(programs = programs))
            }
        }
        return channels
    }

    fun launchProgram(program: TvChannelProgram): Boolean {
        val rawIntentUri = program.intentUri?.takeIf { it.isNotBlank() }
        if (rawIntentUri != null) {
            val launched = runCatching {
                val intent = Intent.parseUri(rawIntentUri, Intent.URI_INTENT_SCHEME).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
                true
            }.onFailure { error ->
                Log.w(TAG, "Failed to launch program intentUri for ${program.packageName}", error)
            }.getOrDefault(false)
            if (launched) return true
        }

        return runCatching {
            val pm = context.packageManager
            val fallbackIntent = pm.getLeanbackLaunchIntentForPackage(program.packageName)
                ?: pm.getLaunchIntentForPackage(program.packageName)
            if (fallbackIntent != null) {
                fallbackIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(fallbackIntent)
                true
            } else {
                false
            }
        }.onFailure { error ->
            Log.w(TAG, "Failed to launch fallback app ${program.packageName}", error)
        }.getOrDefault(false)
    }

    private fun queryPreviewChannels(): List<TvChannelRow> {
        val results = mutableListOf<TvChannelRow>()
        runCatching {
            context.contentResolver.query(
                CHANNELS_URI,
                CHANNEL_PROJECTION,
                "type = ?",
                arrayOf("TYPE_PREVIEW"),
                "_id ASC"
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndex("_id")
                val pkgIdx = cursor.getColumnIndex("package_name")
                val nameIdx = cursor.getColumnIndex("display_name")
                if (idIdx < 0 || pkgIdx < 0 || nameIdx < 0) return@use

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idIdx)
                    val pkg = cursor.getString(pkgIdx)?.trim().orEmpty()
                    if (pkg.isEmpty()) continue
                    val appName = resolveAppLabel(pkg)
                    val displayName = cursor.getString(nameIdx)?.trim()
                        ?.takeIf { it.isNotEmpty() } ?: appName

                    results.add(
                        TvChannelRow(
                            id = id,
                            packageName = pkg,
                            appName = appName,
                            displayName = displayName,
                            isWatchNext = false,
                            programs = emptyList()
                        )
                    )
                }
            }
        }.onFailure { error ->
            if (error is SecurityException) {
                Log.w(TAG, "SecurityException reading TvProvider channels", error)
            } else {
                Log.w(TAG, "Failed reading TvProvider channels", error)
            }
        }
        return results
    }

    private fun queryChannelPrograms(
        channelId: Long,
        fallbackPackageName: String,
    ): List<TvChannelProgram> {
        val programs = mutableListOf<TvChannelProgram>()
        runCatching {
            context.contentResolver.query(
                PREVIEW_PROGRAMS_URI,
                PROGRAM_PROJECTION,
                "channel_id = ?",
                arrayOf(channelId.toString()),
                "weight DESC, _id ASC"
            )?.use { cursor ->
                readProgramsFromCursor(
                    cursor = cursor,
                    defaultChannelId = channelId,
                    defaultPackageName = fallbackPackageName,
                    output = programs
                )
            }
        }.onFailure { error ->
            if (error is SecurityException) {
                Log.w(TAG, "SecurityException reading preview programs for channel $channelId", error)
            } else {
                Log.w(TAG, "Failed reading preview programs for channel $channelId", error)
            }
        }
        return programs
    }

    private fun queryWatchNextPrograms(): List<TvChannelProgram> {
        val programs = mutableListOf<TvChannelProgram>()
        runCatching {
            context.contentResolver.query(
                WATCH_NEXT_URI,
                PROGRAM_PROJECTION,
                null,
                null,
                "last_engagement_time_utc_millis DESC, _id ASC"
            )?.use { cursor ->
                readProgramsFromCursor(
                    cursor = cursor,
                    defaultChannelId = -1L,
                    defaultPackageName = "",
                    output = programs
                )
            }
        }.onFailure { error ->
            if (error is SecurityException) {
                Log.w(TAG, "SecurityException reading Watch Next programs", error)
            } else {
                Log.w(TAG, "Failed reading Watch Next programs", error)
            }
        }
        return programs
    }

    private fun readProgramsFromCursor(
        cursor: Cursor,
        defaultChannelId: Long,
        defaultPackageName: String,
        output: MutableList<TvChannelProgram>,
    ) {
        val idIdx = cursor.getColumnIndex("_id")
        val pkgIdx = cursor.getColumnIndex("package_name")
        val titleIdx = cursor.getColumnIndex("title")
        val descIdx = cursor.getColumnIndex("short_description")
        val posterIdx = cursor.getColumnIndex("poster_art_uri")
        val intentIdx = cursor.getColumnIndex("intent_uri")
        val durationIdx = cursor.getColumnIndex("duration_millis")
        val positionIdx = cursor.getColumnIndex("last_playback_position_millis")
        val aspectIdx = cursor.getColumnIndex("poster_art_aspect_ratio")

        while (cursor.moveToNext() && output.size < MAX_PROGRAMS_PER_ROW) {
            val id = if (idIdx >= 0) cursor.getLong(idIdx) else continue
            val pkg = if (pkgIdx >= 0) {
                cursor.getString(pkgIdx)?.trim()?.takeIf { it.isNotEmpty() } ?: defaultPackageName
            } else {
                defaultPackageName
            }
            val title = if (titleIdx >= 0) {
                cursor.getString(titleIdx)?.trim().orEmpty()
            } else {
                ""
            }
            if (title.isEmpty()) continue

            val description = if (descIdx >= 0) cursor.getString(descIdx)?.trim() else null
            val posterUri = if (posterIdx >= 0) cursor.getString(posterIdx)?.trim() else null
            val intentUri = if (intentIdx >= 0) cursor.getString(intentIdx)?.trim() else null
            val duration = if (durationIdx >= 0 && !cursor.isNull(durationIdx)) cursor.getLong(durationIdx) else 0L
            val position = if (positionIdx >= 0 && !cursor.isNull(positionIdx)) cursor.getLong(positionIdx) else 0L
            val aspectCode = if (aspectIdx >= 0 && !cursor.isNull(aspectIdx)) cursor.getInt(aspectIdx) else 0

            output.add(
                TvChannelProgram(
                    id = id,
                    channelId = defaultChannelId,
                    packageName = pkg,
                    title = title,
                    description = description?.takeIf { it.isNotEmpty() },
                    posterArtUri = posterUri?.takeIf { it.isNotEmpty() },
                    intentUri = intentUri?.takeIf { it.isNotEmpty() },
                    durationMillis = duration,
                    lastPlaybackPositionMillis = position,
                    posterAspectRatio = posterAspectRatioFromCode(aspectCode)
                )
            )
        }
    }

    private fun resolveAppLabel(packageName: String): String {
        return runCatching {
            val pm = context.packageManager
            val appInfo = pm.getApplicationInfo(packageName, 0)
            pm.getApplicationLabel(appInfo).toString().trim().ifEmpty { packageName }
        }.getOrDefault(packageName)
    }

    companion object {
        private const val TAG = "TvChannelsService"
        const val PERMISSION_READ_TV_LISTINGS = "android.permission.READ_TV_LISTINGS"
        private const val MAX_PROGRAMS_PER_ROW = 25

        private val CHANNELS_URI: Uri = Uri.parse("content://android.media.tv/channel")
        private val PREVIEW_PROGRAMS_URI: Uri = Uri.parse("content://android.media.tv/preview_program")
        private val WATCH_NEXT_URI: Uri = Uri.parse("content://android.media.tv/watch_next_program")

        private val CHANNEL_PROJECTION = arrayOf(
            "_id",
            "package_name",
            "display_name"
        )

        private val PROGRAM_PROJECTION = arrayOf(
            "_id",
            "package_name",
            "title",
            "short_description",
            "poster_art_uri",
            "intent_uri",
            "duration_millis",
            "last_playback_position_millis",
            "poster_art_aspect_ratio"
        )

        private const val KEY_SHOW_ON_HOME = "tv_channels_show_on_home"
        private const val KEY_HIDDEN_CHANNEL_KEYS = "tv_channels_hidden_keys"
    }
}
