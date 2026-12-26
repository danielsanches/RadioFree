package com.radiofree.wave.playback

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Publica as bandas do espectro (0..1) do áudio decodificado em reprodução.
 * Alimentado pelo SpectrumAudioProcessor no pipeline do ExoPlayer.
 */
object AudioSpectrumBus {
    const val BAND_COUNT = 28

    private val _bands = MutableStateFlow(FloatArray(BAND_COUNT))

    val bands: StateFlow<FloatArray> = _bands.asStateFlow()

    internal fun publish(values: FloatArray) {
        _bands.value = values
    }

    fun clear() {
        _bands.value = FloatArray(BAND_COUNT)
    }
}
