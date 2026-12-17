package com.rofiq.launcherly

import android.view.InputDevice
import com.rofiq.launcherly.features.hardware_alerts.service.isGamepadSource
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HardwareAlertsTest {

    @Test
    fun `isGamepadSource detects gamepads and joysticks while ignoring keyboards`() {
        assertTrue(isGamepadSource(InputDevice.SOURCE_GAMEPAD))
        assertTrue(isGamepadSource(InputDevice.SOURCE_JOYSTICK))
        assertTrue(isGamepadSource(InputDevice.SOURCE_DPAD or InputDevice.SOURCE_GAMEPAD))
        assertFalse(isGamepadSource(InputDevice.SOURCE_KEYBOARD))
        assertFalse(isGamepadSource(InputDevice.SOURCE_MOUSE))
    }
}
