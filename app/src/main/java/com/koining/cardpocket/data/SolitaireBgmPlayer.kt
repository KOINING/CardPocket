package com.koining.cardpocket.data

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.net.Uri
import java.util.concurrent.atomic.AtomicInteger
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Cozy zero-dependency procedural background music synthesizer + local audio import player
 * for「接龙奇旅」. Keeps JAZZ_LOUNGE and offers redesigned tabletop-friendly tracks plus
 * user-imported looping audio via MediaPlayer.
 */
enum class SolitaireBgmTrack(
    val title: String,
    val subtitle: String
) {
    OFF("静音", "关闭背景音乐"),
    JAZZ_LOUNGE("爵士牌桌", "温暖电钢琴"),
    BOSSA_CAFE("午后波萨", "轻快拨弦"),
    SWING_RAGTIME("摇摆酒馆", "复古低音"),
    LOFI_LOUNGE("暖灯黑胶", "柔和黑胶"),
    CUSTOM("自定义音乐", "点击导入本地音频")
}

internal class SolitaireBgmPlayer {
    private val sampleRate = 22050

    @Volatile
    private var running = false

    @Volatile
    private var paused = false

    @Volatile
    private var volume = 0.55f

    @Volatile
    private var currentTrack = SolitaireBgmTrack.OFF

    private val generation = AtomicInteger(0)

    @Volatile
    private var mediaPrepared = false

    private var currentCustomUri: Uri? = null
    private var workerThread: Thread? = null
    private var track: AudioTrack? = null
    private var mediaPlayer: MediaPlayer? = null

    @Synchronized
    fun setVolume(value: Float) {
        val v = value.coerceIn(0f, 1f)
        volume = v
        runCatching { mediaPlayer?.setVolume(v, v) }
    }

    @Synchronized
    fun setPaused(isPaused: Boolean) {
        paused = isPaused
        val mp = mediaPlayer ?: return
        if (!mediaPrepared) return
        runCatching {
            if (isPaused && mp.isPlaying) {
                mp.pause()
            } else if (!isPaused && currentTrack == SolitaireBgmTrack.CUSTOM && !mp.isPlaying) {
                mp.start()
            }
        }
    }

    @Synchronized
    fun play(selected: SolitaireBgmTrack, context: Context? = null, customUri: Uri? = null) {
        if (selected == SolitaireBgmTrack.CUSTOM) {
            if (selected == currentTrack && customUri == currentCustomUri && mediaPlayer != null) {
                return
            }
        } else if (selected == currentTrack && running) {
            return
        }

        stop()
        currentTrack = selected
        currentCustomUri = customUri
        if (selected == SolitaireBgmTrack.OFF) return

        if (selected == SolitaireBgmTrack.CUSTOM) {
            if (context == null || customUri == null) return
            var candidate: MediaPlayer? = null
            val mp = runCatching {
                MediaPlayer().also { created ->
                    candidate = created
                    created.setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    created.setDataSource(context, customUri)
                    created.isLooping = true
                    created.setVolume(volume, volume)
                    created.setOnPreparedListener { ready ->
                        synchronized(this@SolitaireBgmPlayer) {
                            if (mediaPlayer === ready) {
                                mediaPrepared = true
                                if (!paused) {
                                    runCatching { ready.start() }
                                }
                            }
                        }
                    }
                    created.setOnErrorListener { failed, _, _ ->
                        synchronized(this@SolitaireBgmPlayer) {
                            if (mediaPlayer === failed) {
                                mediaPlayer = null
                                mediaPrepared = false
                            }
                        }
                        runCatching { failed.release() }
                        true
                    }
                    created.prepareAsync()
                }
            }.onFailure {
                runCatching { candidate?.release() }
            }.getOrNull()
            mediaPlayer = mp
            return
        }

        val rawMinBuf = runCatching {
            AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
        }.getOrDefault(sampleRate / 2)
        val alignedBase = rawMinBuf.coerceAtLeast(sampleRate / 2)
        val minBuf = if (alignedBase % 2 == 0) alignedBase else alignedBase + 1

        val audioTrack = runCatching {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(minBuf)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        }.getOrNull() ?: return
        if (audioTrack.state != AudioTrack.STATE_INITIALIZED) {
            runCatching { audioTrack.release() }
            return
        }

        val myGen = generation.incrementAndGet()
        track = audioTrack
        running = true

        val chunkFrames = 2048
        workerThread = thread(start = true, isDaemon = true, name = "SolitaireBgmThread") {
            try {
                runCatching {
                    val pcm = ShortArray(chunkFrames)
                    val loopBuffer = buildLoopBuffer(selected)
                    if (!running || generation.get() != myGen || loopBuffer.isEmpty()) return@runCatching
                    runCatching { audioTrack.play() }
                    var cursor = 0
                    var trackPaused = false
                    while (running && generation.get() == myGen) {
                        if (paused || volume <= 0.005f) {
                            if (!trackPaused) {
                                runCatching { audioTrack.pause() }
                                trackPaused = true
                            }
                            runCatching { Thread.sleep(50) }
                            continue
                        }
                        if (trackPaused) {
                            if (!running || generation.get() != myGen) break
                            runCatching { audioTrack.play() }
                            trackPaused = false
                        }
                        val vol = volume
                        for (i in 0 until chunkFrames) {
                            val sample = loopBuffer[cursor] * vol
                            pcm[i] = (sample * Short.MAX_VALUE).toInt()
                                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                                .toShort()
                            cursor++
                            if (cursor >= loopBuffer.size) cursor = 0
                        }
                        if (!running || generation.get() != myGen) break
                        runCatching { audioTrack.write(pcm, 0, pcm.size) }
                    }
                }
            } finally {
                runCatching { audioTrack.pause() }
                runCatching { audioTrack.flush() }
                runCatching { audioTrack.stop() }
                runCatching { audioTrack.release() }
            }
        }
    }

