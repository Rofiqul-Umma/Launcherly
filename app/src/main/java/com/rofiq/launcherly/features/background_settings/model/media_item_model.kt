package com.rofiq.launcherly.features.background_settings.model

import android.net.Uri

data class MediaItemModel(
    val uri: Uri,
    val mediaType: Int,
    val path: String,
    val displayName: String = "",
)