package com.example.analogeclipsecomputer.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import com.example.analogeclipsecomputer.ui.theme.AntiqueBrass
import com.example.analogeclipsecomputer.ui.theme.BrushedCopper
import com.example.analogeclipsecomputer.ui.theme.CabinetBorder
import com.example.analogeclipsecomputer.ui.theme.DarkCopper
import com.example.analogeclipsecomputer.ui.theme.DarkIron
import com.example.analogeclipsecomputer.ui.theme.MediumIron
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object GearDrawer {

    fun DrawScope.drawGear(
        centerX: Float,
        centerY: Float,
        radius: Float,
        rotationDegrees: Float,
        teethCount: Int,
        spokeCount: Int = 5,
        metalType: MetalType = MetalType.BRASS,
        tiltX: Float = 0f,      // Gyroscope tilt (-1 to 1) - affects reflection direction
        tiltY: Float = 0f       // Gyroscope tilt (-1 to 1)
    ) {
        val center = Offset(centerX, centerY)
        val rootRadius = radius * 0.88f
        val tipRadius = radius * 1.08f
        val innerRimRadius = radius * 0.78f
        val hubRadius = radius * 0.25f

        // Dynamic reflection shift based on gyroscope (parallax + light direction)
        val reflectionShiftX = tiltX * 0.18f
        val reflectionShiftY = tiltY * 0.18f

        // Resolve colors based on metal type + tilt for realistic changing reflections
        val baseGradient = when (metalType) {
            MetalType.BRASS -> Brush.radialGradient(
                colors = listOf(
                    AntiqueBrass.copy(alpha = 0.95f),
                    DarkCopper,
                    CabinetBorder
                ),
                center = Offset(centerX + reflectionShiftX * radius, centerY + reflectionShiftY * radius),
                radius = radius * (1f + kotlin.math.abs(tiltX) * 0.3f)
            )
            MetalType.COPPER -> Brush.radialGradient(
                colors = listOf(
                    BrushedCopper.copy(alpha = 0.95f),
                    DarkCopper,
                    DarkIron
                ),
                center = Offset(centerX + reflectionShiftX * radius, centerY + reflectionShiftY * radius),
                radius = radius * (1f + kotlin.math.abs(tiltY) * 0.35f)
            )
            MetalType.STEEL -> Brush.radialGradient(
                colors = listOf(
                    Color(0xFFB0C4DE),
                    Color(0xFF708090),
                    DarkIron
                ),
                center = Offset(centerX + reflectionShiftX * radius, centerY + reflectionShiftY * radius),
                radius = radius
            )
        }

        val strokeColor = when (metalType) {
            MetalType.BRASS -> AntiqueBrass.copy(alpha = 0.5f)
            MetalType.COPPER -> BrushedCopper.copy(alpha = 0.5f)
            MetalType.STEEL -> Color(0xFF708090).copy(alpha = 0.5f)
        }

        withTransform({
            rotate(rotationDegrees, center)
        }) {
            // 1. Draw Gear Teeth
            val teethPath = Path().apply {
                val angleStep = (2 * PI / teethCount).toFloat()
                
                for (i in 0 until teethCount) {
                    val baseAngle = i * angleStep
                    
                    val p1X = centerX + rootRadius * cos(baseAngle)
                    val p1Y = centerY + rootRadius * sin(baseAngle)
                    
                    val angle2 = baseAngle + angleStep * 0.25f
                    val p2X = centerX + tipRadius * cos(angle2)
                    val p2Y = centerY + tipRadius * sin(angle2)
                    
                    val angle3 = baseAngle + angleStep * 0.45f
                    val p3X = centerX + tipRadius * cos(angle3)
                    val p3Y = centerY + tipRadius * sin(angle3)
                    
                    val angle4 = baseAngle + angleStep * 0.70f
                    val p4X = centerX + rootRadius * cos(angle4)
                    val p4Y = centerY + rootRadius * sin(angle4)
                    
                    if (i == 0) {
                        moveTo(p1X, p1Y)
                    } else {
                        lineTo(p1X, p1Y)
                    }
                    lineTo(p2X, p2Y)
                    lineTo(p3X, p3Y)
                    lineTo(p4X, p4Y)
                }
                close()
            }

            drawPath(path = teethPath, brush = baseGradient)
            drawPath(path = teethPath, color = strokeColor, style = Stroke(width = 2.5f))

            // 2. Inner rim + spokes (with slight parallax offset for depth)
            val parallaxOffset = tiltX * 3f + tiltY * 2f
            
            drawCircle(color = MediumIron, radius = innerRimRadius, center = Offset(centerX + parallaxOffset * 0.3f, centerY + parallaxOffset * 0.2f))
            drawCircle(color = strokeColor, radius = innerRimRadius, center = Offset(centerX + parallaxOffset * 0.3f, centerY + parallaxOffset * 0.2f), style = Stroke(width = 2f))

            // Draw spokes with parallax
            val spokeWidth = radius * 0.12f
            for (s in 0 until spokeCount) {
                val spokeAngle = (s * 2 * PI / spokeCount).toFloat()
                val sCos = cos(spokeAngle)
                val sSin = sin(spokeAngle)
                
                val startX = centerX + hubRadius * sCos + parallaxOffset * 0.4f
                val startY = centerY + hubRadius * sSin + parallaxOffset * 0.3f
                val endX = centerX + innerRimRadius * sCos + parallaxOffset * 0.4f
                val endY = centerY + innerRimRadius * sSin + parallaxOffset * 0.3f

                drawLine(
                    brush = baseGradient,
                    start = Offset(startX, startY),
                    end = Offset(endX, endY),
                    strokeWidth = spokeWidth
                )
                
                drawLine(
                    color = strokeColor,
                    start = Offset(startX, startY),
                    end = Offset(endX, endY),
                    strokeWidth = 1.5f
                )
            }

            // Center Hub with parallax
            val hubOffsetX = parallaxOffset * 0.5f
            val hubOffsetY = parallaxOffset * 0.4f
            
            drawCircle(brush = baseGradient, radius = hubRadius, center = Offset(centerX + hubOffsetX, centerY + hubOffsetY))
            drawCircle(color = strokeColor, radius = hubRadius, center = Offset(centerX + hubOffsetX, centerY + hubOffsetY), style = Stroke(width = 2f))
            
            // Central Axle Bolt
            drawCircle(color = DarkIron, radius = hubRadius * 0.5f, center = Offset(centerX + hubOffsetX, centerY + hubOffsetY))
            drawCircle(color = strokeColor, radius = hubRadius * 0.5f, center = Offset(centerX + hubOffsetX, centerY + hubOffsetY), style = Stroke(width = 1.5f))
            drawCircle(color = Color.Black, radius = hubRadius * 0.2f, center = Offset(centerX + hubOffsetX, centerY + hubOffsetY))
        }
    }

    enum class MetalType {
        BRASS, COPPER, STEEL
    }
}