package com.radiofree.wave.domain.model

enum class PlaybackStatus {
    IDLE,
    BUFFERING,
    PLAYING,
    PAUSED,
    ERROR,
}

/**
 * Estado de reprodução exposto pela camada Model (PlayerController) aos ViewModels.
 */
data class PlaybackState(
    val currentStation: Station? = null,
    val status: PlaybackStatus = PlaybackStatus.IDLE,
    val errorMessage: String? = null,
    val trackHistory: List<String> = emptyList(),
)
