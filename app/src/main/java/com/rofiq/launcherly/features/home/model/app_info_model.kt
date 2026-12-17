package com.rofiq.launcherly.features.home.model

import android.content.Intent
import android.graphics.drawable.Drawable
import androidx.compose.runtime.Immutable

@Immutable
data class AppInfoModel(
    val name: String,
    val packageName: String,
    val icon: Drawable?,
    val launcherIntent: Intent?,
    val banner: Drawable? = null,
    val isGame: Boolean = false,
    val isSideloaded: Boolean = false,
)
