package com.radiofree.wave.testutil

import com.radiofree.wave.domain.model.PlaybackState
import com.radiofree.wave.domain.model.PlaybackStatus
import com.radiofree.wave.domain.model.Station
import com.radiofree.wave.playback.PlayerController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class FakePlayerController : PlayerController {
    private val _state = MutableStateFlow(PlaybackState())
    override val state: StateFlow<PlaybackState> = _state.asStateFlow()

    var playCalls: Int = 0
        private set
    var stopAndClearCalls: Int = 0
        private set
    var toggleCalls: Int = 0
        private set
    var retryCalls: Int = 0
        private set

    override fun play(station: Station) {
        playCalls++
        _state.value = PlaybackState(
            currentStation = station,
            status = PlaybackStatus.PLAYING,
            errorMessage = null,
            trackHistory = emptyList(),
        )
    }

    override fun togglePlayPause() {
        toggleCalls++
        _state.update { current ->
            val next = if (current.status == PlaybackStatus.PLAYING) {
                PlaybackStatus.PAUSED
            } else {
                PlaybackStatus.PLAYING
            }
            current.copy(status = next)
        }
    }

    override fun stopAndClear() {
        stopAndClearCalls++
        _state.value = PlaybackState()
    }

    override fun retry() {
        retryCalls++
        val station = _state.value.currentStation ?: return
        play(station)
    }

    override fun release() = Unit

    fun emitState(state: PlaybackState) {
        _state.value = state
    }
}
