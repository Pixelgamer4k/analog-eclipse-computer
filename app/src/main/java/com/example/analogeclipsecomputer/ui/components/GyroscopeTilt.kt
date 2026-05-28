package com.example.analogeclipsecomputer.ui.components

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext

/**
 * Provides real-time gyroscope tilt values for parallax and reflection effects.
 * Returns normalized tiltX and tiltY (-1.0 to 1.0).
 */
@Composable
fun rememberGyroscopeTilt(): Pair<Float, Float> {
    val context = LocalContext.current
    val sensorManager = remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
    val rotationSensor = remember { sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR) }

    var tiltX by remember { mutableStateOf(0f) }
    var tiltY by remember { mutableStateOf(0f) }

    DisposableEffect(Unit) {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                if (event.sensor.type == Sensor.TYPE_ROTATION_VECTOR) {
                    val rotationMatrix = FloatArray(9)
                    SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                    
                    // Extract tilt from rotation matrix (simplified for UI parallax)
                    val tiltXRaw = rotationMatrix[2]  // X tilt
                    val tiltYRaw = rotationMatrix[5]  // Y tilt
                    
                    // Normalize to -1..1 range with smoothing
                    tiltX = (tiltXRaw * 2f).coerceIn(-1f, 1f)
                    tiltY = (tiltYRaw * 2f).coerceIn(-1f, 1f)
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        sensorManager.registerListener(
            listener,
            rotationSensor,
            SensorManager.SENSOR_DELAY_GAME // Smooth 50Hz updates
        )

        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    return Pair(tiltX, tiltY)
}