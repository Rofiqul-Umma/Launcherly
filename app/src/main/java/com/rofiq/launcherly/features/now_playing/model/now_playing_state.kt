package com.rofiq.launcherly.features.now_playing.model

import androidx.compose.runtime.Immutable

@Immutable
data class NowPlayingState(
    val hasListenerPermission: Boolean = false,
    val title: String = "",
    val artist: String = "",
    val appLabel: String = "",
    val isPlaying: Boolean = false,
) {
    val isActive: Boolean
        get() = title.isNotBlank()
}
