package com.koining.cardpocket.data

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.Executors
import java.util.concurrent.Semaphore
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Lightweight zero-dependency procedural sound effects player for「接龙奇旅」.
 * Uses short PCM buffers synthesized on demand so APK size stays minimal and
 * no third-party audio assets are needed.
 */
enum class SolitaireSfx {
    DEAL,       // Crisp paper slide/brush
    STACK,      // Soft tactile card snap
    SHUFFLE,    // Brief swirling card riffle
    ITEM,       // Sparkly chime when applying a modifier/totem
    SELL,       // Bright coin ding on perk sell
    BUY,        // Pleasant double-note register chime
    SCORE,      // Rising arpeggio on hand submit
    CLEAR,      // Warm triumphant stage-clear chord
    ERROR       // Subtle muted thud when blocked/insufficient coins
}

internal class SolitaireSfxPlayer {
    private val sampleRate = 22050

    @Volatile
    var enabled: Boolean = true

    @Volatile
    private var released: Boolean = false

    private val cache = mutableMapOf<SolitaireSfx, ShortArray>()
    private val activeTrackSlots = Semaphore(6)
    private val executor = Executors.newFixedThreadPool(6) { r ->
        Thread(r, "SolitaireSfxPool").apply { isDaemon = true }
    }

    fun release() {
        released = true
        runCatching { executor.shutdownNow() }
    }

    fun play(sfx: SolitaireSfx, pitch: Float = 1f) {
        if (!enabled || released) return
        if (!activeTrackSlots.tryAcquire()) return
        val clampedPitch = pitch.coerceIn(0.5f, 2.0f)
        val submitted = runCatching {
            executor.execute {
                try {
                    runCatching {
                        val pcm = synchronized(cache) {
                            cache.getOrPut(sfx) { synthesize(sfx) }
                        }
                        val effectiveRate = (sampleRate * clampedPitch).toInt().coerceIn(8000, 48000)
                        val byteSize = pcm.size * 2
                        val track = AudioTrack.Builder()
                            .setAudioAttributes(
                                AudioAttributes.Builder()
                                    .setUsage(AudioAttributes.USAGE_GAME)
                                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                                    .build()
                            )
                            .setAudioFormat(
                                AudioFormat.Builder()
                                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                    .setSampleRate(effectiveRate)
                                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                                    .build()
                            )
                            .setBufferSizeInBytes(byteSize)
                            .setTransferMode(AudioTrack.MODE_STATIC)
                            .build()

                        try {
                            if (track.state != AudioTrack.STATE_INITIALIZED) {
                                runCatching { track.release() }
                                return@runCatching
                            }
                            val written = track.write(pcm, 0, pcm.size)
                            if (written <= 0) return@runCatching
                            track.play()
                            val durationMs = (pcm.size * 1000L / effectiveRate) + 60L
                            Thread.sleep(durationMs)
                        } finally {
                            runCatching { track.stop() }
                            runCatching { track.release() }
                        }
                    }
                } finally {
                    activeTrackSlots.release()
                }
            }
        }
        if (submitted.isFailure) {
            activeTrackSlots.release()
        }
    }

