package com.rofiq.launcherly.features.parental_controls.model

import androidx.compose.runtime.Immutable

@Immutable
data class ParentalControlsState(
    val hasPin: Boolean = false,
    val lockSettingsWithPin: Boolean = false,
    val kidsModeEnabled: Boolean = false,
    val kidsAllowedPackages: Set<String> = emptySet(),
)
