package com.rofiq.launcherly.features.background_settings.model

import androidx.compose.runtime.Immutable

enum class WallpaperRotationInterval(val label: String, val minutes: Int) {
    OFF("Off", 0),
    EVERY_15_MIN("Every 15 min", 15),
    EVERY_30_MIN("Every 30 min", 30),
    HOURLY("Every hour", 60);

    fun next(): WallpaperRotationInterval = entries[(ordinal + 1) % entries.size]
}

enum class NightDimmingMode(val label: String) {
    OFF("Off"),
    AUTO("Auto (8 PM – 6 AM)"),
    ALWAYS_ON("Always On");

    fun next(): NightDimmingMode = entries[(ordinal + 1) % entries.size]
}

@Immutable
data class AmbienceSettings(
    val rotationInterval: WallpaperRotationInterval = WallpaperRotationInterval.OFF,
    val nightDimmingMode: NightDimmingMode = NightDimmingMode.OFF,
)

fun computeNightScrimExtraAlpha(mode: NightDimmingMode, hourOfDay: Int): Float = when (mode) {
    NightDimmingMode.OFF -> 0f
    NightDimmingMode.ALWAYS_ON -> 0.26f
    NightDimmingMode.AUTO -> if (hourOfDay >= 20 || hourOfDay < 6) 0.26f else 0f
}

fun pickNextRotatedBackground(
    current: BackgroundSetting,
    pool: List<BackgroundSetting>,
): BackgroundSetting? {
    if (pool.isEmpty()) return null
    val idx = pool.indexOfFirst {
        it.resourcePath == current.resourcePath && it.type == current.type
    }
    return if (idx < 0) pool.first() else pool[(idx + 1) % pool.size]
}
