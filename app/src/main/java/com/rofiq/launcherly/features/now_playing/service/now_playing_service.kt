package com.rofiq.launcherly.features.now_playing.service

import android.content.ComponentName
import android.content.Context
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.provider.Settings
import com.rofiq.launcherly.features.now_playing.model.NowPlayingState

/**
 * Queries active Android TV media sessions via [MediaSessionManager] and forwards
 * play/pause/skip transport actions to the primary active [MediaController].
 */
class NowPlayingService(private val context: Context) {

    private val mediaSessionManager: MediaSessionManager?
        get() = context.getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager

    private val listenerComponent: ComponentName
        get() = ComponentName(context, LauncherlyNotificationListenerService::class.java)

    fun hasNotificationListenerPermission(): Boolean {
        val enabled = Settings.Secure.getString(
            context.contentResolver,
            "enabled_notification_listeners"
        ) ?: return false
        return enabled.contains(listenerComponent.flattenToString()) ||
            enabled.contains(listenerComponent.flattenToShortString())
    }

    fun getActiveControllers(): List<MediaController> {
        if (!hasNotificationListenerPermission()) return emptyList()
        return runCatching {
            mediaSessionManager?.getActiveSessions(listenerComponent).orEmpty()
        }.getOrDefault(emptyList())
    }

    fun readCurrentState(): NowPlayingState {
        val hasPerm = hasNotificationListenerPermission()
        if (!hasPerm) return NowPlayingState(hasListenerPermission = false)

        val controllers = getActiveControllers()
        val primary = controllers.firstOrNull {
            it.playbackState?.state == PlaybackState.STATE_PLAYING
        } ?: controllers.firstOrNull {
            it.metadata?.getString(MediaMetadata.METADATA_KEY_TITLE)?.isNotBlank() == true
        } ?: return NowPlayingState(hasListenerPermission = true)

        val meta = primary.metadata
        val title = meta?.getString(MediaMetadata.METADATA_KEY_TITLE)?.trim().orEmpty()
        val artist = meta?.getString(MediaMetadata.METADATA_KEY_ARTIST)?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?: meta?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)?.trim().orEmpty()
        val appLabel = resolveAppLabel(primary.packageName)
        val isPlaying = primary.playbackState?.state == PlaybackState.STATE_PLAYING

        return NowPlayingState(
            hasListenerPermission = true,
            title = title,
            artist = artist,
            appLabel = appLabel,
            isPlaying = isPlaying
        )
    }

    fun registerSessionsListener(
        onSessionsChanged: (List<MediaController>) -> Unit,
    ): MediaSessionManager.OnActiveSessionsChangedListener? {
        if (!hasNotificationListenerPermission()) return null
        val manager = mediaSessionManager ?: return null
        val listener = MediaSessionManager.OnActiveSessionsChangedListener { list ->
            onSessionsChanged(list.orEmpty())
        }
        return runCatching {
            manager.addOnActiveSessionsChangedListener(listener, listenerComponent)
            listener
        }.getOrNull()
    }

    fun unregisterSessionsListener(
        listener: MediaSessionManager.OnActiveSessionsChangedListener?,
    ) {
        if (listener == null) return
        runCatching {
            mediaSessionManager?.removeOnActiveSessionsChangedListener(listener)
        }
    }

    fun togglePlayPause() {
        val controller = getActiveControllers().firstOrNull() ?: return
        val state = controller.playbackState?.state
        if (state == PlaybackState.STATE_PLAYING) {
            controller.transportControls.pause()
        } else {
            controller.transportControls.play()
        }
    }

    fun skipNext() {
        getActiveControllers().firstOrNull()?.transportControls?.skipToNext()
    }

    fun skipPrevious() {
        getActiveControllers().firstOrNull()?.transportControls?.skipToPrevious()
    }

    private fun resolveAppLabel(packageName: String): String {
        return runCatching {
            val pm = context.packageManager
            val info = pm.getApplicationInfo(packageName, 0)
            pm.getApplicationLabel(info).toString()
        }.getOrDefault(packageName)
    }
}
