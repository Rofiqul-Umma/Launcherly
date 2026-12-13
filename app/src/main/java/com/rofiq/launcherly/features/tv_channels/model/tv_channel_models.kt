package com.rofiq.launcherly.features.tv_channels.model

/**
 * Represents a single playable item inside an Android TV home screen channel row
 * (e.g., a SmartTube video, YouTube recommendation, or Watch Next entry).
 */
data class TvChannelProgram(
    val id: Long,
    val channelId: Long,
    val packageName: String,
    val title: String,
    val description: String? = null,
    val posterArtUri: String? = null,
    val intentUri: String? = null,
    val durationMillis: Long = 0L,
    val lastPlaybackPositionMillis: Long = 0L,
    val posterAspectRatio: Float = 16f / 9f,
) {
    /** Normalized playback completion fraction in [0f, 1f] when resume info is present. */
    val watchProgressFraction: Float?
        get() = if (durationMillis > 0L && lastPlaybackPositionMillis > 0L) {
            (lastPlaybackPositionMillis.toFloat() / durationMillis.toFloat()).coerceIn(0f, 1f)
        } else {
            null
        }
}

/**
 * Represents a channel row published via Android TV's TvProvider.
 */
data class TvChannelRow(
    val id: Long,
    val packageName: String,
    val appName: String,
    val displayName: String,
    val isWatchNext: Boolean = false,
    val programs: List<TvChannelProgram> = emptyList(),
) {
    val channelKey: String
        get() = if (isWatchNext) WATCH_NEXT_KEY else "$packageName:$id"

    companion object {
        const val WATCH_NEXT_KEY = "watch_next"
    }
}

/**
 * User preferences governing which TvProvider channels are displayed on Home.
 */
data class TvChannelsSettings(
    val showChannelsOnHome: Boolean = true,
    val hiddenChannelKeys: Set<String> = emptySet(),
)

/**
 * Maps `TvContract.PreviewPrograms.ASPECT_RATIO_*` integer codes to width/height ratios.
 */
fun posterAspectRatioFromCode(code: Int): Float = when (code) {
    0 -> 16f / 9f
    1 -> 3f / 2f
    2 -> 4f / 3f
    3 -> 1f
    4 -> 2f / 3f
    5 -> 1.441f
    else -> 16f / 9f
}

/**
 * Filters [allChannels] according to [settings], dropping hidden or empty rows.
 */
fun filterVisibleChannels(
    allChannels: List<TvChannelRow>,
    settings: TvChannelsSettings,
): List<TvChannelRow> {
    if (!settings.showChannelsOnHome) return emptyList()
    return allChannels.filter { channel ->
        channel.channelKey !in settings.hiddenChannelKeys && channel.programs.isNotEmpty()
    }
}
