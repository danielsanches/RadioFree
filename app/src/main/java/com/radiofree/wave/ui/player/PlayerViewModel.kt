package com.radiofree.wave.ui.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.radiofree.wave.playback.PlayerController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PlayerViewModel(
    private val playerController: PlayerController,
) : ViewModel() {

    private data class UiOverlayState(
        val isSheetOpen: Boolean = false,
        val isTrackHistoryExpanded: Boolean = false,
    )

    private val overlay = MutableStateFlow(UiOverlayState())

    init {
        playerController.connectIfNeeded()
        viewModelScope.launch {
            playerController.state
                .map { it.currentStation?.stationUuid }
                .distinctUntilChanged()
                .collect { stationUuid ->
                    overlay.update { current ->
                        current.copy(
                            isSheetOpen = if (stationUuid == null) false else current.isSheetOpen,
                            isTrackHistoryExpanded = false,
                        )
                    }
                }
        }
    }

    val uiState: StateFlow<PlayerUiState> = combine(
        playerController.state,
        overlay,
    ) { playback, ui ->
        val hasStation = playback.currentStation != null
        PlayerUiState(
            currentStation = playback.currentStation,
            status = playback.status,
            errorMessage = playback.errorMessage,
            trackHistory = playback.trackHistory,
            isSheetOpen = hasStation && ui.isSheetOpen,
            isTrackHistoryExpanded = ui.isTrackHistoryExpanded,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = PlayerUiState(),
    )

    fun openSheet() {
        if (playerController.state.value.currentStation == null) return
        overlay.update { it.copy(isSheetOpen = true) }
    }

    fun closeSheet() {
        overlay.update { it.copy(isSheetOpen = false) }
    }

    fun toggleTrackHistoryExpanded() {
        overlay.update { it.copy(isTrackHistoryExpanded = !it.isTrackHistoryExpanded) }
    }

    fun togglePlayPause() {
        playerController.togglePlayPause()
    }

    fun stopAndClear() {
        overlay.value = UiOverlayState()
        playerController.stopAndClear()
    }

    fun retry() {
        playerController.retry()
    }
}
