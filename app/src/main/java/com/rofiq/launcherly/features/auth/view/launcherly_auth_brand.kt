package com.rofiq.launcherly.features.auth.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.rofiq.launcherly.R

internal const val AUTH_ARTWORK_FRACTION = 0.55f

@Composable
internal fun LauncherlyAuthArtwork(modifier: Modifier = Modifier) {
    val background = colorResource(R.color.launcherly_auth_background)
    Box(modifier) {
        Image(
            painter = painterResource(R.drawable.launcherly_login_hero),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.horizontalGradient(
                        0f to Color.Transparent,
                        0.55f to Color.Transparent,
                        0.80f to background.copy(alpha = 0.55f),
                        1f to background
                    )
                )
                .background(
                    Brush.verticalGradient(
                        0f to background.copy(alpha = 0.12f),
                        0.54f to Color.Transparent,
                        1f to background.copy(alpha = 0.86f)
                    )
                )
        )
    }
}

@Composable
internal fun LauncherlyBrandLockup() {
    val appName = stringResource(R.string.app_name)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.semantics { contentDescription = appName }
    ) {
        Image(
            painter = painterResource(R.drawable.launcherly_icon),
            contentDescription = null,
            modifier = Modifier.size(48.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Image(
            painter = painterResource(R.drawable.launcherly_wordmark),
            contentDescription = null,
            alignment = Alignment.CenterStart,
            modifier = Modifier.size(width = 210.dp, height = 44.dp)
        )
    }
}
