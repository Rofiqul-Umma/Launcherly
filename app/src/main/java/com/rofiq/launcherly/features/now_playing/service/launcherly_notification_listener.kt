package com.rofiq.launcherly.features.now_playing.service

import android.service.notification.NotificationListenerService

/**
 * Required system binding for [android.media.session.MediaSessionManager.getActiveSessions]
 * so Launcherly can display active background music playback and media controls.
 */
class LauncherlyNotificationListenerService : NotificationListenerService()
