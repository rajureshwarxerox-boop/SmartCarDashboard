package com.mangesh.smartcardashboard

import android.content.ComponentName
import android.content.Intent
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.media.session.MediaController
import android.media.session.MediaSession
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState

class MediaSessionListener : NotificationListenerService() {

    private val callbacks =
        mutableMapOf<MediaSession.Token, Pair<MediaController, MediaController.Callback>>()

    private fun sessions(): List<MediaController> {
        return try {
            getSystemService(MediaSessionManager::class.java)
                .getActiveSessions(
                    ComponentName(this, MediaSessionListener::class.java)
                )
        } catch (_: Exception) {
            emptyList()
        }
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        refreshSessions()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        refreshSessions()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        refreshSessions()
    }

    private fun refreshSessions() {

        val currentSessions = sessions()
        val currentTokens = currentSessions.map { it.sessionToken }.toSet()

        // Remove inactive sessions
        callbacks.keys.toList().forEach { token ->
            if (token !in currentTokens) {
                callbacks.remove(token)?.let { (controller, callback) ->
                    controller.unregisterCallback(callback)
                }
            }
        }

        // Register new sessions
        currentSessions.forEach { controller ->

            val token = controller.sessionToken

            if (!callbacks.containsKey(token)) {

                val callback = object : MediaController.Callback() {

                    override fun onMetadataChanged(
                        metadata: android.media.MediaMetadata?
                    ) {
                        publish(controller)
                    }

                    override fun onPlaybackStateChanged(
                        state: PlaybackState?
                    ) {
                        publish(controller)
                    }
                }

                callbacks[token] = controller to callback
                controller.registerCallback(callback)
            }
        }

        val active = currentSessions.firstOrNull {
            it.playbackState?.state == PlaybackState.STATE_PLAYING
        }

        when {
            active != null -> publish(active)
            currentSessions.isNotEmpty() -> publish(currentSessions.first())
            else -> publishEmpty()
        }
    }

    private fun publish(controller: MediaController) {

        val metadata = controller.metadata

        val intent = Intent(ACTION_UPDATE)
            .setPackage(packageName)
            .putExtra(
                "title",
                metadata?.getString(
                    android.media.MediaMetadata.METADATA_KEY_TITLE
                ) ?: "No song playing"
            )
            .putExtra(
                "artist",
                metadata?.getString(
                    android.media.MediaMetadata.METADATA_KEY_ARTIST
                ) ?: controller.packageName
            )
            .putExtra("package", controller.packageName)
            .putExtra(
                "playing",
                controller.playbackState?.state ==
                    PlaybackState.STATE_PLAYING
            )
            .putExtra(
                "duration",
                metadata?.getLong(
                    android.media.MediaMetadata.METADATA_KEY_DURATION
                ) ?: 0L
            )

        sendBroadcast(intent)
    }

    private fun publishEmpty() {

        sendBroadcast(
            Intent(ACTION_UPDATE)
                .setPackage(packageName)
                .putExtra("title", "No music playing")
                .putExtra("artist", "Start your music app")
                .putExtra("playing", false)
        )
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        val current = sessions()

        val controller = current.firstOrNull {
            it.playbackState?.state == PlaybackState.STATE_PLAYING
        } ?: current.firstOrNull()

        controller?.let {

            when (intent?.action) {

                ACTION_PLAY_PAUSE -> {
                    if (it.playbackState?.state ==
                        PlaybackState.STATE_PLAYING
                    ) {
                        it.transportControls.pause()
                    } else {
                        it.transportControls.play()
                    }
                }

                ACTION_NEXT -> {
                    it.transportControls.skipToNext()
                }

                ACTION_PREVIOUS -> {
                    it.transportControls.skipToPrevious()
                }
            }

            publish(it)
        }

        return START_NOT_STICKY
    }

    private fun clearCallbacks() {

        callbacks.values.forEach { (controller, callback) ->
            controller.unregisterCallback(callback)
        }

        callbacks.clear()
    }

    override fun onListenerDisconnected() {
        clearCallbacks()
        super.onListenerDisconnected()
    }

    override fun onDestroy() {
        clearCallbacks()
        super.onDestroy()
    }

    companion object {

        const val ACTION_UPDATE =
            "com.mangesh.smartcardashboard.MEDIA_UPDATE"

        const val ACTION_PLAY_PAUSE =
            "com.mangesh.smartcardashboard.PLAY_PAUSE"

        const val ACTION_NEXT =
            "com.mangesh.smartcardashboard.NEXT"

        const val ACTION_PREVIOUS =
            "com.mangesh.smartcardashboard.PREVIOUS"
    }
}
