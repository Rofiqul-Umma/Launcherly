package com.rofiq.launcherly

import com.rofiq.launcherly.features.tv_channels.model.TvChannelProgram
import com.rofiq.launcherly.features.tv_channels.model.TvChannelRow
import com.rofiq.launcherly.features.tv_channels.model.TvChannelsSettings
import com.rofiq.launcherly.features.tv_channels.model.filterVisibleChannels
import com.rofiq.launcherly.features.tv_channels.model.posterAspectRatioFromCode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TvChannelsModelTest {

    @Test
    fun `watchProgressFraction handles zero, partial, and clamped values`() {
        val noDuration = TvChannelProgram(
            id = 1L,
            channelId = 10L,
            packageName = "com.teamsmart.videomanager.tv",
            title = "SmartTube Video",
            durationMillis = 0L,
            lastPlaybackPositionMillis = 5000L
        )
        assertNull(noDuration.watchProgressFraction)

        val notStarted = noDuration.copy(durationMillis = 1000L, lastPlaybackPositionMillis = 0L)
        assertNull(notStarted.watchProgressFraction)

        val halfway = noDuration.copy(durationMillis = 1000L, lastPlaybackPositionMillis = 500L)
        assertEquals(0.5f, halfway.watchProgressFraction!!, 0.001f)

        val clamped = noDuration.copy(durationMillis = 1000L, lastPlaybackPositionMillis = 1500L)
        assertEquals(1.0f, clamped.watchProgressFraction!!, 0.001f)
    }

    @Test
    fun `channelKey distinguishes watch next from app channels`() {
        val watchNext = TvChannelRow(
            id = -1L,
            packageName = "android.media.tv",
            appName = "Continue Watching",
            displayName = "Watch Next",
            isWatchNext = true
        )
        val smartTube = TvChannelRow(
            id = 42L,
            packageName = "com.teamsmart.videomanager.tv",
            appName = "SmartTube",
            displayName = "Subscriptions",
            isWatchNext = false
        )

        assertEquals(TvChannelRow.WATCH_NEXT_KEY, watchNext.channelKey)
        assertEquals("com.teamsmart.videomanager.tv:42", smartTube.channelKey)
    }

    @Test
    fun `posterAspectRatioFromCode maps known codes and defaults to 16 by 9`() {
        assertEquals(16f / 9f, posterAspectRatioFromCode(0), 0.001f)
        assertEquals(3f / 2f, posterAspectRatioFromCode(1), 0.001f)
        assertEquals(4f / 3f, posterAspectRatioFromCode(2), 0.001f)
        assertEquals(1f, posterAspectRatioFromCode(3), 0.001f)
        assertEquals(2f / 3f, posterAspectRatioFromCode(4), 0.001f)
        assertEquals(1.441f, posterAspectRatioFromCode(5), 0.001f)
        assertEquals(16f / 9f, posterAspectRatioFromCode(99), 0.001f)
    }

    @Test
    fun `filterVisibleChannels honors master toggle, hidden keys, and drops empty rows`() {
        val sampleProgram = TvChannelProgram(
            id = 1L,
            channelId = 1L,
            packageName = "com.teamsmart.videomanager.tv",
            title = "Android TV Review"
        )
        val watchNext = TvChannelRow(
            id = -1L,
            packageName = "android.media.tv",
            appName = "Continue Watching",
            displayName = "Watch Next",
            isWatchNext = true,
            programs = listOf(sampleProgram)
        )
        val smartTubeSubs = TvChannelRow(
            id = 7L,
            packageName = "com.teamsmart.videomanager.tv",
            appName = "SmartTube",
            displayName = "Subscriptions",
            programs = listOf(sampleProgram.copy(id = 2L))
        )
        val emptyRow = TvChannelRow(
            id = 9L,
            packageName = "com.example.empty",
            appName = "Empty",
            displayName = "Empty Channel",
            programs = emptyList()
        )
        val all = listOf(watchNext, smartTubeSubs, emptyRow)

        assertEquals(
            emptyList<TvChannelRow>(),
            filterVisibleChannels(all, TvChannelsSettings(showChannelsOnHome = false))
        )

        assertEquals(
            listOf(watchNext, smartTubeSubs),
            filterVisibleChannels(all, TvChannelsSettings(showChannelsOnHome = true))
        )

        assertEquals(
            listOf(smartTubeSubs),
            filterVisibleChannels(
                all,
                TvChannelsSettings(
                    showChannelsOnHome = true,
                    hiddenChannelKeys = setOf(TvChannelRow.WATCH_NEXT_KEY)
                )
            )
        )
    }
}
