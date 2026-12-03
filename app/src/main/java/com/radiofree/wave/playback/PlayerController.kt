package com.radiofree.wave.playback

import android.content.ComponentName
import android.content.Context
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.radiofree.wave.domain.model.PlaybackState
import com.radiofree.wave.domain.model.PlaybackStatus
import com.radiofree.wave.domain.model.Station
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Contrato da camada Model para controle da reprodução de áudio.
 * Consumido exclusivamente por ViewModels.
 */
interface PlayerController {
    val state: StateFlow<PlaybackState>

    fun connectIfNeeded() = Unit

    fun play(station: Station)

    fun togglePlayPause()

    fun stopAndClear()

    fun retry()

    fun release()
}

/**
 * Implementação baseada em MediaController conectada ao RadioPlaybackService.
 */
class Media3PlayerController(
    private val appContext: Context,
) : PlayerController {
    private val _state = MutableStateFlow(PlaybackState())
    override val state: StateFlow<PlaybackState> = _state.asStateFlow()

    private val trackHistoryTracker = TrackHistoryTracker()

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var controller: MediaController? = null
    private var pendingAction: ((MediaController) -> Unit)? = null

    private val playerListener = object : Player.Listener {
        override fun onPlaybackStateChanged(playbackState: Int) {
            syncStatusFromPlayer()
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            syncStatusFromPlayer()
        }

        override fun onMediaMetadataChanged(mediaMetadata: MediaMetadata) {
            val stationName = _state.value.currentStation?.name
            val updatedTracks = trackHistoryTracker.recordTitle(
                rawTitle = mediaMetadata.title?.toString(),
                ignoreStationName = stationName,
            )
            _state.update { it.copy(trackHistory = updatedTracks) }
        }

        override fun onPlayerError(error: PlaybackException) {
            _state.update {
                it.copy(
                    status = PlaybackStatus.ERROR,
                    errorMessage = mapPlaybackErrorMessage(error.errorCode),
                )
            }
        }
    }

    override fun play(station: Station) {
        val streamUrl = station.preferredStreamUrl
        val resetTracks = trackHistoryTracker.resetForStation(station.stationUuid)

        if (streamUrl == null) {
            _state.value = PlaybackState(
                currentStation = station,
                status = PlaybackStatus.ERROR,
                errorMessage = "URL de áudio indisponível.",
                trackHistory = resetTracks,
            )
            return
        }

        _state.value = PlaybackState(
            currentStation = station,
            status = PlaybackStatus.BUFFERING,
            errorMessage = null,
            trackHistory = resetTracks,
        )

        val metadata = MediaMetadata.Builder()
            .setTitle(station.name)
            .setStation(station.name)
            .setArtist(station.name)
            .setSubtitle(station.country)
            .apply {
                station.favicon?.trim()?.takeIf { it.isNotEmpty() }?.let { rawUri ->
                    setArtworkUri(rawUri.toUri())
                }
            }
            .build()

        val mediaItem = MediaItem.Builder()
            .setMediaId(station.stationUuid)
            .setUri(streamUrl)
            .setMediaMetadata(metadata)
            .build()

        withController { mc ->
            mc.setMediaItem(mediaItem)
            mc.prepare()
            mc.play()
        }
    }

    override fun togglePlayPause() {
        val current = _state.value
        if (current.status == PlaybackStatus.ERROR && current.currentStation != null) {
            retry()
            return
        }

        withController { mc ->
            if (mc.isPlaying || mc.playWhenReady) {
                mc.pause()
            } else if (mc.mediaItemCount > 0) {
                mc.seekToDefaultPosition()
                mc.prepare()
                mc.play()
            } else {
                current.currentStation?.let(::play)
            }
        }
    }

    override fun stopAndClear() {
        pendingAction = null
        trackHistoryTracker.clear()
        _state.value = PlaybackState()

        controller?.let { mc ->
            mc.stop()
            mc.clearMediaItems()
        }
    }

    override fun retry() {
        val station = _state.value.currentStation ?: return
        play(station)
    }

    override fun release() {
        pendingAction = null
        controller?.removeListener(playerListener)
        controller = null
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controllerFuture = null
    }

    override fun connectIfNeeded() {
        if (controller != null || controllerFuture != null) return
        ensureControllerConnection()
    }

    private fun withController(action: (MediaController) -> Unit) {
        val existing = controller
        if (existing != null) {
            action(existing)
            return
        }

        pendingAction = action
        ensureControllerConnection()
    }

    private fun ensureControllerConnection() {
        if (controllerFuture != null) return

        val token = SessionToken(
            appContext,
            ComponentName(appContext, RadioPlaybackService::class.java),
        )
        val future = MediaController.Builder(appContext, token).buildAsync()
        controllerFuture = future

        future.addListener(
            {
                runCatching { future.get() }
                    .onSuccess { connected ->
                        controller = connected
                        connected.addListener(playerListener)
                        val pending = pendingAction
                        pendingAction = null
                        if (pending != null) {
                            pending(connected)
                        } else {
                            restoreActiveItemIfNeeded(connected)
                            syncStatusFromPlayer()
                        }
                    }
                    .onFailure {
                        controllerFuture = null
                        _state.update {
                            it.copy(
                                status = PlaybackStatus.ERROR,
                                errorMessage = "Não foi possível iniciar o serviço de áudio.",
                            )
                        }
                    }
            },
            ContextCompat.getMainExecutor(appContext),
        )
    }

    private fun restoreActiveItemIfNeeded(connected: MediaController) {
        if (_state.value.currentStation != null) return
        val item = connected.currentMediaItem ?: return
        val md = item.mediaMetadata
        val streamUrl = item.localConfiguration?.uri?.toString()
        val stationName = md.station?.toString()?.takeIf { it.isNotBlank() }
            ?: md.artist?.toString()?.takeIf { it.isNotBlank() }
            ?: md.title?.toString()?.takeIf { it.isNotBlank() }
            ?: return

        val restoredStation = Station(
            stationUuid = item.mediaId,
            name = stationName,
            url = streamUrl,
            urlResolved = streamUrl,
            favicon = md.artworkUri?.toString(),
            country = md.subtitle?.toString(),
        )
        val tracks = trackHistoryTracker.resetForStation(restoredStation.stationUuid)
        val currentTitle = md.title?.toString()
        val updatedTracks = if (!currentTitle.isNullOrBlank()) {
            trackHistoryTracker.recordTitle(currentTitle, ignoreStationName = restoredStation.name)
        } else {
            tracks
        }

        _state.value = PlaybackState(
            currentStation = restoredStation,
            status = PlaybackStatus.BUFFERING,
            trackHistory = updatedTracks,
        )
    }

    private fun syncStatusFromPlayer() {
        val mc = controller ?: return
        val current = _state.value
        if (current.currentStation == null) return

        val nextStatus = when {
            mc.playerError != null -> PlaybackStatus.ERROR
            mc.playbackState == Player.STATE_BUFFERING -> PlaybackStatus.BUFFERING
            mc.isPlaying -> PlaybackStatus.PLAYING
            mc.playbackState == Player.STATE_READY && !mc.playWhenReady -> PlaybackStatus.PAUSED
            mc.playbackState == Player.STATE_READY && mc.playWhenReady -> PlaybackStatus.BUFFERING
            mc.playbackState == Player.STATE_IDLE && current.status == PlaybackStatus.ERROR -> PlaybackStatus.ERROR
            mc.playbackState == Player.STATE_IDLE || mc.playbackState == Player.STATE_ENDED -> PlaybackStatus.PAUSED
            else -> current.status
        }

        _state.update {
            it.copy(
                status = nextStatus,
                errorMessage = if (nextStatus == PlaybackStatus.ERROR) it.errorMessage else null,
            )
        }
    }
}
