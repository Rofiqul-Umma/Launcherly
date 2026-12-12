package com.rofiq.launcherly

import com.rofiq.launcherly.utils.GoogleDriveUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GoogleDriveUtilsTest {

    @Test
    fun `converts drive file sharing URL to direct download URL`() {
        val input = "https://drive.google.com/file/d/1mGJIeS3n7csd4HipY8E41XLJFUpY5gmK/view?usp=drive_link"
        val expected = "https://drive.google.com/uc?export=view&id=1mGJIeS3n7csd4HipY8E41XLJFUpY5gmK"
        assertEquals(expected, GoogleDriveUtils.convertSharingUrlToDownloadUrl(input))
    }

    @Test
    fun `converts open id URL to direct download URL`() {
        val input = "https://drive.google.com/open?id=ABC_123-xyz&usp=sharing"
        val expected = "https://drive.google.com/uc?export=view&id=ABC_123-xyz"
        assertEquals(expected, GoogleDriveUtils.convertSharingUrlToDownloadUrl(input))
    }

    @Test
    fun `non-drive URL passes through unchanged`() {
        val input = "https://example.com/wallpaper.mp4"
        assertEquals(input, GoogleDriveUtils.convertSharingUrlToDownloadUrl(input))
    }

    @Test
    fun `creates thumbnail URL from drive URL and returns null for invalid URL`() {
        val input = "https://drive.google.com/file/d/FILE_ID_123/view"
        assertEquals(
            "https://drive.google.com/thumbnail?id=FILE_ID_123&sz=s500",
            GoogleDriveUtils.createThumbnailUrl(input)
        )
        assertNull(GoogleDriveUtils.createThumbnailUrl("https://example.com/no-id"))
    }
}
