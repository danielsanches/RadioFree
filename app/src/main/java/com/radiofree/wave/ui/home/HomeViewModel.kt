package com.radiofree.wave.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.radiofree.wave.data.repository.LibraryRepository
import com.radiofree.wave.domain.model.LibraryStation
import com.radiofree.wave.playback.PlayerController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(
    private val libraryRepository: LibraryRepository,
    private val playerController: PlayerController,
) : ViewModel() {
    private val isSyncing = MutableStateFlow(false)
    private val errorMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<HomeUiState> = combine(
        libraryRepository.observeAll(),
        playerController.state,
        isSyncing,
        errorMessage,
    ) { stations, playback, syncing, error ->
        HomeUiState(
            isLoading = false,
            isSyncing = syncing,
            stations = stations,
            playingStationUuid = playback.currentStation?.stationUuid,
            errorMessage = error,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = HomeUiState(isLoading = true),
    )

    fun playStation(station: LibraryStation) {
        playerController.play(station.metadata)
    }

    fun removeStation(uuid: String) {
        viewModelScope.launch {
            runCatching {
                libraryRepository.deleteStation(uuid)
            }.onSuccess {
                val activeUuid = playerController.state.value.currentStation?.stationUuid
                if (activeUuid != null && activeUuid.equals(uuid, ignoreCase = true)) {
                    playerController.stopAndClear()
                }
            }.onFailure { err ->
                errorMessage.value = err.message ?: "Não foi possível remover a estação."
            }
        }
    }

    fun syncLibrary() {
        if (isSyncing.value) return
        viewModelScope.launch {
            isSyncing.value = true
            errorMessage.value = null
            libraryRepository.syncFromRadioBrowser()
                .onFailure { err ->
                    errorMessage.value = err.message ?: "Não foi possível sincronizar a biblioteca."
                }
            isSyncing.value = false
        }
    }

    fun dismissError() {
        errorMessage.value = null
    }
}
