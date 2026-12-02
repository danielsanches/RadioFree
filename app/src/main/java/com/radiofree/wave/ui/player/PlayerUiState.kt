package com.radiofree.wave.ui.player

import com.radiofree.wave.domain.model.PlaybackStatus
import com.radiofree.wave.domain.model.Station

data class PlayerUiState(
    val currentStation: Station? = null,
    val status: PlaybackStatus = PlaybackStatus.IDLE,
    val errorMessage: String? = null,
    val trackHistory: List<String> = emptyList(),
    val isSheetOpen: Boolean = false,
    val isTrackHistoryExpanded: Boolean = false,
)
