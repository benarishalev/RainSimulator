package com.example.rainsimulator.Simulator.Rain

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import com.example.rainsimulator.R
import kotlin.random.Random

class SoundController(context: Context) {
    var masterVolume: Float = 1.0f
        set(value) {
            field = value.coerceIn(0f, 1f)
            applyNoiseVolume()
        }


    var noiseMixVolume: Float = 1.0f
        set(value) {
            field = value.coerceIn(0f, 1f)
            applyNoiseVolume()
        }

    private var dropSoundId: Int = 0

    private var dropSoundLoaded = false
    private val soundPool = SoundPool.Builder()
        .setMaxStreams(24)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build().apply {
            setOnLoadCompleteListener { _, sampleId, status ->
                if (status == 0 && sampleId == dropSoundId) {
                    dropSoundLoaded = true
                }
            }
        }

    init {
        dropSoundId = soundPool.load(context, R.raw.droplet, 1)
    }

    // Looping ambient rain/noise MP3
    private val noisePlayer: MediaPlayer? = MediaPlayer.create(context, R.raw.full_water)?.apply {
        isLooping = true
    }

    private var currentDensityNoiseFactor = 0.1f

    fun start() {
        applyNoiseVolume()
        if (noisePlayer?.isPlaying == false) {
            noisePlayer.start()
        }
    }

    fun pause() {
        if (noisePlayer?.isPlaying == true) {
            noisePlayer.pause()
        }
    }

    fun release() {
        noisePlayer?.release()
        soundPool.release()
    }

    fun updateAmbient(activeDropCount: Int, windSpeedMps: Float) {
        val density = ((activeDropCount - 2).coerceAtLeast(0) / 100f).coerceIn(0f, 1f)
        val wind = (windSpeedMps / 15f).coerceIn(0f, 0.3f)
        currentDensityNoiseFactor = (density * 0.75f + wind * density).coerceIn(0f, 1f)
        applyNoiseVolume()
    }

    private fun applyNoiseVolume() {
        val v = (currentDensityNoiseFactor * noiseMixVolume * masterVolume).coerceIn(0f, 1f)
        noisePlayer?.setVolume(v, v)
    }
}