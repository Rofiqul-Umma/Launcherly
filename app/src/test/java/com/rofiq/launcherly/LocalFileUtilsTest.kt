package com.rofiq.launcherly

import com.rofiq.launcherly.features.background_settings.utils.LocalFileUtils
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalFileUtilsTest {

    @Test
    fun `isLocalFile distinguishes local paths from http and https URLs`() {
        assertTrue(LocalFileUtils.isLocalFile("/data/user/0/com.rofiq.launcherly/files/backgrounds/my video.mp4"))
        assertTrue(LocalFileUtils.isLocalFile("android.resource://com.rofiq.launcherly/raw/default_background_image"))
        assertFalse(LocalFileUtils.isLocalFile("http://example.com/bg.jpg"))
        assertFalse(LocalFileUtils.isLocalFile("https://drive.google.com/file/d/123/view"))
    }

    @Test
    fun `isAndroidResource matches android resource scheme only`() {
        assertTrue(LocalFileUtils.isAndroidResource("android.resource://com.rofiq.launcherly/raw/default_background_image"))
        assertFalse(LocalFileUtils.isAndroidResource("/storage/emulated/0/bg.png"))
        assertFalse(LocalFileUtils.isAndroidResource("https://example.com/bg.png"))
    }
}
