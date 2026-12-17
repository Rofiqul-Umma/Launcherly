package com.rofiq.launcherly

import com.rofiq.launcherly.features.parental_controls.service.hashPin
import com.rofiq.launcherly.features.parental_controls.service.isValidPin
import com.rofiq.launcherly.features.parental_controls.service.verifyPin
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ParentalControlsTest {

    @Test
    fun `isValidPin accepts only 4 numeric digits`() {
        assertTrue(isValidPin("0429"))
        assertFalse(isValidPin("123"))
        assertFalse(isValidPin("12345"))
        assertFalse(isValidPin("12a4"))
    }

    @Test
    fun `hashPin and verifyPin validate exact PINs via SHA-256`() {
        val hash = hashPin("2580")
        assertNotEquals("2580", hash)
        assertTrue(verifyPin("2580", hash))
        assertFalse(verifyPin("1111", hash))
        assertFalse(verifyPin("2580", ""))
    }
}
