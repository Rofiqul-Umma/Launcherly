package com.rofiq.launcherly.features.hardware_alerts.model

import androidx.compose.runtime.Immutable

enum class HardwareAlertKind {
    USB_STORAGE,
    GAMEPAD,
}

@Immutable
data class HardwareAlert(
    val kind: HardwareAlertKind,
    val title: String,
    val subtitle: String,
    val actionLabel: String,
)
