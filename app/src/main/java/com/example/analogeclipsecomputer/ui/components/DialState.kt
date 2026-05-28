package com.example.analogeclipsecomputer.ui.components

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import kotlin.math.atan2
import kotlin.math.abs

@Composable
fun rememberDialState(
    initialAngle: Float = 0f,
    tickIntervalDegrees: Float = 10f,
    onAngleChange: (Float) -> Unit
): DialState {
    val haptic = LocalHapticFeedback.current
    val tickPlayer = rememberMechanicalTickPlayer()

    return remember {
        DialState(
            initialAngle = initialAngle,
            tickIntervalDegrees = tickIntervalDegrees,
            onAngleChange = onAngleChange,
            triggerHaptic = {
                try {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                } catch (e: Exception) {}
            },
            triggerTickSound = {
                tickPlayer.playTick(0.5f)
            }
        )
    }
}

class DialState(
    initialAngle: Float,
    private val tickIntervalDegrees: Float,
    private val onAngleChange: (Float) -> Unit,
    private val triggerHaptic: () -> Unit,
    private val triggerTickSound: () -> Unit
) {
    var angle by mutableFloatStateOf(initialAngle)
        private set

    private var lastHapticAngle = initialAngle

    fun updateAngle(newAngle: Float) {
        val diff = newAngle - angle
        angle = newAngle
        onAngleChange(newAngle)

        // Haptic + mechanical tick when crossing a tooth
        if (abs(angle - lastHapticAngle) >= tickIntervalDegrees) {
            triggerHaptic()
            triggerTickSound()
            lastHapticAngle = angle
        }
    }
}

fun Modifier.dialDrag(
    state: DialState
): Modifier = composed {
    var previousTouchAngle by remember { mutableFloatStateOf(0f) }

    pointerInput(Unit) {
        detectDragGestures(
            onDragStart = { startOffset ->
                val center = Offset(size.width / 2f, size.height / 2f)
                val dx = startOffset.x - center.x
                val dy = startOffset.y - center.y
                previousTouchAngle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                if (previousTouchAngle < 0) previousTouchAngle += 360f
            },
            onDrag = { change, _ ->
                val center = Offset(size.width / 2f, size.height / 2f)
                val position = change.position
                val dx = position.x - center.x
                val dy = position.y - center.y
                var currentTouchAngle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                if (currentTouchAngle < 0) currentTouchAngle += 360f

                var delta = currentTouchAngle - previousTouchAngle
                if (delta > 180f) {
                    delta -= 360f
                } else if (delta < -180f) {
                    delta += 360f
                }

                state.updateAngle(state.angle + delta)
                previousTouchAngle = currentTouchAngle
                change.consume()
            }
        )
    }
}