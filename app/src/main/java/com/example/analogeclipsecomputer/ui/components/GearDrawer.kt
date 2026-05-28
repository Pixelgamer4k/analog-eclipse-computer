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
        metalType: MetalType = MetalType.BRASS
    ) {
        val center = Offset(centerX, centerY)
        val rootRadius = radius * 0.88f
        val tipRadius = radius * 1.08f
        val innerRimRadius = radius * 0.78f
        val hubRadius = radius * 0.25f

        // Resolve colors based on metal type
        val baseGradient = when (metalType) {
            MetalType.BRASS -> Brush.radialGradient(
                colors = listOf(AntiqueBrass.copy(alpha = 0.95f), DarkCopper, CabinetBorder),
                center = center,
                radius = radius
            )
            MetalType.COPPER -> Brush.radialGradient(
                colors = listOf(BrushedCopper.copy(alpha = 0.95f), DarkCopper, DarkIron),
                center = center,
                radius = radius
            )
            MetalType.STEEL -> Brush.radialGradient(
                colors = listOf(Color(0xFFB0C4DE), Color(0xFF708090), DarkIron),
                center = center,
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
                    
                    // Tooth point 1 (root)
                    val p1X = centerX + rootRadius * cos(baseAngle)
                    val p1Y = centerY + rootRadius * sin(baseAngle)
                    
                    // Tooth point 2 (tip start)
                    val angle2 = baseAngle + angleStep * 0.25f
                    val p2X = centerX + tipRadius * cos(angle2)
                    val p2Y = centerY + tipRadius * sin(angle2)
                    
                    // Tooth point 3 (tip end)
                    val angle3 = baseAngle + angleStep * 0.45f
                    val p3X = centerX + tipRadius * cos(angle3)
                    val p3Y = centerY + tipRadius * sin(angle3)
                    
                    // Tooth point 4 (root end)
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

            // 2. Cutout inner sections (to show spokes)
            // We draw the spokes by drawing the rim, hub, and spoke lines
            drawCircle(color = MediumIron, radius = innerRimRadius, center = center)
            drawCircle(color = strokeColor, radius = innerRimRadius, center = center, style = Stroke(width = 2f))

            // Draw spokes
            val spokeWidth = radius * 0.12f
            for (s in 0 until spokeCount) {
                val spokeAngle = (s * 2 * PI / spokeCount).toFloat()
                val sCos = cos(spokeAngle)
                val sSin = sin(spokeAngle)
                
                val startX = centerX + hubRadius * sCos
                val startY = centerY + hubRadius * sSin
                val endX = centerX + innerRimRadius * sCos
                val endY = centerY + innerRimRadius * sSin

                drawLine(
                    brush = baseGradient,
                    start = Offset(startX, startY),
                    end = Offset(endX, endY),
                    strokeWidth = spokeWidth
                )
                
                // Outlines for spoke depth
                drawLine(
                    color = strokeColor,
                    start = Offset(startX, startY),
                    end = Offset(endX, endY),
                    strokeWidth = 1.5f
                )
            }

            // Draw center Hub
            drawCircle(brush = baseGradient, radius = hubRadius, center = center)
            drawCircle(color = strokeColor, radius = hubRadius, center = center, style = Stroke(width = 2f))
            
            // Central Axle Bolt
            drawCircle(color = DarkIron, radius = hubRadius * 0.5f, center = center)
            drawCircle(color = strokeColor, radius = hubRadius * 0.5f, center = center, style = Stroke(width = 1.5f))
            drawCircle(color = Color.Black, radius = hubRadius * 0.2f, center = center)
        }
    }

    enum class MetalType {
        BRASS, COPPER, STEEL
    }
}
