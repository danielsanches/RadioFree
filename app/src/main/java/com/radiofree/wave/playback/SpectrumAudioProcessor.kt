package com.radiofree.wave.playback

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.AudioProcessor.AudioFormat
import androidx.media3.common.audio.BaseAudioProcessor
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.DefaultAudioSink
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * AudioProcessor "pass-through" que analisa o PCM decodificado (FFT) e publica
 * as bandas do espectro em AudioSpectrumBus, sem alterar o áudio reproduzido.
 */
@OptIn(UnstableApi::class)
class SpectrumAudioProcessor : BaseAudioProcessor() {

    private var sampleRate = 44100
    private var channelCount = 2
    private var encoding = C.ENCODING_INVALID

    private val fftSize = 1024
    private val window = FloatArray(fftSize)
    private val hann = FloatArray(fftSize) { i ->
        0.5f - 0.5f * cos(2.0 * PI * i / (fftSize - 1)).toFloat()
    }
    private val re = FloatArray(fftSize)
    private val im = FloatArray(fftSize)
    private val smooth = FloatArray(AudioSpectrumBus.BAND_COUNT)
    private val bandStart = IntArray(AudioSpectrumBus.BAND_COUNT)
    private val bandEnd = IntArray(AudioSpectrumBus.BAND_COUNT)
    private var windowPos = 0
    private var lastPublishNs = 0L

    override fun onConfigure(inputAudioFormat: AudioFormat): AudioFormat {
        sampleRate = inputAudioFormat.sampleRate
        channelCount = inputAudioFormat.channelCount
        encoding = inputAudioFormat.encoding
        computeBandRanges()
        return inputAudioFormat
    }

    override fun onFlush() {
        windowPos = 0
        smooth.fill(0f)
    }

    override fun onReset() {
        windowPos = 0
        smooth.fill(0f)
        lastPublishNs = 0L
        AudioSpectrumBus.clear()
    }

    override fun queueInput(inputBuffer: ByteBuffer) {
        val remaining = inputBuffer.remaining()
        if (remaining == 0) return

        val bytesPerSample = when (encoding) {
            C.ENCODING_PCM_16BIT -> 2
            C.ENCODING_PCM_FLOAT -> 4
            else -> 0
        }
        if (bytesPerSample > 0 && channelCount > 0) {
            val dup = inputBuffer.duplicate().order(ByteOrder.nativeOrder())
            val frameBytes = bytesPerSample * channelCount
            val frames = dup.remaining() / frameBytes
            for (f in 0 until frames) {
                var sum = 0f
                for (ch in 0 until channelCount) {
                    sum += if (bytesPerSample == 2) {
                        dup.short.toFloat() / 32768f
                    } else {
                        dup.float
                    }
                }
                pushSample(sum / channelCount)
            }
        }

        val output = replaceOutputBuffer(remaining)
        output.put(inputBuffer)
        output.flip()
    }

    private fun pushSample(sample: Float) {
        window[windowPos++] = sample
        if (windowPos == fftSize) {
            windowPos = 0
            analyzeWindow()
        }
    }

    private fun computeBandRanges() {
        val nyquist = sampleRate / 2f
        val maxFreq = minOf(14000f, nyquist - 100f).coerceAtLeast(200f)
        val minFreq = 45f.coerceAtMost(maxFreq / 2f)
        val logRange = ln(maxFreq / minFreq)
        for (b in 0 until AudioSpectrumBus.BAND_COUNT) {
            val f0 = minFreq * exp(logRange * b / AudioSpectrumBus.BAND_COUNT)
            val f1 = minFreq * exp(logRange * (b + 1) / AudioSpectrumBus.BAND_COUNT)
            val startBin = (f0 * fftSize / sampleRate).roundToInt().coerceIn(1, fftSize / 2 - 1)
            val endBin = (f1 * fftSize / sampleRate).roundToInt().coerceIn(startBin, fftSize / 2 - 1)
            bandStart[b] = startBin
            bandEnd[b] = endBin
        }
    }

    private fun analyzeWindow() {
        for (i in 0 until fftSize) {
            re[i] = window[i] * hann[i]
            im[i] = 0f
        }
        fft(re, im)

        val normalization = 4f / fftSize
        for (b in 0 until AudioSpectrumBus.BAND_COUNT) {
            var peak = 0f
            for (k in bandStart[b]..bandEnd[b]) {
                val magnitude = sqrt(re[k] * re[k] + im[k] * im[k])
                if (magnitude > peak) peak = magnitude
            }
            val amplitude = peak * normalization
            val db = 20f * log10(amplitude + 1e-5f)
            val target = ((db + 60f) / 60f).coerceIn(0f, 1f).pow(1.35f)
            val previous = smooth[b]
            smooth[b] = if (target > previous) target else previous * 0.82f
        }

        val now = System.nanoTime()
        if (now - lastPublishNs >= PUBLISH_INTERVAL_NS) {
            lastPublishNs = now
            AudioSpectrumBus.publish(smooth.copyOf())
        }
    }

    private fun fft(re: FloatArray, im: FloatArray) {
        val n = re.size
        var j = 0
        for (i in 1 until n) {
            var bit = n shr 1
            while ((j and bit) != 0) {
                j = j xor bit
                bit = bit shr 1
            }
            j = j xor bit
            if (i < j) {
                val tr = re[i]; re[i] = re[j]; re[j] = tr
                val ti = im[i]; im[i] = im[j]; im[j] = ti
            }
        }

        var len = 2
        while (len <= n) {
            val angle = -2.0 * PI / len
            val wRe = cos(angle).toFloat()
            val wIm = sin(angle).toFloat()
            var i = 0
            while (i < n) {
                var curRe = 1f
                var curIm = 0f
                val half = len / 2
                for (k in 0 until half) {
                    val uRe = re[i + k]
                    val uIm = im[i + k]
                    val vRe = re[i + k + half] * curRe - im[i + k + half] * curIm
                    val vIm = re[i + k + half] * curIm + im[i + k + half] * curRe
                    re[i + k] = uRe + vRe
                    im[i + k] = uIm + vIm
                    re[i + k + half] = uRe - vRe
                    im[i + k + half] = uIm - vIm
                    val nextRe = curRe * wRe - curIm * wIm
                    curIm = curRe * wIm + curIm * wRe
                    curRe = nextRe
                }
                i += len
            }
            len = len shl 1
        }
    }

    private companion object {
        const val PUBLISH_INTERVAL_NS = 45_000_000L
    }
}

/**
 * RenderersFactory que injeta o SpectrumAudioProcessor no AudioSink do ExoPlayer.
 */
@OptIn(UnstableApi::class)
class SpectrumRenderersFactory(
    context: Context,
    private val spectrumProcessor: SpectrumAudioProcessor,
) : DefaultRenderersFactory(context) {

    override fun buildAudioSink(
        context: Context,
        enableFloatOutput: Boolean,
        enableAudioTrackPlaybackParams: Boolean,
    ): AudioSink {
        return DefaultAudioSink.Builder(context)
            .setAudioProcessors(arrayOf<AudioProcessor>(spectrumProcessor))
            .setEnableFloatOutput(enableFloatOutput)
            .setEnableAudioTrackPlaybackParams(enableAudioTrackPlaybackParams)
            .build()
    }
}