    @Synchronized
    fun stop() {
        generation.incrementAndGet()
        running = false
        val t = workerThread
        workerThread = null
        val a = track
        track = null
        val mp = mediaPlayer
        val wasPrepared = mediaPrepared
        mediaPlayer = null
        mediaPrepared = false
        if (wasPrepared) {
            runCatching { mp?.stop() }
        }
        runCatching { mp?.release() }
        runCatching {
            a?.pause()
            a?.flush()
            a?.stop()
        }
        runCatching { t?.interrupt() }
    }

    private fun buildLoopBuffer(style: SolitaireBgmTrack): FloatArray {
        return when (style) {
            SolitaireBgmTrack.JAZZ_LOUNGE -> renderJazzLounge()
            SolitaireBgmTrack.BOSSA_CAFE -> renderBossaCafe()
            SolitaireBgmTrack.SWING_RAGTIME -> renderSwingRagtime()
            SolitaireBgmTrack.LOFI_LOUNGE -> renderLofiLounge()
            SolitaireBgmTrack.CUSTOM,
            SolitaireBgmTrack.OFF -> FloatArray(sampleRate)
        }
    }

    // Warm Fmaj9 -> Em7 -> Dm9 -> Cmaj9 Rhodes-like chords (preserved as requested)
    private fun renderJazzLounge(): FloatArray {
        val barSec = 2.4
        val chords = listOf(
            doubleArrayOf(174.61, 220.00, 261.63, 329.63, 392.00), // Fmaj9
            doubleArrayOf(164.81, 196.00, 246.94, 293.66, 392.00), // Em7
            doubleArrayOf(146.83, 174.61, 220.00, 261.63, 329.63), // Dm9
            doubleArrayOf(130.81, 196.00, 246.94, 329.63, 392.00)  // Cmaj9
        )
        val total = (barSec * chords.size * sampleRate).toInt()
        val buf = FloatArray(total)
        val barLen = (barSec * sampleRate).toInt()

        chords.forEachIndexed { idx, chord ->
            val start = idx * barLen
            chord.forEachIndexed { noteIdx, freq ->
                val delaySamples = noteIdx * (sampleRate * 0.055).toInt()
                addRhodesNote(buf, start + delaySamples, barLen, freq, 0.10f)
            }
            val melodyFreq = chord.last() * 2.0
            addRhodesNote(buf, start + (barLen * 0.56).toInt(), (barLen * 0.55).toInt(), melodyFreq, 0.045f)
        }
        return buf
    }

