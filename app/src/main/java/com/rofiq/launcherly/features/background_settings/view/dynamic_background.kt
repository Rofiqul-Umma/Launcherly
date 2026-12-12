package com.rofiq.launcherly.features.background_settings.view

import android.view.ViewGroup
import androidx.annotation.OptIn
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.bumptech.glide.integration.compose.placeholder
import com.rofiq.launcherly.R
import com.rofiq.launcherly.features.background_settings.model.BackgroundSourceType
import com.rofiq.launcherly.features.background_settings.model.BackgroundType
import com.rofiq.launcherly.features.background_settings.utils.LocalFileUtils
import com.rofiq.launcherly.features.background_settings.view_model.BackgroundSettingsLoaded
import com.rofiq.launcherly.features.background_settings.view_model.BackgroundSettingsViewModel
import com.rofiq.launcherly.utils.GoogleDriveUtils

@OptIn(UnstableApi::class)
@kotlin.OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun DynamicBackground(
    backgroundVM: BackgroundSettingsViewModel = hiltViewModel()
) {
    val context = LocalContext.current.applicationContext
    val lifecycleOwner = LocalLifecycleOwner.current
    val backgroundSettingsState by backgroundVM.backgroundSettingsState.collectAsState()
    val exoPlayer by backgroundVM.exoPlayer.collectAsState()
    val videoPlaybackError by backgroundVM.videoPlaybackError.collectAsState()
    val videoFrameRendered by backgroundVM.videoFrameRendered.collectAsState()

    val currentBackground = when (val state = backgroundSettingsState) {
        is BackgroundSettingsLoaded -> state.currentBackground
        else -> null
    }

    LaunchedEffect(currentBackground, context) {
        currentBackground?.let { background ->
            if (background.type == BackgroundType.VIDEO) {
                val videoUrl = if (background.sourceType == BackgroundSourceType.URL) {
                    GoogleDriveUtils.convertSharingUrlToDownloadUrl(background.resourcePath)
                } else {
                    background.resourcePath
                }
                if (videoUrl.isNotBlank()) {
                    backgroundVM.initializePlayer(context, videoUrl)
                }
            }
        }
    }

    DisposableEffect(lifecycleOwner, backgroundVM, currentBackground) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    currentBackground?.let { background ->
                        if (background.type == BackgroundType.VIDEO) {
                            val videoUrl = if (background.sourceType == BackgroundSourceType.URL) {
                                GoogleDriveUtils.convertSharingUrlToDownloadUrl(background.resourcePath)
                            } else {
                                background.resourcePath
                            }
                            if (videoUrl.isNotBlank()) {
                                backgroundVM.initializePlayer(context, videoUrl)
                                backgroundVM.playPlayer()
                            }
                        }
                    }
                }

                Lifecycle.Event.ON_STOP -> {
                    backgroundVM.pausePlayer()
                    backgroundVM.onVideoSurfaceDetached()
                }

                Lifecycle.Event.ON_DESTROY -> {
                    backgroundVM.pausePlayer()
                }

                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    currentBackground?.let { background ->
        when (background.type) {
            BackgroundType.VIDEO -> {
                if (videoPlaybackError) {
                    Image(
                        painter = painterResource(id = R.raw.default_background_image),
                        contentDescription = "Fallback Background",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize()) {
                        AndroidView(
                            factory = { ctx ->
                                backgroundVM.onVideoSurfaceDetached()
                                PlayerView(ctx).apply {
                                    isFocusable = false
                                    isFocusableInTouchMode = false
                                    descendantFocusability = ViewGroup.FOCUS_BLOCK_DESCENDANTS
                                    setShutterBackgroundColor(android.graphics.Color.TRANSPARENT)
                                    exoPlayer?.let { player ->
                                        this.player = player
                                    }
                                    useController = false
                                    useArtwork = false
                                    controllerAutoShow = false
                                    setKeepContentOnPlayerReset(true)
                                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                                }
                            },
                            update = { playerView ->
                                exoPlayer?.let { player ->
                                    if (playerView.player != player) {
                                        playerView.player = player
                                    }
                                }
                            },
                            onRelease = { playerView ->
                                playerView.player = null
                                backgroundVM.onVideoSurfaceDetached()
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                        val coverAlpha by animateFloatAsState(
                            targetValue = if (videoFrameRendered) 0f else 1f,
                            animationSpec = tween(350),
                            label = "videoCover"
                        )
                        if (coverAlpha > 0f) {
                            Image(
                                painter = painterResource(id = R.raw.default_background_image),
                                contentDescription = null,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer { alpha = coverAlpha },
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }
            }

            BackgroundType.IMAGE -> {
                val imageModel: Any =
                    if (background.sourceType == BackgroundSourceType.LOCAL &&
                        LocalFileUtils.isLocalFile(background.resourcePath) &&
                        !LocalFileUtils.isAndroidResource(background.resourcePath)
                    ) {
                        LocalFileUtils.toFileUri(background.resourcePath)
                    } else {
                        background.directUrl
                    }
                GlideImage(
                    model = imageModel,
                    contentDescription = "Background Image",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    loading = placeholder(R.raw.default_background_image),
                    failure = placeholder(R.raw.default_background_image)
                )
            }
        }
    } ?: run {
        Image(
            painter = painterResource(id = R.raw.default_background_image),
            contentDescription = "Default Background",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
    }
}
