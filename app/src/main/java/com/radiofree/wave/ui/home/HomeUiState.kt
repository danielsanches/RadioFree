package com.radiofree.wave.ui.home

import com.radiofree.wave.domain.model.LibraryStation

data class HomeUiState(
    val isLoading: Boolean = true,
    val isSyncing: Boolean = false,
    val stations: List<LibraryStation> = emptyList(),
    val playingStationUuid: String? = null,
    val errorMessage: String? = null,
)
