package com.koining.cardpocket.data

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Cozy zero-dependency procedural background music synthesizer for「接龙奇旅」.
 * Inspired by the relaxed warm tabletop atmosphere of solitaire(ish) without using
 * any copyrighted third-party audio assets.
 */
enum class SolitaireBgmTrack(
    val title: String,
    val subtitle: String
) {
    OFF("静音", "关闭背景音乐"),
    JAZZ_LOUNGE("爵士牌桌", "温暖电钢琴和弦 · 慵懒舒缓"),
    MIDNIGHT_FELT("午夜绒布", "低沉柔光铺底 · 深夜沉浸"),
    WOODEN_MARIMBA("林间木琴", "清脆五声拨音 · 轻松愉悦"),
    RAINY_NIGHT("雨夜微风", "柔和雨声白噪 · 偶有琴声")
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

    private var workerThread: Thread? = null
    private var track: AudioTrack? = null

    @Synchronized
    fun setVolume(value: Float) {
        volume = value.coerceIn(0f, 1f)
    }

    @Synchronized
    fun setPaused(isPaused: Boolean) {
        paused = isPaused
    }

    @Synchronized
    fun play(selected: SolitaireBgmTrack) {
        if (selected == currentTrack && running) return
        stop()
        currentTrack = selected
        if (selected == SolitaireBgmTrack.OFF) return

        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(sampleRate / 2)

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

        track = audioTrack
        running = true
        runCatching { audioTrack.play() }

        val chunkFrames = 2048
        workerThread = thread(start = true, isDaemon = true, name = "SolitaireBgmThread") {
            val pcm = ShortArray(chunkFrames)
            val loopBuffer = buildLoopBuffer(selected)
            var cursor = 0
            while (running) {
                if (paused || volume <= 0.005f) {
                    pcm.fill(0)
                    runCatching { audioTrack.write(pcm, 0, pcm.size) }
                    runCatching { Thread.sleep(40) }
                    continue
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
                runCatching { audioTrack.write(pcm, 0, pcm.size) }
            }
        }
    }

    @Synchronized
    fun stop() {
        running = false
        val t = workerThread
        workerThread = null
        val a = track
        track = null
        runCatching {
            a?.pause()
            a?.flush()
            a?.stop()
            a?.release()
        }
        runCatching { t?.join(120) }
    }

    private fun buildLoopBuffer(style: SolitaireBgmTrack): FloatArray {
        return when (style) {
            SolitaireBgmTrack.JAZZ_LOUNGE -> renderJazzLounge()
            SolitaireBgmTrack.MIDNIGHT_FELT -> renderMidnightFelt()
            SolitaireBgmTrack.WOODEN_MARIMBA -> renderWoodenMarimba()
            SolitaireBgmTrack.RAINY_NIGHT -> renderRainyNight()
            SolitaireBgmTrack.OFF -> FloatArray(sampleRate)
        }
    }

    // Warm Fmaj9 -> Em7 -> Dm9 -> Cmaj9 Rhodes-like chords (8s seamless loop)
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
            // Soft upper melodic chime near beat 3
            val melodyFreq = chord.last() * 2.0
            addRhodesNote(buf, start + (barLen * 0.56).toInt(), (barLen * 0.55).toInt(), melodyFreq, 0.045f)
        }
        return buf
    }

    // Deep moody Am9 -> Fmaj7 -> Dm7 -> E7sus4 velvet pad
    private fun renderMidnightFelt(): FloatArray {
        val barSec = 3.0
        val chords = listOf(
            doubleArrayOf(110.00, 164.81, 196.00, 246.94, 261.63), // Am9
            doubleArrayOf(87.31, 130.81, 164.81, 220.00, 261.63),  // Fmaj7
            doubleArrayOf(146.83, 174.61, 220.00, 261.63),         // Dm7
            doubleArrayOf(123.47, 164.81, 220.00, 246.94)          // E7sus4
        )
        val total = (barSec * chords.size * sampleRate).toInt()
        val buf = FloatArray(total)
        val barLen = (barSec * sampleRate).toInt()

        chords.forEachIndexed { idx, chord ->
            val start = idx * barLen
            chord.forEach { freq ->
                addWarmPad(buf, start, barLen, freq, 0.085f)
            }
        }
        return buf
    }

    // Cozy pentatonic kalimba/marimba arpeggio over soft chord bed
    private fun renderWoodenMarimba(): FloatArray {
        val barSec = 2.0
        val chords = listOf(
            doubleArrayOf(261.63, 329.63, 392.00, 493.88), // Cmaj7
            doubleArrayOf(196.00, 246.94, 293.66, 329.63), // G6
            doubleArrayOf(220.00, 261.63, 329.63, 392.00), // Am7
            doubleArrayOf(174.61, 220.00, 261.63, 329.63)  // Fmaj7
        )
        val pattern = intArrayOf(0, 1, 2, 3, 2, 1, 3, 2)
        val total = (barSec * chords.size * sampleRate).toInt()
        val buf = FloatArray(total)
        val barLen = (barSec * sampleRate).toInt()
        val stepLen = barLen / pattern.size

        chords.forEachIndexed { idx, chord ->
            val start = idx * barLen
            chord.forEach { freq -> addWarmPad(buf, start, barLen, freq * 0.5, 0.04f) }
            pattern.forEachIndexed { sIdx, nIdx ->
                addMarimbaNote(buf, start + sIdx * stepLen, (stepLen * 2.2).toInt(), chord[nIdx], 0.14f)
            }
        }
        return buf
    }

    // Soft filtered pink-ish rain ambience + sparse gentle piano tones
    private fun renderRainyNight(): FloatArray {
        val sec = 8.0
        val total = (sec * sampleRate).toInt()
        val buf = FloatArray(total)
        val rng = Random(42)
        var b0 = 0f
        var b1 = 0f
        var b2 = 0f
        for (i in 0 until total) {
            val white = rng.nextFloat() * 2f - 1f
            b0 = 0.997f * b0 + white * 0.029f
            b1 = 0.985f * b1 + white * 0.032f
            b2 = 0.950f * b2 + white * 0.048f
            val pink = (b0 + b1 + b2) * 0.24f
            // Gentle crossfade envelope at loop edges
            val edge = minOf(i, total - 1 - i)
            val fade = (edge / (sampleRate * 0.25f)).coerceIn(0f, 1f)
            buf[i] = pink * fade
        }
        val notes = listOf(261.63, 329.63, 392.00, 440.00, 349.23)
        notes.forEachIndexed { idx, freq ->
            val pos = ((idx * 1.55 + 0.4) * sampleRate).toInt()
            addRhodesNote(buf, pos, (sampleRate * 1.8).toInt(), freq, 0.055f)
        }
        return buf
    }

    private fun addRhodesNote(buf: FloatArray, start: Int, len: Int, freq: Double, amp: Float) {
        val twoPiF = 2.0 * PI * freq / sampleRate
        val attackSamples = (sampleRate * 0.03).coerceAtLeast(1.0)
        for (i in 0 until len) {
            val idx = (start + i) % buf.size
            val t = i.toDouble() / sampleRate
            val env = if (i < attackSamples) (i / attackSamples) else exp(-t * 1.65)
            val wave = sin(twoPiF * i) * 0.78 +
                sin(twoPiF * 2.0 * i) * 0.16 * exp(-t * 3.0) +
                sin(twoPiF * 3.0 * i) * 0.06 * exp(-t * 4.5)
            buf[idx] += (wave * env * amp).toFloat()
        }
    }

    private fun addWarmPad(buf: FloatArray, start: Int, len: Int, freq: Double, amp: Float) {
        val twoPiF = 2.0 * PI * freq / sampleRate
        for (i in 0 until len) {
            val idx = (start + i) % buf.size
            val frac = i.toDouble() / len
            val env = sin(PI * frac) // Ultra-smooth bell fade in/out for seamless loop
            val wave = sin(twoPiF * i) * 0.85 + sin(twoPiF * 2.0 * i) * 0.15
            buf[idx] += (wave * env * amp).toFloat()
        }
    }

    private fun addMarimbaNote(buf: FloatArray, start: Int, len: Int, freq: Double, amp: Float) {
        val twoPiF = 2.0 * PI * freq / sampleRate
        val attackSamples = (sampleRate * 0.008).coerceAtLeast(1.0)
        for (i in 0 until len) {
            val idx = (start + i) % buf.size
            val t = i.toDouble() / sampleRate
            val env = if (i < attackSamples) (i / attackSamples) else exp(-t * 6.5)
            val wave = sin(twoPiF * i) * 0.88 + sin(twoPiF * 4.0 * i) * 0.12 * exp(-t * 14.0)
            buf[idx] += (wave * env * amp).toFloat()
        }
    }
}
