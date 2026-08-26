package com.aprendejugando.app.core

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack

object SoundFx {
    private var track: AudioTrack? = null

    private fun ensureTrack() {
        if (track == null) {
            val sr = 22050
            val bufSize = AudioTrack.getMinBufferSize(sr, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT)
            track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setSampleRate(sr)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(bufSize)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        }
    }

    private fun playTone(freq: Float, durationMs: Int, volume: Float = 0.5f) {
        if (!SettingsManager.soundOn) return
        ensureTrack()
        val sr = 22050
        val n = sr * durationMs / 1000
        val buf = ShortArray(n)
        for (i in 0 until n) {
            val t = i.toFloat() / sr
            val envelope = 1f - i.toFloat() / n
            buf[i] = (Math.sin(2.0 * Math.PI * freq * t).toFloat() * volume * envelope * Short.MAX_VALUE).toInt().toShort()
        }
        track?.play()
        track?.write(buf, 0, buf.size)
    }

    private fun playSequence(vararg notes: Pair<Float, Int>) {
        Thread {
            for ((freq, dur) in notes) {
                playTone(freq, dur)
            }
            track?.stop()
        }.start()
    }

    fun playCorrect() {
        playSequence(523f to 120, 659f to 120, 784f to 200)
    }

    fun playWrong() {
        playSequence(200f to 300)
    }

    fun playWin() {
        playSequence(523f to 100, 659f to 100, 784f to 100, 1047f to 300)
    }

    fun playClick() {
        playSequence(800f to 60)
    }

    fun playStar() {
        playSequence(784f to 80, 988f to 80, 1175f to 80, 1318f to 250)
    }
}
