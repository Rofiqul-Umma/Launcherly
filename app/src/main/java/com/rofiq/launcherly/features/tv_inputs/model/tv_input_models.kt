package com.rofiq.launcherly.features.tv_inputs.model

import androidx.compose.runtime.Immutable

enum class TvInputType {
    HDMI,
    TUNER,
    COMPOSITE,
    COMPONENT,
    VGA,
    DISPLAY_PORT,
    SCART,
    DVI,
    SVIDEO,
    OTHER,
}

enum class TvInputConnectionState {
    CONNECTED,
    CONNECTED_STANDBY,
    DISCONNECTED,
    UNKNOWN,
}

@Immutable
data class TvInputItem(
    val id: String,
    val label: String,
    val deviceName: String?,
    val type: TvInputType,
    val state: TvInputConnectionState,
    val isPassthrough: Boolean,
    val isDemo: Boolean = false,
)

@Immutable
data class TvInputsUiState(
    val inputs: List<TvInputItem> = emptyList(),
    val isDemoMode: Boolean = false,
    val isLoading: Boolean = false,
    val statusMessage: String? = null,
)
