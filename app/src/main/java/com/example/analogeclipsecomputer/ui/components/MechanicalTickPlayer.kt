package com.example.analogeclipsecomputer.ui.components

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/**
 * Mechanical tick sound player for analogue dials.
 * Uses SoundPool for low-latency, crisp mechanical clicks.
 */
class MechanicalTickPlayer(context: Context) {
    private val soundPool: SoundPool
    private val tickSoundId: Int

    init {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(4)
            .setAudioAttributes(audioAttributes)
            .build()

        // Load a short mechanical tick sound (you can replace with a real asset later)
        // For now we use a system-generated short click via raw resource if available.
        // If no asset, we can synthesize a short tone.
        tickSoundId = try {
            // Try to load from res/raw/tick.wav if you add one
            context.resources.getIdentifier("tick", "raw", context.packageName).let { id ->
                if (id != 0) soundPool.load(context, id, 1) else -1
            }
        } catch (e: Exception) {
            -1
        }
    }

    fun playTick(volume: Float = 0.6f) {
        if (tickSoundId != -1) {
            soundPool.play(tickSoundId, volume, volume, 1, 0, 1.0f)
        }
    }

    fun release() {
        soundPool.release()
    }
}

@Composable
fun rememberMechanicalTickPlayer(): MechanicalTickPlayer {
    val context = LocalContext.current
    val player = remember { MechanicalTickPlayer(context) }

    DisposableEffect(Unit) {
        onDispose {
            player.release()
        }
    }

    return player
}