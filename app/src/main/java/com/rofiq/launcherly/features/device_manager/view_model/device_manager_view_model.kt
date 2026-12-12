package com.rofiq.launcherly.features.device_manager.view_model

import androidx.lifecycle.ViewModel
import com.rofiq.launcherly.features.device_manager.service.DeviceManagerService
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class DeviceManagerViewModel @Inject constructor(val service: DeviceManagerService) : ViewModel() {

    fun openSystemSettings() {
        service.openSystemSettings()
    }

    fun openNetworkSettings() {
        service.openNetworkSettings()
    }
}