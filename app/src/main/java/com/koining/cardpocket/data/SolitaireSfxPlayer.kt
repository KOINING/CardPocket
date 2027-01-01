package com.koining.cardpocket.data

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.SoundPool
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.Semaphore
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Lightweight zero-dependency procedural sound effects player for「接龙奇旅」.
 * Synthesizes 44.1kHz 16-bit PCM buffers into cached WAV files preloaded into
 * Android's native [SoundPool] for instant, hardware-mixed, pitch-shiftable playback,
 * with a standard 44.1kHz [AudioTrack.MODE_STREAM] fallback while preloading.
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

internal class SolitaireSfxPlayer(
    private val appContext: Context? = null
) {
    private val sampleRate = 44100

    @Volatile
    var enabled: Boolean = true

    @Volatile
    private var released: Boolean = false

    private val pcmCache = mutableMapOf<SolitaireSfx, ShortArray>()
    private val soundIds = ConcurrentHashMap<SolitaireSfx, Int>()
    private val loadedSoundIds = ConcurrentHashMap.newKeySet<Int>()

    @Volatile
    private var soundPool: SoundPool? = null

    private val activeTrackSlots = Semaphore(6)
    private val executor = Executors.newFixedThreadPool(4) { r ->
        Thread(r, "SolitaireSfxPool").apply { isDaemon = true }
    }

    init {
        val ctx = appContext
        if (ctx != null) {
            runCatching {
                executor.execute { initSoundPool(ctx) }
            }
        }
    }

    private fun initSoundPool(context: Context) {
        if (released) return
        val pool = runCatching {
            SoundPool.Builder()
                .setMaxStreams(8)
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .build()
        }.getOrNull() ?: return

        if (released) {
            runCatching { pool.release() }
            return
        }

        pool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) {
                loadedSoundIds.add(sampleId)
            }
        }
        soundPool = pool

        val dir = File(context.cacheDir, "solitaire_sfx_v2").apply { mkdirs() }
        for (sfx in SolitaireSfx.entries) {
            if (released) break
            runCatching {
                val wavFile = File(dir, "${sfx.name.lowercase()}.wav")
                if (!wavFile.exists() || wavFile.length() <= 44L) {
                    val pcm = getOrSynthesizePcm(sfx)
                    wavFile.writeBytes(encodeWav16BitMono(pcm, sampleRate))
                }
                val id = pool.load(wavFile.absolutePath, 1)
                if (id > 0) {
                    soundIds[sfx] = id
                }
            }
        }
    }

    fun release() {
        released = true
        val sp = soundPool
        soundPool = null
        soundIds.clear()
        loadedSoundIds.clear()
        runCatching { sp?.release() }
        runCatching { executor.shutdownNow() }
    }

    fun play(sfx: SolitaireSfx, pitch: Float = 1f) {
        if (!enabled || released) return
        val clampedPitch = pitch.coerceIn(0.5f, 2.0f)

        val sp = soundPool
        val sid = soundIds[sfx]
        if (sp != null && sid != null && loadedSoundIds.contains(sid)) {
            val streamId = runCatching {
                sp.play(sid, 1.0f, 1.0f, 1, 0, clampedPitch)
            }.getOrDefault(0)
            if (streamId != 0) return
        }

        // Fallback while SoundPool is still preloading (or when no Context is supplied):
        // Use standard 44.1kHz MODE_STREAM with trailing silence so hardware drains cleanly.
        if (!activeTrackSlots.tryAcquire()) return
        val submitted = runCatching {
            executor.execute {
                try {
                    playViaAudioTrackStream(sfx, clampedPitch)
                } finally {
                    activeTrackSlots.release()
                }
            }
        }
        if (submitted.isFailure) {
            activeTrackSlots.release()
        }
    }

    private fun playViaAudioTrackStream(sfx: SolitaireSfx, pitch: Float) {
        if (released) return
        runCatching {
            val basePcm = getOrSynthesizePcm(sfx)
            val resampled = if (abs(pitch - 1f) < 0.01f) basePcm else resamplePcm(basePcm, pitch)
            val tailSilenceSamples = (sampleRate * 0.16).toInt()
            val padded = ShortArray(resampled.size + tailSilenceSamples)
            System.arraycopy(resampled, 0, padded, 0, resampled.size)

            val rawMinBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val minBuf = rawMinBuf.coerceAtLeast(8192)
            val bufBytes = if (minBuf % 2 == 0) minBuf else minBuf + 1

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
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(bufBytes)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()

            try {
                if (track.state != AudioTrack.STATE_INITIALIZED) return@runCatching
                track.play()
                var offset = 0
                val chunk = 2048
                while (offset < padded.size && !released) {
                    val toWrite = (padded.size - offset).coerceAtMost(chunk)
                    val written = track.write(padded, offset, toWrite)
                    if (written <= 0) break
                    offset += written
                }
            } finally {
                runCatching { track.stop() }
                runCatching { track.release() }
            }
        }
    }

    private fun getOrSynthesizePcm(sfx: SolitaireSfx): ShortArray {
        return synchronized(pcmCache) {
            pcmCache.getOrPut(sfx) { synthesize(sfx) }
        }
    }

    private fun resamplePcm(src: ShortArray, pitch: Float): ShortArray {
        if (src.isEmpty()) return src
        val outLen = (src.size / pitch).toInt().coerceAtLeast(1)
        val out = ShortArray(outLen)
        for (i in 0 until outLen) {
            val pos = i * pitch
            val idx = pos.toInt()
            if (idx >= src.size - 1) {
                out[i] = src.last()
            } else {
                val frac = pos - idx
                val s0 = src[idx].toFloat()
                val s1 = src[idx + 1].toFloat()
                out[i] = (s0 + (s1 - s0) * frac).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    .toShort()
            }
        }
        return out
    }

    private fun encodeWav16BitMono(pcm: ShortArray, rate: Int): ByteArray {
        val dataSize = pcm.size * 2
        val byteRate = rate * 2
        val out = ByteArrayOutputStream(44 + dataSize)
        fun writeAscii(s: String) {
            out.write(s.toByteArray(Charsets.US_ASCII))
        }
        fun writeIntLE(v: Int) {
            out.write(v and 0xFF)
            out.write((v ushr 8) and 0xFF)
            out.write((v ushr 16) and 0xFF)
            out.write((v ushr 24) and 0xFF)
        }
        fun writeShortLE(v: Int) {
            out.write(v and 0xFF)
            out.write((v ushr 8) and 0xFF)
        }

        writeAscii("RIFF")
        writeIntLE(36 + dataSize)
        writeAscii("WAVE")
        writeAscii("fmt ")
        writeIntLE(16)        // PCM subchunk size
        writeShortLE(1)       // AudioFormat = PCM
        writeShortLE(1)       // Mono
        writeIntLE(rate)      // SampleRate
        writeIntLE(byteRate)  // ByteRate
        writeShortLE(2)       // BlockAlign
        writeShortLE(16)      // BitsPerSample
        writeAscii("data")
        writeIntLE(dataSize)
        for (sample in pcm) {
            writeShortLE(sample.toInt())
        }
        return out.toByteArray()
    }

    private fun synthesize(sfx: SolitaireSfx): ShortArray {
        val floats = when (sfx) {
            SolitaireSfx.DEAL -> renderNoiseBrush(durationSec = 0.095, decay = 20.0)
            SolitaireSfx.STACK -> renderCardSnap()
            SolitaireSfx.SHUFFLE -> renderShuffleRiffle()
            SolitaireSfx.ITEM -> renderChimeSequence(listOf(587.33, 880.00), stepSec = 0.055, tailSec = 0.20)
            SolitaireSfx.SELL -> renderChimeSequence(listOf(987.77, 1318.51), stepSec = 0.05, tailSec = 0.24)
            SolitaireSfx.BUY -> renderChimeSequence(listOf(523.25, 659.25, 783.99), stepSec = 0.045, tailSec = 0.22)
            SolitaireSfx.SCORE -> renderChimeSequence(listOf(440.0, 554.37, 659.25, 880.0), stepSec = 0.045, tailSec = 0.26)
            SolitaireSfx.CLEAR -> renderChord(listOf(523.25, 659.25, 783.99, 1046.50), durationSec = 0.55)
            SolitaireSfx.ERROR -> renderErrorThud()
        }
        val targetPeak = when (sfx) {
            SolitaireSfx.DEAL -> 0.72f
            SolitaireSfx.STACK -> 0.82f
            SolitaireSfx.SHUFFLE -> 0.72f
            SolitaireSfx.ITEM -> 0.74f
            SolitaireSfx.SELL -> 0.80f
            SolitaireSfx.BUY -> 0.76f
            SolitaireSfx.SCORE -> 0.78f
            SolitaireSfx.CLEAR -> 0.82f
            SolitaireSfx.ERROR -> 0.78f
        }
        val maxAbs = floats.maxOfOrNull { abs(it) }?.coerceAtLeast(1e-5f) ?: 1f
        val gain = targetPeak / maxAbs
        return ShortArray(floats.size) { i ->
            (floats[i] * gain * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
    }

    private fun renderNoiseBrush(durationSec: Double, decay: Double): FloatArray {
        val len = (durationSec * sampleRate).toInt()
        val buf = FloatArray(len)
        val rng = Random(7)
        var prev = 0f
        var lp = 0f
        for (i in 0 until len) {
            val t = i.toDouble() / sampleRate
            val white = rng.nextFloat() * 2f - 1f
            // Crisp paper-slide bandpass + subtle low-mid card body
            val hp = white - prev * 0.62f
            prev = white
            lp += (hp - lp) * 0.45f
            val body = sin(2.0 * PI * 320.0 * t) * exp(-t * 42.0) * 0.25
            val env = sin(PI * (i.toDouble() / len).coerceIn(0.0, 1.0)) * exp(-t * decay * 0.30)
            buf[i] = (lp * env + body).toFloat()
        }
        return buf
    }

    private fun renderCardSnap(): FloatArray {
        val len = (0.085 * sampleRate).toInt()
        val buf = FloatArray(len)
        val rng = Random(13)
        var phase = 0.0
        for (i in 0 until len) {
            val t = i.toDouble() / sampleRate
            val freq = 165.0 + 135.0 * exp(-t * 55.0)
            phase += 2.0 * PI * freq / sampleRate
            val attack = (t / 0.002).coerceIn(0.0, 1.0)
            val body = sin(phase) * exp(-t * 36.0) * 0.72
            val overtone = sin(phase * 2.15) * exp(-t * 70.0) * 0.22
            val click = (rng.nextFloat() * 2f - 1f) * exp(-t * 85.0) * 0.48
            buf[i] = ((body + overtone + click) * attack).toFloat()
        }
        return buf
    }

    private fun renderShuffleRiffle(): FloatArray {
        val len = (0.26 * sampleRate).toInt()
        val buf = FloatArray(len)
        val rng = Random(29)
        for (pulse in 0 until 5) {
            val start = (pulse * 0.044 * sampleRate).toInt()
            val pLen = (0.036 * sampleRate).toInt()
            for (i in 0 until pLen) {
                val idx = start + i
                if (idx >= len) break
                val t = i.toDouble() / sampleRate
                val env = exp(-t * 62.0)
                val snap = sin(2.0 * PI * (240.0 + pulse * 24.0) * t) * 0.35
                buf[idx] += (((rng.nextFloat() * 2f - 1f) * 0.65 + snap) * env).toFloat()
            }
        }
        return buf
    }

    private fun renderTone(freq: Double, durationSec: Double, decay: Double): FloatArray {
        val len = (durationSec * sampleRate).toInt()
        val buf = FloatArray(len)
        val twoPiF = 2.0 * PI * freq / sampleRate
        for (i in 0 until len) {
            val t = i.toDouble() / sampleRate
            val attack = (i / (sampleRate * 0.005)).coerceIn(0.0, 1.0)
            val env = attack * exp(-t * decay)
            val fundamental = sin(twoPiF * i)
            val harmonic = sin(twoPiF * 2.0 * i) * 0.22 * exp(-t * decay * 1.4)
            buf[i] = ((fundamental + harmonic) * env).toFloat()
        }
        return buf
    }

    private fun renderChimeSequence(
        freqs: List<Double>,
        stepSec: Double,
        tailSec: Double
    ): FloatArray {
        val total = ((freqs.size * stepSec + tailSec) * sampleRate).toInt()
        val buf = FloatArray(total)
        freqs.forEachIndexed { idx, freq ->
            val start = (idx * stepSec * sampleRate).toInt()
            val tone = renderTone(freq, tailSec, decay = 8.5)
            for (i in tone.indices) {
                val pos = start + i
                if (pos < total) buf[pos] += tone[i]
            }
        }
        return buf
    }

    private fun renderChord(freqs: List<Double>, durationSec: Double): FloatArray {
        val total = (durationSec * sampleRate).toInt()
        val buf = FloatArray(total)
        freqs.forEach { freq ->
            val tone = renderTone(freq, durationSec, decay = 4.0)
            for (i in tone.indices) buf[i] += tone[i]
        }
        return buf
    }

    private fun renderErrorThud(): FloatArray {
        val len = (0.16 * sampleRate).toInt()
        val buf = FloatArray(len)
        var phase = 0.0
        for (i in 0 until len) {
            val t = i.toDouble() / sampleRate
            val freq = 135.0 + 45.0 * exp(-t * 24.0)
            phase += 2.0 * PI * freq / sampleRate
            val attack = (t / 0.004).coerceIn(0.0, 1.0)
            val env = attack * exp(-t * 14.0)
            buf[i] = ((sin(phase) + sin(phase * 2.0) * 0.25) * env).toFloat()
        }
        return buf
    }
}
