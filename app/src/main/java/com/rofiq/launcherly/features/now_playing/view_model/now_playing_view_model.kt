package com.rofiq.launcherly.features.now_playing.view_model

import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import androidx.lifecycle.ViewModel
import com.rofiq.launcherly.features.now_playing.model.NowPlayingState
import com.rofiq.launcherly.features.now_playing.service.NowPlayingService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class NowPlayingViewModel @Inject constructor(
    private val service: NowPlayingService,
) : ViewModel() {

    private val _state = MutableStateFlow(service.readCurrentState())
    val state: StateFlow<NowPlayingState> = _state.asStateFlow()

    private var sessionsListener: MediaSessionManager.OnActiveSessionsChangedListener? = null
    private var observedController: MediaController? = null

    private val controllerCallback = object : MediaController.Callback() {
        override fun onPlaybackStateChanged(state: PlaybackState?) {
            refresh()
        }

        override fun onMetadataChanged(metadata: MediaMetadata?) {
            refresh()
        }

        override fun onSessionDestroyed() {
            refresh()
        }
    }

    init {
        ensureRegistered()
    }

    fun refresh() {
        ensureRegistered()
        _state.value = service.readCurrentState()
        rebindPrimaryController(service.getActiveControllers().firstOrNull())
    }

    private fun ensureRegistered() {
        if (sessionsListener == null && service.hasNotificationListenerPermission()) {
            sessionsListener = service.registerSessionsListener { controllers ->
                rebindPrimaryController(controllers.firstOrNull())
                _state.value = service.readCurrentState()
            }
            rebindPrimaryController(service.getActiveControllers().firstOrNull())
        }
    }

    private fun rebindPrimaryController(next: MediaController?) {
        if (observedController === next) return
        observedController?.let { runCatching { it.unregisterCallback(controllerCallback) } }
        observedController = next
        next?.let { runCatching { it.registerCallback(controllerCallback) } }
    }

    fun togglePlayPause() {
        service.togglePlayPause()
        refresh()
    }

    fun skipNext() {
        service.skipNext()
        refresh()
    }

    fun skipPrevious() {
        service.skipPrevious()
        refresh()
    }

    override fun onCleared() {
        rebindPrimaryController(null)
        service.unregisterSessionsListener(sessionsListener)
        sessionsListener = null
        super.onCleared()
    }
}
