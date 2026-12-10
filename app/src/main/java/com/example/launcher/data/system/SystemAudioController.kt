package com.example.launcher.data.system

import android.content.Context
import android.media.AudioManager

/**
 * Controlador nativo de volumen multimedia del dispositivo para el Centro de Control.
 * No requiere permisos especiales ni servicios en segundo plano.
 */
class SystemAudioController(context: Context) {

    private val audioManager =
        context.applicationContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    fun readVolumeState(): Pair<Float, Boolean> {
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).coerceIn(0, max)
        val fraction = current.toFloat() / max.toFloat()
        return fraction to (current == 0)
    }

    fun setVolumeFraction(fraction: Float): Pair<Float, Boolean> {
        val clamped = fraction.coerceIn(0f, 1f)
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val targetStep = (clamped * max).toInt().coerceIn(0, max)
        runCatching {
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, targetStep, 0)
        }
        return readVolumeState()
    }
}