    private fun synthesize(sfx: SolitaireSfx): ShortArray {
        val floats = when (sfx) {
            SolitaireSfx.DEAL -> renderNoiseBrush(durationSec = 0.085, amp = 0.22f, decay = 24.0)
            SolitaireSfx.STACK -> renderCardSnap()
            SolitaireSfx.SHUFFLE -> renderShuffleRiffle()
            SolitaireSfx.ITEM -> renderChimeSequence(listOf(587.33, 880.00), stepSec = 0.055, tailSec = 0.18, amp = 0.22f)
            SolitaireSfx.SELL -> renderChimeSequence(listOf(987.77, 1318.51), stepSec = 0.05, tailSec = 0.22, amp = 0.26f)
            SolitaireSfx.BUY -> renderChimeSequence(listOf(523.25, 659.25, 783.99), stepSec = 0.045, tailSec = 0.20, amp = 0.22f)
            SolitaireSfx.SCORE -> renderChimeSequence(listOf(440.0, 554.37, 659.25, 880.0), stepSec = 0.045, tailSec = 0.24, amp = 0.22f)
            SolitaireSfx.CLEAR -> renderChord(listOf(523.25, 659.25, 783.99, 1046.50), durationSec = 0.52, amp = 0.18f)
            SolitaireSfx.ERROR -> renderTone(freq = 165.0, durationSec = 0.14, amp = 0.24f, decay = 14.0)
        }
        return ShortArray(floats.size) { i ->
            (floats[i] * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
    }

    private fun renderNoiseBrush(durationSec: Double, amp: Float, decay: Double): FloatArray {
        val len = (durationSec * sampleRate).toInt()
        val buf = FloatArray(len)
        val rng = Random(7)
        var prev = 0f
        for (i in 0 until len) {
            val t = i.toDouble() / sampleRate
            val white = rng.nextFloat() * 2f - 1f
            // Gentle bandpass-ish feel for paper slide
            val filtered = (white - prev * 0.65f)
            prev = white
            val env = sin(PI * (i.toDouble() / len).coerceIn(0.0, 1.0)) * exp(-t * decay * 0.35)
            buf[i] = (filtered * env * amp).toFloat()
        }
        return buf
    }

    private fun renderCardSnap(): FloatArray {
        val len = (0.07 * sampleRate).toInt()
        val buf = FloatArray(len)
        val rng = Random(13)
        for (i in 0 until len) {
            val t = i.toDouble() / sampleRate
            val body = sin(2.0 * PI * 210.0 * t) * exp(-t * 48.0) * 0.65
            val click = (rng.nextFloat() * 2f - 1f) * exp(-t * 95.0) * 0.45
            buf[i] = ((body + click) * 0.32).toFloat()
        }
        return buf
    }

    private fun renderShuffleRiffle(): FloatArray {
        val len = (0.24 * sampleRate).toInt()
        val buf = FloatArray(len)
        val rng = Random(29)
        for (pulse in 0 until 5) {
            val start = (pulse * 0.042 * sampleRate).toInt()
            val pLen = (0.032 * sampleRate).toInt()
            for (i in 0 until pLen) {
                val idx = start + i
                if (idx >= len) break
                val t = i.toDouble() / sampleRate
                val env = exp(-t * 75.0)
                buf[idx] += ((rng.nextFloat() * 2f - 1f) * env * 0.22).toFloat()
            }
        }
        return buf
    }

    private fun renderTone(freq: Double, durationSec: Double, amp: Float, decay: Double): FloatArray {
        val len = (durationSec * sampleRate).toInt()
        val buf = FloatArray(len)
        val twoPiF = 2.0 * PI * freq / sampleRate
        for (i in 0 until len) {
            val t = i.toDouble() / sampleRate
            val attack = (i / (sampleRate * 0.008)).coerceIn(0.0, 1.0)
            val env = attack * exp(-t * decay)
            buf[i] = (sin(twoPiF * i) * env * amp).toFloat()
        }
        return buf
    }

    private fun renderChimeSequence(
        freqs: List<Double>,
        stepSec: Double,
        tailSec: Double,
        amp: Float
    ): FloatArray {
        val total = ((freqs.size * stepSec + tailSec) * sampleRate).toInt()
        val buf = FloatArray(total)
        freqs.forEachIndexed { idx, freq ->
            val start = (idx * stepSec * sampleRate).toInt()
            val tone = renderTone(freq, tailSec, amp, decay = 9.5)
            for (i in tone.indices) {
                val pos = start + i
                if (pos < total) buf[pos] += tone[i]
            }
        }
        return buf
    }

    private fun renderChord(freqs: List<Double>, durationSec: Double, amp: Float): FloatArray {
        val total = (durationSec * sampleRate).toInt()
        val buf = FloatArray(total)
        freqs.forEach { freq ->
            val tone = renderTone(freq, durationSec, amp, decay = 4.2)
            for (i in tone.indices) buf[i] += tone[i]
        }
        return buf
    }
}