    // Breezy bossa nova syncopated nylon guitar + upright bass (Dm9 -> G13 -> Cmaj9 -> A7)
    private fun renderBossaCafe(): FloatArray {
        val barSec = 2.0
        val chords = listOf(
            doubleArrayOf(220.00, 261.63, 329.63, 349.23), // Dm9 upper
            doubleArrayOf(196.00, 246.94, 329.63, 349.23), // G13 upper
            doubleArrayOf(196.00, 246.94, 293.66, 329.63), // Cmaj9 upper
            doubleArrayOf(220.00, 277.18, 329.63, 392.00)  // A7 upper
        )
        val basses = doubleArrayOf(146.83, 98.00, 130.81, 110.00)
        // Classic bossa clave hits in bar fractions
        val compHits = doubleArrayOf(0.0, 0.1875, 0.375, 0.625, 0.875)
        val total = (barSec * chords.size * sampleRate).toInt()
        val buf = FloatArray(total)
        val barLen = (barSec * sampleRate).toInt()

        chords.forEachIndexed { idx, chord ->
            val start = idx * barLen
            val bass = basses[idx]
            addBassNote(buf, start, (barLen * 0.48).toInt(), bass, 0.16f)
            addBassNote(buf, start + (barLen * 0.5).toInt(), (barLen * 0.48).toInt(), bass * 1.498, 0.13f)
            compHits.forEachIndexed { hIdx, frac ->
                val hitStart = start + (barLen * frac).toInt()
                val amp = if (hIdx % 2 == 0) 0.068f else 0.052f
                chord.forEach { freq ->
                    addPluckNote(buf, hitStart, (barLen * 0.36).toInt(), freq, amp)
                }
            }
            // Light shaker pulse on eighth notes
            for (s in 0 until 8) {
                addSoftShaker(buf, start + (s * barLen / 8), if (s % 2 == 0) 0.022f else 0.013f, s + idx * 8)
            }
        }
        return buf
    }

    // Playful vintage tabletop swing / light ragtime bounce (C6 -> A7 -> D7 -> G7)
    private fun renderSwingRagtime(): FloatArray {
        val barSec = 1.8
        val chords = listOf(
            doubleArrayOf(261.63, 329.63, 392.00, 440.00), // C6
            doubleArrayOf(220.00, 277.18, 329.63, 392.00), // A7
            doubleArrayOf(293.66, 369.99, 440.00, 523.25), // D7
            doubleArrayOf(246.94, 293.66, 349.23, 392.00)  // G7
        )
        val walkBass = listOf(
            doubleArrayOf(130.81, 164.81, 196.00, 207.65),
            doubleArrayOf(220.00, 196.00, 164.81, 146.83),
            doubleArrayOf(146.83, 185.00, 220.00, 196.00),
            doubleArrayOf(196.00, 164.81, 146.83, 123.47)
        )
        val total = (barSec * chords.size * sampleRate).toInt()
        val buf = FloatArray(total)
        val barLen = (barSec * sampleRate).toInt()
        val beatLen = barLen / 4

        chords.forEachIndexed { idx, chord ->
            val start = idx * barLen
            val bassLine = walkBass[idx]
            for (b in 0 until 4) {
                val bStart = start + b * beatLen
                addBassNote(buf, bStart, (beatLen * 0.85).toInt(), bassLine[b], 0.14f)
                // Bouncy offbeat comping chord on beats 2 & 4 with subtle swing feel
                if (b == 1 || b == 3) {
                    chord.forEach { freq ->
                        addMarimbaNote(buf, bStart, (beatLen * 0.65).toInt(), freq, 0.055f)
                    }
                }
            }
            // Playful swung melody motif
            val swingOffsets = doubleArrayOf(0.0, 0.16, 0.25, 0.50, 0.66, 0.75)
            val melodyIdx = intArrayOf(2, 3, 1, 2, 0, 3)
            swingOffsets.forEachIndexed { mIdx, frac ->
                val nStart = start + (barLen * frac).toInt()
                addMarimbaNote(buf, nStart, (beatLen * 0.72).toInt(), chord[melodyIdx[mIdx]] * 1.0, 0.075f)
            }
        }
        return buf
    }

    // Cozy warm-lamp lo-fi electric piano + delicate vinyl crackle + lazy brush beat
    private fun renderLofiLounge(): FloatArray {
        val barSec = 2.6
        val chords = listOf(
            doubleArrayOf(220.00, 261.63, 329.63, 392.00), // Am7
            doubleArrayOf(174.61, 220.00, 261.63, 329.63), // Fmaj7
            doubleArrayOf(196.00, 246.94, 293.66, 392.00), // Gadd9
            doubleArrayOf(164.81, 196.00, 246.94, 293.66)  // Em7
        )
        val total = (barSec * chords.size * sampleRate).toInt()
        val buf = FloatArray(total)
        val barLen = (barSec * sampleRate).toInt()
        val rng = Random(2026)

        // Subtle warm vinyl floor
        for (i in 0 until total) {
            val hiss = (rng.nextFloat() * 2f - 1f) * 0.008f
            val pop = if (rng.nextFloat() < 0.00018f) (rng.nextFloat() * 0.06f) else 0f
            val edge = minOf(i, total - 1 - i)
            val fade = (edge / (sampleRate * 0.2f)).coerceIn(0f, 1f)
            buf[i] = (hiss + pop) * fade
        }

        chords.forEachIndexed { idx, chord ->
            val start = idx * barLen
            chord.forEachIndexed { nIdx, freq ->
                val delay = nIdx * (sampleRate * 0.04).toInt()
                addRhodesNote(buf, start + delay, (barLen * 0.92).toInt(), freq, 0.095f)
            }
            // Gentle second syncopated chord bloom
            chord.forEach { freq ->
                addRhodesNote(buf, start + (barLen * 0.62).toInt(), (barLen * 0.35).toInt(), freq, 0.042f)
            }
            // Soft lo-fi bass root
            addBassNote(buf, start, (barLen * 0.85).toInt(), chord[0] * 0.5, 0.14f)
            // Soft shaker pulse on beats 2 & 4
            addSoftShaker(buf, start + (barLen * 0.25).toInt(), 0.028f, idx * 2)
            addSoftShaker(buf, start + (barLen * 0.75).toInt(), 0.026f, idx * 2 + 1)
        }
        return buf
    }

