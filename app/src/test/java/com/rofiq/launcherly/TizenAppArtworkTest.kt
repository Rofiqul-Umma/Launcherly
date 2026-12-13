package com.rofiq.launcherly

import com.rofiq.launcherly.features.home.view.component.TizenBrandPreset
import com.rofiq.launcherly.features.home.view.component.resolveTizenBrandPreset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TizenAppArtworkTest {

    @Test
    fun `resolveTizenBrandPreset maps essential TV packages accurately`() {
        assertEquals(
            TizenBrandPreset.YOUTUBE,
            resolveTizenBrandPreset("com.google.android.youtube.tv", "YouTube")
        )
        assertEquals(
            TizenBrandPreset.YOUTUBE_MUSIC,
            resolveTizenBrandPreset("com.google.android.youtube.tvmusic", "YouTube Music")
        )
        listOf(
            "org.smarttube.stable",
            "org.smarttube.beta",
            "app.smarttube.fdroid",
            "com.teamsmart.videomanager.tv",
            "com.liskovsoft.smarttubetv.beta"
        ).forEach { packageName ->
            assertEquals(TizenBrandPreset.SMARTTUBE, resolveTizenBrandPreset(packageName, ""))
        }
        assertEquals(
            TizenBrandPreset.NETFLIX,
            resolveTizenBrandPreset("com.netflix.ninja", "Netflix")
        )
        assertEquals(
            TizenBrandPreset.SPOTIFY,
            resolveTizenBrandPreset("com.spotify.tv.android", "Spotify")
        )
        assertEquals(
            TizenBrandPreset.PRIME_VIDEO,
            resolveTizenBrandPreset("com.amazon.amazonvideo.livingroom", "Prime Video")
        )
        assertEquals(
            TizenBrandPreset.DISNEY_PLUS,
            resolveTizenBrandPreset("com.disney.disneyplus", "Disney+")
        )
        assertEquals(
            TizenBrandPreset.MAX,
            resolveTizenBrandPreset("com.wbd.stream", "Max")
        )
        assertEquals(
            TizenBrandPreset.VIDIO,
            resolveTizenBrandPreset("com.vidio.android.tv", "Vidio")
        )
        assertEquals(
            TizenBrandPreset.VISION_PLUS,
            resolveTizenBrandPreset("id.visionplus.android.atv", "Vision+")
        )
        assertEquals(
            TizenBrandPreset.IQIYI,
            resolveTizenBrandPreset("com.iqiyi.i18n.tv", "iQIYI Video – Dramas & Movies")
        )
        assertEquals(
            TizenBrandPreset.IQIYI,
            resolveTizenBrandPreset("com.iqiyi.i18n", "iQIYI Video")
        )
        assertEquals(
            TizenBrandPreset.PLAY_STORE,
            resolveTizenBrandPreset("com.android.vending", "Google Play Store")
        )
        assertEquals(
            TizenBrandPreset.PLAY_GAMES,
            resolveTizenBrandPreset("com.google.android.play.games", "Google Play Games")
        )
        assertEquals(
            TizenBrandPreset.SETTINGS,
            resolveTizenBrandPreset("com.android.tv.settings", "Settings")
        )
        assertEquals(
            TizenBrandPreset.BROWSER,
            resolveTizenBrandPreset("com.android.chrome", "Chrome")
        )
    }

    @Test
    fun `resolveTizenBrandPreset falls back to app name and returns null for unknown apps`() {
        assertEquals(
            TizenBrandPreset.YOUTUBE_MUSIC,
            resolveTizenBrandPreset("com.custom.pkg", "YouTube Music")
        )
        assertEquals(
            TizenBrandPreset.YOUTUBE,
            resolveTizenBrandPreset("com.custom.pkg", "YouTube")
        )
        assertNull(resolveTizenBrandPreset("com.example.unknown", "My Custom Utility"))
        assertNull(resolveTizenBrandPreset("com.google.android.youtube.tvkids", "YouTube Kids"))
    }
}
