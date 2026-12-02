package com.radiofree.wave.playback

import android.app.PendingIntent
import android.content.Intent
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Metadata
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.extractor.metadata.icy.IcyInfo
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.radiofree.wave.MainActivity

/**
 * Serviço foreground oficial Media3 para reprodução contínua, notificação de mídia e leitura ICY.
 */
@OptIn(UnstableApi::class)
class RadioPlaybackService : MediaSessionService() {
    private var player: ExoPlayer? = null
    private var mediaSession: MediaSession? = null

    override fun onCreate() {
        super.onCreate()

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()

        val exoPlayer = ExoPlayer.Builder(this)
            .setAudioAttributes(audioAttributes, true)
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_NETWORK)
            .build()

        exoPlayer.addListener(
            object : Player.Listener {
                override fun onMetadata(metadata: Metadata) {
                    for (i in 0 until metadata.length()) {
                        val entry = metadata[i]
                        if (entry is IcyInfo) {
                            val title = entry.title?.trim()
                            if (!title.isNullOrEmpty()) {
                                updateNotificationMetadata(exoPlayer, title)
                            }
                        }
                    }
                }
            },
        )

        val sessionActivityIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        player = exoPlayer
        mediaSession = MediaSession.Builder(this, exoPlayer)
            .setSessionActivity(sessionActivityIntent)
            .build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = mediaSession

    override fun onTaskRemoved(rootIntent: Intent?) {
        val currentPlayer = mediaSession?.player
        if (currentPlayer == null || !currentPlayer.playWhenReady || currentPlayer.mediaItemCount == 0) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        mediaSession?.run {
            player.release()
            release()
        }
        mediaSession = null
        player = null
        super.onDestroy()
    }

    private fun updateNotificationMetadata(exoPlayer: ExoPlayer, icyTitle: String) {
        val currentItem = exoPlayer.currentMediaItem ?: return
        val existing = currentItem.mediaMetadata
        val stationName = existing.station?.takeIf { it.isNotBlank() }
            ?: existing.artist?.takeIf { it.isNotBlank() }
            ?: existing.title?.toString()

        if (existing.title?.toString() == icyTitle) return

        val updatedMetadata = existing.buildUpon()
            .setTitle(icyTitle)
            .setArtist(stationName)
            .build()

        val updatedItem = currentItem.buildUpon()
            .setMediaMetadata(updatedMetadata)
            .build()

        // Atualiza o MediaItem atual preservando a reprodução para refletir a faixa na notificação/lockscreen.
        val index = exoPlayer.currentMediaItemIndex
        if (index in 0 until exoPlayer.mediaItemCount) {
            exoPlayer.replaceMediaItem(index, updatedItem)
        }
    }
}