    private fun addRhodesNote(buf: FloatArray, start: Int, len: Int, freq: Double, amp: Float) {
        val twoPiF = 2.0 * PI * freq / sampleRate
        val attackSamples = (sampleRate * 0.028).coerceAtLeast(1.0)
        for (i in 0 until len) {
            val idx = (start + i) % buf.size
            val t = i.toDouble() / sampleRate
            val env = if (i < attackSamples) (i / attackSamples) else exp(-t * 1.75)
            val wave = sin(twoPiF * i) * 0.78 +
                sin(twoPiF * 2.0 * i) * 0.16 * exp(-t * 3.0) +
                sin(twoPiF * 3.0 * i) * 0.06 * exp(-t * 4.5)
            buf[idx] += (wave * env * amp).toFloat()
        }
    }

    private fun addPluckNote(buf: FloatArray, start: Int, len: Int, freq: Double, amp: Float) {
        val twoPiF = 2.0 * PI * freq / sampleRate
        val attackSamples = (sampleRate * 0.006).coerceAtLeast(1.0)
        for (i in 0 until len) {
            val idx = (start + i) % buf.size
            val t = i.toDouble() / sampleRate
            val env = if (i < attackSamples) (i / attackSamples) else exp(-t * 5.2)
            val wave = sin(twoPiF * i) * 0.72 +
                sin(twoPiF * 2.0 * i) * 0.22 * exp(-t * 7.5) +
                sin(twoPiF * 3.0 * i) * 0.06 * exp(-t * 11.0)
            buf[idx] += (wave * env * amp).toFloat()
        }
    }

    private fun addBassNote(buf: FloatArray, start: Int, len: Int, freq: Double, amp: Float) {
        val twoPiF = 2.0 * PI * freq / sampleRate
        val attackSamples = (sampleRate * 0.015).coerceAtLeast(1.0)
        for (i in 0 until len) {
            val idx = (start + i) % buf.size
            val t = i.toDouble() / sampleRate
            val env = if (i < attackSamples) (i / attackSamples) else exp(-t * 3.1)
            val wave = sin(twoPiF * i) * 0.88 + sin(twoPiF * 2.0 * i) * 0.12 * exp(-t * 6.0)
            buf[idx] += (wave * env * amp).toFloat()
        }
    }

    private fun addMarimbaNote(buf: FloatArray, start: Int, len: Int, freq: Double, amp: Float) {
        val twoPiF = 2.0 * PI * freq / sampleRate
        val attackSamples = (sampleRate * 0.008).coerceAtLeast(1.0)
        for (i in 0 until len) {
            val idx = (start + i) % buf.size
            val t = i.toDouble() / sampleRate
            val env = if (i < attackSamples) (i / attackSamples) else exp(-t * 6.2)
            val wave = sin(twoPiF * i) * 0.86 + sin(twoPiF * 4.0 * i) * 0.14 * exp(-t * 13.5)
            buf[idx] += (wave * env * amp).toFloat()
        }
    }

    private fun addSoftShaker(buf: FloatArray, start: Int, amp: Float, seed: Int) {
        val len = (sampleRate * 0.055).toInt()
        val rng = Random(1000 + seed)
        var last = 0f
        for (i in 0 until len) {
            val idx = (start + i) % buf.size
            val frac = i.toFloat() / len
            val env = (1f - frac) * (1f - frac)
            val white = rng.nextFloat() * 2f - 1f
            // Simple high-pass feel by subtracting smoothed signal
            val hp = white - last * 0.65f
            last = white
            buf[idx] += hp * env * amp
        }
    }
}
