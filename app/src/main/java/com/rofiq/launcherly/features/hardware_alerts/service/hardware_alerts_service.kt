package com.rofiq.launcherly.features.hardware_alerts.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.input.InputManager
import android.hardware.usb.UsbManager
import android.os.Handler
import android.os.Looper
import android.view.InputDevice
import androidx.core.content.ContextCompat
import com.rofiq.launcherly.features.hardware_alerts.model.HardwareAlert
import com.rofiq.launcherly.features.hardware_alerts.model.HardwareAlertKind

fun isGamepadSource(sources: Int): Boolean {
    return (sources and InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD ||
        (sources and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK
}

/**
 * Monitors USB storage mount/attach broadcasts and gamepad controller connections on Android TV.
 */
class HardwareAlertsService(private val context: Context) {

    class Registration(
        val inputListener: InputManager.InputDeviceListener?,
        val usbReceiver: BroadcastReceiver?,
    )

    fun registerListeners(onAlert: (HardwareAlert) -> Unit): Registration {
        val inputManager = context.getSystemService(Context.INPUT_SERVICE) as? InputManager
        val inputListener = if (inputManager != null) {
            object : InputManager.InputDeviceListener {
                override fun onInputDeviceAdded(deviceId: Int) {
                    val device = inputManager.getInputDevice(deviceId) ?: return
                    if (isGamepadSource(device.sources)) {
                        val name = device.name?.takeIf { it.isNotBlank() } ?: "Wireless Controller"
                        onAlert(
                            HardwareAlert(
                                kind = HardwareAlertKind.GAMEPAD,
                                title = "Gamepad Connected",
                                subtitle = name,
                                actionLabel = "Open Games"
                            )
                        )
                    }
                }

                override fun onInputDeviceRemoved(deviceId: Int) = Unit
                override fun onInputDeviceChanged(deviceId: Int) = Unit
            }.also { listener ->
                runCatching {
                    inputManager.registerInputDeviceListener(listener, Handler(Looper.getMainLooper()))
                }
            }
        } else {
            null
        }

        val usbReceiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                val action = intent?.action ?: return
                if (action == Intent.ACTION_MEDIA_MOUNTED || action == UsbManager.ACTION_USB_DEVICE_ATTACHED) {
                    onAlert(
                        HardwareAlert(
                            kind = HardwareAlertKind.USB_STORAGE,
                            title = "USB Drive Connected",
                            subtitle = "Browse images and videos for your background",
                            actionLabel = "Open Media"
                        )
                    )
                }
            }
        }

        val mediaFilter = IntentFilter().apply {
            addAction(Intent.ACTION_MEDIA_MOUNTED)
            addDataScheme("file")
        }
        val usbFilter = IntentFilter(UsbManager.ACTION_USB_DEVICE_ATTACHED)

        runCatching {
            ContextCompat.registerReceiver(
                context,
                usbReceiver,
                mediaFilter,
                ContextCompat.RECEIVER_EXPORTED
            )
        }
        runCatching {
            ContextCompat.registerReceiver(
                context,
                usbReceiver,
                usbFilter,
                ContextCompat.RECEIVER_EXPORTED
            )
        }

        return Registration(inputListener = inputListener, usbReceiver = usbReceiver)
    }

    fun unregisterListeners(registration: Registration?) {
        if (registration == null) return
        val inputManager = context.getSystemService(Context.INPUT_SERVICE) as? InputManager
        registration.inputListener?.let { listener ->
            runCatching { inputManager?.unregisterInputDeviceListener(listener) }
        }
        registration.usbReceiver?.let { receiver ->
            runCatching { context.unregisterReceiver(receiver) }
        }
    }
}
