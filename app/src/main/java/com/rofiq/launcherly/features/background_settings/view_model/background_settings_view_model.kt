package com.rofiq.launcherly.features.background_settings.view_model

import android.content.Context
import android.net.Uri
import androidx.annotation.OptIn
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.Log
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import com.rofiq.launcherly.features.background_settings.model.AmbienceSettings
import com.rofiq.launcherly.features.background_settings.model.BackgroundSetting
import com.rofiq.launcherly.features.background_settings.model.BackgroundSourceType
import com.rofiq.launcherly.features.background_settings.model.BackgroundType
import com.rofiq.launcherly.features.background_settings.model.WallpaperRotationInterval
import com.rofiq.launcherly.features.background_settings.model.pickNextRotatedBackground
import com.rofiq.launcherly.features.background_settings.service.BackgroundSettingsService
import com.rofiq.launcherly.features.background_settings.utils.LocalFileUtils
import com.rofiq.launcherly.utils.GoogleDriveUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class BackgroundSettingsViewModel @Inject constructor(
    private val backgroundSettingsService: BackgroundSettingsService,
) : ViewModel() {

    private val _backgroundSettingsState =
        MutableStateFlow<BackgroundSettingsState>(BackgroundSettingsInitial)
    val backgroundSettingsState: StateFlow<BackgroundSettingsState> =
        _backgroundSettingsState.asStateFlow()

    private val _mediaStoreState = MutableStateFlow<MediaStoreState>(MediaStoreIdle)
    val mediaStoreState: StateFlow<MediaStoreState> = _mediaStoreState.asStateFlow()

    private val _exoPlayer = MutableStateFlow<ExoPlayer?>(null)
    val exoPlayer: StateFlow<ExoPlayer?> = _exoPlayer.asStateFlow()

    private val _videoPlaybackError = MutableStateFlow(false)
    val videoPlaybackError: StateFlow<Boolean> = _videoPlaybackError.asStateFlow()

    private val _videoFrameRendered = MutableStateFlow(false)
    val videoFrameRendered: StateFlow<Boolean> = _videoFrameRendered.asStateFlow()

    private val _ambienceSettings = MutableStateFlow(backgroundSettingsService.getAmbienceSettings())
    val ambienceSettings: StateFlow<AmbienceSettings> = _ambienceSettings.asStateFlow()

    private var currentPlayerUrl: String? = null
    private var appContext: Context? = null
    private var rotationJob: Job? = null

    init {
        viewModelScope.launch {
            loadBackgroundSettings()
        }
        restartRotationTicker()
    }

    fun cycleRotationInterval() {
        val next = _ambienceSettings.value.copy(
            rotationInterval = _ambienceSettings.value.rotationInterval.next()
        )
        backgroundSettingsService.saveAmbienceSettings(next)
        _ambienceSettings.value = next
        restartRotationTicker()
    }

    fun cycleNightDimmingMode() {
        val next = _ambienceSettings.value.copy(
            nightDimmingMode = _ambienceSettings.value.nightDimmingMode.next()
        )
        backgroundSettingsService.saveAmbienceSettings(next)
        _ambienceSettings.value = next
    }

    fun reloadAmbienceSettings() {
        _ambienceSettings.value = backgroundSettingsService.getAmbienceSettings()
        restartRotationTicker()
    }

    private fun restartRotationTicker() {
        rotationJob?.cancel()
        val interval = _ambienceSettings.value.rotationInterval
        if (interval == WallpaperRotationInterval.OFF) return
        rotationJob = viewModelScope.launch {
            while (true) {
                delay(interval.minutes * 60_000L)
                val loaded = _backgroundSettingsState.value as? BackgroundSettingsLoaded ?: continue
                val nextBg = pickNextRotatedBackground(
                    current = loaded.currentBackground,
                    pool = loaded.availableBackgrounds
                ) ?: continue
                val ctx = appContext
                if (ctx != null) {
                    setBackground(nextBg, ctx)
                } else {
                    backgroundSettingsService.setBackground(nextBg)
                    _backgroundSettingsState.value = loaded.copy(currentBackground = nextBg)
                }
            }
        }
    }

    fun reloadBackgroundSettings() {
        viewModelScope.launch {
            loadBackgroundSettings()
        }
    }

    private suspend fun loadBackgroundSettings() {
        try {
            if (_backgroundSettingsState.value !is BackgroundSettingsLoaded) {
                _backgroundSettingsState.value = BackgroundSettingsLoading
            }

            val availableBackgrounds = backgroundSettingsService.getAvailableBackgrounds()
            val currentBackground = backgroundSettingsService.getCurrentBackground()

            _backgroundSettingsState.value = BackgroundSettingsLoaded(
                availableBackgrounds = availableBackgrounds,
                currentBackground = currentBackground
            )

            // Initialize player for video background if needed
            if (currentBackground.type == BackgroundType.VIDEO) {
                val videoUrl =
                    if (currentBackground.sourceType == BackgroundSourceType.URL) {
                        GoogleDriveUtils.convertSharingUrlToDownloadUrl(currentBackground.resourcePath)
                    } else {
                        currentBackground.resourcePath
                    }
                if (videoUrl.isNotBlank() && appContext != null) {
                    initializePlayer(appContext!!, videoUrl)
                }
            } else {
                releasePlayer()
            }
        } catch (e: Exception) {
            _backgroundSettingsState.value =
                BackgroundSettingsError(e.message ?: "Error loading background settings")
        }
    }

    fun setBackground(backgroundSetting: BackgroundSetting, context: Context) {
        viewModelScope.launch {
            try {
                backgroundSettingsService.setBackground(backgroundSetting)

                // Update the state with the new background
                val availableBackgrounds =
                    (_backgroundSettingsState.value as? BackgroundSettingsLoaded)?.availableBackgrounds
                        ?: backgroundSettingsService.getAvailableBackgrounds()
                _backgroundSettingsState.value = BackgroundSettingsLoaded(
                    availableBackgrounds = availableBackgrounds,
                    currentBackground = backgroundSetting
                )

                // Handle player initialization/switching based on new background type
                if (backgroundSetting.type == BackgroundType.VIDEO) {
                    val videoUrl =
                        if (backgroundSetting.sourceType == BackgroundSourceType.URL) {
                            GoogleDriveUtils.convertSharingUrlToDownloadUrl(backgroundSetting.resourcePath)
                        } else {
                            backgroundSetting.resourcePath
                        }
                    initializePlayer(context.applicationContext, videoUrl)
                } else {
                    // Release hardware video decoder when switching to an image background
                    releasePlayer()
                }
            } catch (e: Exception) {
                _backgroundSettingsState.value =
                    BackgroundSettingsError(e.message ?: "Error setting background")
            }
        }
    }

    /**
     * Sets a local file as the background
     */
    fun setLocalBackground(
        context: Context,
        uri: Uri,
        type: BackgroundType,
        callback: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val success = backgroundSettingsService.setLocalBackground(context, uri, type)
                if (success) {
                    loadBackgroundSettings()
                }
                callback(success)
            } catch (_: Exception) {
                callback(false)
            }
        }
    }

    @OptIn(UnstableApi::class)
    fun initializePlayer(context: Context, videoUrl: String) {
        // Store application context for later use
        if (appContext == null) {
            appContext = context.applicationContext
        }

        // If player already exists and is for the same URL and not released, just resume it
        if (_exoPlayer.value != null && currentPlayerUrl == videoUrl && !_exoPlayer.value!!.isReleased) {
            _videoPlaybackError.value = false
            _exoPlayer.value?.playWhenReady = true
            return
        }

        // If we're switching to a different video URL or the player is released, we need a new player
        if (_exoPlayer.value != null && (currentPlayerUrl != videoUrl || _exoPlayer.value!!.isReleased)) {
            _exoPlayer.value?.let {
                if (!it.isReleased) {
                    it.release()
                }
            }
            _exoPlayer.value = null
        }

        // Create new player only if needed
        if (_exoPlayer.value == null) {
            currentPlayerUrl = videoUrl
            _videoPlaybackError.value = false
            _videoFrameRendered.value = false
            val mediaUri = if (LocalFileUtils.isLocalFile(videoUrl) && !LocalFileUtils.isAndroidResource(videoUrl)) {
                LocalFileUtils.toFileUri(videoUrl)
            } else {
                videoUrl.toUri()
            }
            // A looping wallpaper only needs a tiny buffer; the default load control
            // reserves up to ~50s of decoded video, which can OOM on high-bitrate clips.
            val loadControl = DefaultLoadControl.Builder()
                .setBufferDurationsMs(
                    5_000,
                    10_000,
                    DefaultLoadControl.DEFAULT_BUFFER_FOR_PLAYBACK_MS,
                    DefaultLoadControl.DEFAULT_BUFFER_FOR_PLAYBACK_AFTER_REBUFFER_MS
                )
                .build()
            val trackSelector = DefaultTrackSelector(context.applicationContext).apply {
                setParameters(
                    buildUponParameters()
                        .setMaxVideoSize(1920, 1080)
                        .setMaxVideoFrameRate(60)
                        .setTrackTypeDisabled(androidx.media3.common.C.TRACK_TYPE_AUDIO, true)
                        .setTrackTypeDisabled(androidx.media3.common.C.TRACK_TYPE_TEXT, true)
                )
            }
            val player = ExoPlayer.Builder(context.applicationContext)
                .setTrackSelector(trackSelector)
                .setLoadControl(loadControl)
                .build().apply {
                    val mediaItem = MediaItem.fromUri(mediaUri)
                    setMediaItem(mediaItem)
                    repeatMode = Player.REPEAT_MODE_ONE
                    videoScalingMode =
                        androidx.media3.common.C.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING
                    playWhenReady = true
                    addListener(object : Player.Listener {
                        override fun onRenderedFirstFrame() {
                            _videoFrameRendered.value = true
                        }

                        override fun onPlayerError(error: PlaybackException) {
                            Log.e("BackgroundVM_ExoPlayer", "Player error: ${error.message}", error)
                            currentPlayerUrl = null
                            _videoFrameRendered.value = false
                            _videoPlaybackError.value = true
                        }

                        override fun onPlaybackStateChanged(playbackState: Int) {
                            if (playbackState == Player.STATE_READY) {
                                _videoPlaybackError.value = false
                                Log.d(
                                    "BackgroundVM_ExoPlayer",
                                    "Player is ready and will play when ready."
                                )
                            }
                        }
                    })
                    prepare()
                }
            _exoPlayer.value = player
            mutePlayer()
        }
    }

    fun mutePlayer() {
        _exoPlayer.value?.let {
            it.volume = 0f
        }
    }

    @OptIn(UnstableApi::class)
    fun releasePlayer() {
        _exoPlayer.value?.let {
            if (!it.isReleased) {
                it.release()
            }
        }
        _exoPlayer.value = null
        currentPlayerUrl = null
        _videoPlaybackError.value = false
        _videoFrameRendered.value = false
    }

    fun onVideoSurfaceDetached() {
        _videoFrameRendered.value = false
    }

    @OptIn(UnstableApi::class)
    fun playPlayer() {
        _exoPlayer.value?.let {
            if (!it.isReleased) {
                it.playWhenReady = true
            }
        }
    }

    @OptIn(UnstableApi::class)
    fun pausePlayer() {
        _exoPlayer.value?.let {
            if (!it.isReleased) {
                it.playWhenReady = false
            }
        }
    }

    fun loadMediaFromMediaStore() {
        viewModelScope.launch {
            _mediaStoreState.value = MediaStoreLoading
            runCatching {
                backgroundSettingsService.fetchFileFromMediaStore()
            }.onSuccess {
                _mediaStoreState.value =
                    if (it.isEmpty()) MediaStoreEmpty else MediaStoreSuccess(it)
            }.onFailure {
                _mediaStoreState.value =
                    MediaStoreError(it.message ?: "Error fetching file from MediaStore")
            }
        }
    }

    override fun onCleared() {
        rotationJob?.cancel()
        super.onCleared()
        releasePlayer()
    }
}