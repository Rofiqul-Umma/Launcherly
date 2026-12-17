package com.rofiq.launcherly

import android.media.tv.TvInputInfo
import android.media.tv.TvInputManager
import com.rofiq.launcherly.features.tv_inputs.model.TvInputConnectionState
import com.rofiq.launcherly.features.tv_inputs.model.TvInputItem
import com.rofiq.launcherly.features.tv_inputs.model.TvInputType
import com.rofiq.launcherly.features.tv_inputs.service.mapConnectionState
import com.rofiq.launcherly.features.tv_inputs.service.mapTvInputType
import com.rofiq.launcherly.features.tv_inputs.service.sampleEmulatorInputs
import com.rofiq.launcherly.features.tv_inputs.service.sortTvInputs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TvInputServiceTest {

    @Test
    fun `mapTvInputType maps Android TvInputInfo types accurately`() {
        assertEquals(TvInputType.HDMI, mapTvInputType(TvInputInfo.TYPE_HDMI))
        assertEquals(TvInputType.TUNER, mapTvInputType(TvInputInfo.TYPE_TUNER))
        assertEquals(TvInputType.COMPOSITE, mapTvInputType(TvInputInfo.TYPE_COMPOSITE))
        assertEquals(TvInputType.COMPONENT, mapTvInputType(TvInputInfo.TYPE_COMPONENT))
        assertEquals(TvInputType.VGA, mapTvInputType(TvInputInfo.TYPE_VGA))
        assertEquals(TvInputType.DISPLAY_PORT, mapTvInputType(TvInputInfo.TYPE_DISPLAY_PORT))
        assertEquals(TvInputType.SCART, mapTvInputType(TvInputInfo.TYPE_SCART))
        assertEquals(TvInputType.DVI, mapTvInputType(TvInputInfo.TYPE_DVI))
        assertEquals(TvInputType.SVIDEO, mapTvInputType(TvInputInfo.TYPE_SVIDEO))
        assertEquals(TvInputType.OTHER, mapTvInputType(-999))
    }

    @Test
    fun `mapConnectionState maps TvInputManager states accurately`() {
        assertEquals(
            TvInputConnectionState.CONNECTED,
            mapConnectionState(TvInputManager.INPUT_STATE_CONNECTED)
        )
        assertEquals(
            TvInputConnectionState.CONNECTED_STANDBY,
            mapConnectionState(TvInputManager.INPUT_STATE_CONNECTED_STANDBY)
        )
        assertEquals(
            TvInputConnectionState.DISCONNECTED,
            mapConnectionState(TvInputManager.INPUT_STATE_DISCONNECTED)
        )
        assertEquals(
            TvInputConnectionState.UNKNOWN,
            mapConnectionState(999)
        )
    }

    @Test
    fun `sortTvInputs orders by connection priority, HDMI first, and port number`() {
        val unsorted = listOf(
            TvInputItem("av", "AV 1", null, TvInputType.COMPOSITE, TvInputConnectionState.DISCONNECTED, true),
            TvInputItem("tuner", "Live TV", "Antenna", TvInputType.TUNER, TvInputConnectionState.CONNECTED, false),
            TvInputItem("hdmi10", "HDMI 10", "Switch", TvInputType.HDMI, TvInputConnectionState.CONNECTED, true),
            TvInputItem("hdmi2", "HDMI 2", "Apple TV", TvInputType.HDMI, TvInputConnectionState.CONNECTED_STANDBY, true),
            TvInputItem("hdmi1", "HDMI 1", "PS5", TvInputType.HDMI, TvInputConnectionState.CONNECTED, true),
            TvInputItem("hdmi4", "HDMI 4", null, TvInputType.HDMI, TvInputConnectionState.DISCONNECTED, true)
        )

        val sorted = sortTvInputs(unsorted)

        assertEquals(
            listOf("hdmi1", "hdmi10", "tuner", "hdmi2", "hdmi4", "av"),
            sorted.map { it.id }
        )
    }

    @Test
    fun `sampleEmulatorInputs returns expected demo sources`() {
        val samples = sampleEmulatorInputs()
        assertEquals(6, samples.size)
        assertTrue(samples.all { it.isDemo })
        assertTrue(samples.any { it.label == "HDMI 1" && it.deviceName == "PlayStation 5" })
        assertTrue(samples.any { it.type == TvInputType.TUNER && it.state == TvInputConnectionState.CONNECTED })
    }
}
