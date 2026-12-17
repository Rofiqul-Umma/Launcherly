package com.rofiq.launcherly

import com.rofiq.launcherly.features.home.model.AppInfoModel
import com.rofiq.launcherly.features.search.view.filterSearchResults
import com.rofiq.launcherly.features.tv_channels.model.TvChannelProgram
import com.rofiq.launcherly.features.tv_channels.model.TvChannelRow
import org.junit.Assert.assertEquals
import org.junit.Test

class TvSearchFilterTest {

    @Test
    fun `filterSearchResults matches apps and channel programs case-insensitively`() {
        val apps = listOf(
            AppInfoModel("YouTube", "com.google.android.youtube.tv", null, null),
            AppInfoModel("Spotify", "com.spotify.tv.android", null, null)
        )
        val channels = listOf(
            TvChannelRow(
                id = 1L,
                packageName = "com.google.android.youtube.tv",
                appName = "YouTube",
                displayName = "Trending",
                isWatchNext = false,
                programs = listOf(
                    TvChannelProgram(10L, 1L, "com.google.android.youtube.tv", "Lo-fi Radio Live", "Chill beats", null, null, 0L, 0L, 16f / 9f),
                    TvChannelProgram(11L, 1L, "com.google.android.youtube.tv", "Tech News", "Gadgets", null, null, 0L, 0L, 16f / 9f)
                )
            )
        )

        val spotify = filterSearchResults("spot", apps, channels)
        assertEquals(listOf("Spotify"), spotify.apps.map { it.name })
        assertEquals(0, spotify.programs.size)

        val radio = filterSearchResults("radio", apps, channels)
        assertEquals(0, radio.apps.size)
        assertEquals(listOf("Lo-fi Radio Live"), radio.programs.map { it.title })
    }
}
