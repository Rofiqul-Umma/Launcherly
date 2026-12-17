package com.rofiq.launcherly

import com.rofiq.launcherly.features.quick_panel.service.computeStorageInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DeviceStatusServiceTest {

    @Test
    fun `computeStorageInfo calculates GB and low storage threshold correctly`() {
        val gb = 1024L * 1024L * 1024L
        val healthy = computeStorageInfo(totalBytes = 16L * gb, availableBytes = 8L * gb)
        assertEquals(16.0, healthy.totalGb, 0.01)
        assertEquals(8.0, healthy.availableGb, 0.01)
        assertEquals(0.5f, healthy.usedFraction, 0.01f)
        assertFalse(healthy.isLowStorage)

        val low = computeStorageInfo(totalBytes = 16L * gb, availableBytes = 1L * gb)
        assertTrue(low.usedFraction >= 0.85f)
        assertTrue(low.isLowStorage)
    }
}
