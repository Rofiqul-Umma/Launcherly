package com.rofiq.launcherly.features.quick_panel.view_model

import androidx.lifecycle.ViewModel
import com.rofiq.launcherly.features.quick_panel.service.DeviceStatusService
import com.rofiq.launcherly.features.quick_panel.service.StorageInfo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class QuickPanelViewModel @Inject constructor(
    private val deviceStatusService: DeviceStatusService,
) : ViewModel() {

    private val _storageInfo = MutableStateFlow(deviceStatusService.getStorageInfo())
    val storageInfo: StateFlow<StorageInfo> = _storageInfo.asStateFlow()

    fun refreshStorage() {
        _storageInfo.value = deviceStatusService.getStorageInfo()
    }

    fun openBluetoothSettings() {
        deviceStatusService.openBluetoothSettings()
    }

    fun openDisplayAndSoundSettings() {
        deviceStatusService.openDisplayAndSoundSettings()
    }

    fun openStorageSettings() {
        deviceStatusService.openStorageSettings()
    }

    fun startScreensaver() {
        deviceStatusService.startScreensaver()
    }

    fun openMediaAccessSettings() {
        deviceStatusService.openMediaAccessSettings()
    }
}
