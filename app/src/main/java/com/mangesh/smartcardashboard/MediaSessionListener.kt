package com.mangesh.smartcardashboard

import android.content.ComponentName
import android.content.Intent
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState

class MediaSessionListener : NotificationListenerService() {
    private val callbacks = mutableMapOf<MediaController, MediaController.Callback>()
    private fun sessions(): List<MediaController> = try {
        getSystemService(MediaSessionManager::class.java).getActiveSessions(ComponentName(this, MediaSessionListener::class.java))
    } catch (_: Exception) { emptyList() }

    override fun onListenerConnected() { refreshSessions() }
    override fun onNotificationPosted(sbn: StatusBarNotification?) { refreshSessions() }
    override fun onNotificationRemoved(sbn: StatusBarNotification?) { refreshSessions() }

    private fun refreshSessions() {
        val currentSessions = sessions()
        currentSessions.forEach { controller ->
            if (!callbacks.containsKey(controller)) {
                val cb = object : MediaController.Callback() {
                    override fun onMetadataChanged(metadata: android.media.MediaMetadata?) { publish(controller) }
                    override fun onPlaybackStateChanged(state: PlaybackState?) { publish(controller) }
                }
                callbacks[controller] = cb
                controller.registerCallback(cb)
            }
        }
        currentSessions.firstOrNull { it.playbackState?.state == PlaybackState.STATE_PLAYING }
            ?.let { publish(it) } ?: currentSessions.firstOrNull()?.let { publish(it) } ?: publishEmpty()
    }

    private fun publish(c: MediaController) {
        val m = c.metadata
        val i = Intent(ACTION_UPDATE).setPackage(packageName)
            .putExtra("title", m?.getString(android.media.MediaMetadata.METADATA_KEY_TITLE) ?: "No song playing")
            .putExtra("artist", m?.getString(android.media.MediaMetadata.METADATA_KEY_ARTIST) ?: c.packageName)
            .putExtra("package", c.packageName)
            .putExtra("playing", c.playbackState?.state == PlaybackState.STATE_PLAYING)
            .putExtra("duration", m?.getLong(android.media.MediaMetadata.METADATA_KEY_DURATION) ?: 0L)
        sendBroadcast(i)
    }

    private fun publishEmpty() = sendBroadcast(Intent(ACTION_UPDATE).setPackage(packageName).putExtra("title", "No music playing").putExtra("artist", "Start Spotify or your music app").putExtra("playing", false))

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val current = sessions()
        val c = current.firstOrNull { it.playbackState?.state == PlaybackState.STATE_PLAYING } ?: current.firstOrNull()
        when (intent?.action) {
            ACTION_PLAY_PAUSE -> c?.transportControls?.let { if (c.playbackState?.state == PlaybackState.STATE_PLAYING) it.pause() else it.play() }
            ACTION_NEXT -> c?.transportControls?.skipToNext()
            ACTION_PREVIOUS -> c?.transportControls?.skipToPrevious()
        }
        c?.let { publish(it) }
        return START_NOT_STICKY
    }

    companion object {
        const val ACTION_UPDATE = "com.mangesh.smartcardashboard.MEDIA_UPDATE"
        const val ACTION_PLAY_PAUSE = "com.mangesh.smartcardashboard.PLAY_PAUSE"
        const val ACTION_NEXT = "com.mangesh.smartcardashboard.NEXT"
        const val ACTION_PREVIOUS = "com.mangesh.smartcardashboard.PREVIOUS"
    }
}
