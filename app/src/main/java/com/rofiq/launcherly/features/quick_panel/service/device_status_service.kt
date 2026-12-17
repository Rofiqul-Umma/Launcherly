package com.rofiq.launcherly.features.quick_panel.service

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import androidx.compose.runtime.Immutable

@Immutable
data class StorageInfo(
    val totalGb: Double,
    val availableGb: Double,
    val usedFraction: Float,
    val isLowStorage: Boolean,
)

private const val BYTES_PER_GB = 1024.0 * 1024.0 * 1024.0

fun computeStorageInfo(totalBytes: Long, availableBytes: Long): StorageInfo {
    if (totalBytes <= 0L) {
        return StorageInfo(totalGb = 0.0, availableGb = 0.0, usedFraction = 0f, isLowStorage = false)
    }
    val safeAvail = availableBytes.coerceIn(0L, totalBytes)
    val usedFraction = ((totalBytes - safeAvail).toDouble() / totalBytes.toDouble())
        .toFloat()
        .coerceIn(0f, 1f)
    return StorageInfo(
        totalGb = totalBytes / BYTES_PER_GB,
        availableGb = safeAvail / BYTES_PER_GB,
        usedFraction = usedFraction,
        isLowStorage = usedFraction >= 0.85f
    )
}

/**
 * Provides device storage metrics and safe TV settings/screensaver launchers for Quick Controls.
 */
class DeviceStatusService(private val context: Context) {

    fun getStorageInfo(): StorageInfo {
        return runCatching {
            val stat = StatFs(Environment.getDataDirectory().path)
            computeStorageInfo(stat.totalBytes, stat.availableBytes)
        }.getOrDefault(StorageInfo(0.0, 0.0, 0f, false))
    }

    fun openBluetoothSettings(): Boolean = startFirstAvailable(
        Settings.ACTION_BLUETOOTH_SETTINGS,
        Settings.ACTION_SETTINGS
    )

    fun openDisplayAndSoundSettings(): Boolean = startFirstAvailable(
        Settings.ACTION_DISPLAY_SETTINGS,
        Settings.ACTION_SOUND_SETTINGS,
        Settings.ACTION_SETTINGS
    )

    fun openStorageSettings(): Boolean = startFirstAvailable(
        Settings.ACTION_INTERNAL_STORAGE_SETTINGS,
        Settings.ACTION_MEMORY_CARD_SETTINGS,
        Settings.ACTION_SETTINGS
    )

    fun openMediaAccessSettings(): Boolean = startFirstAvailable(
        Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS,
        Settings.ACTION_SETTINGS
    )

    fun startScreensaver(): Boolean {
        val dreamLaunched = runCatching {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                component = ComponentName(
                    "com.android.systemui",
                    "com.android.systemui.Somnambulator"
                )
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.isSuccess
        if (dreamLaunched) return true

        return startFirstAvailable(Settings.ACTION_DREAM_SETTINGS, Settings.ACTION_DISPLAY_SETTINGS)
    }

    private fun startFirstAvailable(vararg actions: String): Boolean {
        for (action in actions) {
            val started = runCatching {
                val intent = Intent(action).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            }.isSuccess
            if (started) return true
        }
        return false
    }
}
