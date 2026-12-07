package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

enum class SoundEffect {
    WHOOSH,
    PUNCH_HIT,
    KICK_HIT,
    BLOCK_HIT,
    JUMP,
    KO_BOOM,
    ROUND_BELL,
    VICTORY_CHIME
}

/**
 * Procedural PCM-16 retro-arcade sound synthesizer using Android AudioTrack.
 * Zero external audio assets required.
 */
class SoundEngine {
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    var enabled: Boolean = true

    private val buffers: Map<SoundEffect, ShortArray> by lazy {
        mapOf(
            SoundEffect.WHOOSH to synthSweep(durationSec = 0.11f, startFreq = 420f, endFreq = 140f, noiseMix = 0.55f, amp = 0.35f),
            SoundEffect.PUNCH_HIT to synthImpact(durationSec = 0.14f, baseFreq = 135f, noiseMix = 0.65f, amp = 0.72f),
            SoundEffect.KICK_HIT to synthImpact(durationSec = 0.20f, baseFreq = 95f, noiseMix = 0.72f, amp = 0.85f),
            SoundEffect.BLOCK_HIT to synthToneDecay(durationSec = 0.14f, freq1 = 880f, freq2 = 1320f, amp = 0.48f),
            SoundEffect.JUMP to synthSweep(durationSec = 0.14f, startFreq = 220f, endFreq = 560f, noiseMix = 0.08f, amp = 0.32f),
            SoundEffect.KO_BOOM to synthImpact(durationSec = 0.52f, baseFreq = 72f, noiseMix = 0.60f, amp = 0.95f),
            SoundEffect.ROUND_BELL to synthToneDecay(durationSec = 0.42f, freq1 = 740f, freq2 = 1110f, amp = 0.50f),
            SoundEffect.VICTORY_CHIME to synthFanfare()
        )
    }

    fun play(effect: SoundEffect) {
        if (!enabled) return
        scope.launch {
            runCatching {
                val pcm = buffers[effect] ?: return@runCatching
                val minBytes = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                val bufferBytes = maxOf(minBytes, pcm.size * 2)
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
                    .setBufferSizeInBytes(bufferBytes)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.play()
                val durationMs = (pcm.size * 1000L) / sampleRate + 60L
                kotlinx.coroutines.delay(durationMs)
                track.stop()
                track.release()
            }
        }
    }

    private fun synthSweep(
        durationSec: Float,
        startFreq: Float,
        endFreq: Float,
        noiseMix: Float,
        amp: Float
    ): ShortArray {
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        var phase = 0.0
        val rng = Random(42)
        for (i in 0 until count) {
            val t = i.toFloat() / count
            val freq = startFreq + (endFreq - startFreq) * t
            phase += 2.0 * PI * freq / sampleRate
            val env = (1f - t) * (1f - t)
            val tone = sin(phase).toFloat()
            val noise = rng.nextFloat() * 2f - 1f
            val sample = ((tone * (1f - noiseMix)) + (noise * noiseMix)) * env * amp
            out[i] = (sample.coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthImpact(
        durationSec: Float,
        baseFreq: Float,
        noiseMix: Float,
        amp: Float
    ): ShortArray {
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        var phase = 0.0
        val rng = Random(99)
        for (i in 0 until count) {
            val t = i.toFloat() / count
            val freq = baseFreq * (1f - 0.55f * t)
            phase += 2.0 * PI * freq / sampleRate
            val env = exp(-t * 6.5f)
            val punch = sin(phase).toFloat()
            val crack = (rng.nextFloat() * 2f - 1f) * exp(-t * 10f)
            val sample = (punch * (1f - noiseMix) + crack * noiseMix) * env * amp
            out[i] = (sample.coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthToneDecay(
        durationSec: Float,
        freq1: Float,
        freq2: Float,
        amp: Float
    ): ShortArray {
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            val norm = i.toFloat() / count
            val env = exp(-norm * 5.5f)
            val s1 = sin(2.0 * PI * freq1 * t).toFloat()
            val s2 = sin(2.0 * PI * freq2 * t).toFloat() * 0.6f
            val sample = (s1 + s2) * 0.5f * env * amp
            out[i] = (sample.coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthFanfare(): ShortArray {
        val notes = floatArrayOf(523.25f, 659.25f, 783.99f, 1046.50f)
        val noteDur = 0.11f
        val samplesPerNote = (sampleRate * noteDur).toInt()
        val out = ShortArray(samplesPerNote * notes.size)
        notes.forEachIndexed { idx, freq ->
            for (i in 0 until samplesPerNote) {
                val t = i.toFloat() / sampleRate
                val norm = i.toFloat() / samplesPerNote
                val env = (1f - norm * 0.6f) * if (i < 220) i / 220f else 1f
                val wave = (sin(2.0 * PI * freq * t) + 0.3 * sin(4.0 * PI * freq * t)).toFloat()
                val sample = wave * env * 0.34f
                out[idx * samplesPerNote + i] =
                    (sample.coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()
            }
        }
        return out
    }
}
