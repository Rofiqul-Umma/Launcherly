package com.rofiq.launcherly.features.device_manager.service

import android.content.Context
import android.content.Intent
import android.provider.Settings
import javax.inject.Inject

class DeviceManagerService @Inject constructor(val context: Context){

    fun openSystemSettings(){
        try {
            val intent = Intent(Settings.ACTION_SETTINGS)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            context.startActivity(intent)
        } catch (e: Exception){
            e.printStackTrace()
        }
    }

    fun openNetworkSettings() {
        val actions = listOf(
            Settings.ACTION_WIFI_SETTINGS,
            Settings.ACTION_WIRELESS_SETTINGS,
            Settings.ACTION_SETTINGS
        )
        for (action in actions) {
            val started = runCatching {
                val intent = Intent(action).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                context.startActivity(intent)
            }.isSuccess
            if (started) return
        }
    }
}