package com.example.analogeclipsecomputer.ui.temperature

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.analogeclipsecomputer.ui.components.GearDrawer
import com.example.analogeclipsecomputer.ui.components.GearDrawer.MetalType
import com.example.analogeclipsecomputer.ui.components.NixieDisplay
import com.example.analogeclipsecomputer.ui.components.dialDrag
import com.example.analogeclipsecomputer.ui.components.rememberDialState
import com.example.analogeclipsecomputer.ui.theme.*
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun TemperatureScreen(
    viewModel: TemperatureViewModel,
    modifier: Modifier = Modifier
) {
    val celsius by viewModel.celsius.collectAsState()
    val fahrenheit by viewModel.fahrenheit.collectAsState()

    // Left Dial (Celsius): maps -50C..100C to -135deg..+135deg (270deg span)
    val initialAngleC = -135f + ((celsius + 50f) / 150f) * 270f
    val dialStateCelsius = rememberDialState(
        initialAngle = initialAngleC,
        tickIntervalDegrees = 270f / 30f // Tick every 5 degrees Celsius
    ) { newAngle ->
        val angle = newAngle.coerceIn(-135f, 135f)
        val fraction = (angle + 135f) / 270f
        val calculatedC = -50f + 150f * fraction
        viewModel.updateCelsius(calculatedC)
    }

    LaunchedEffect(celsius) {
        val targetC = -135f + ((celsius + 50f) / 150f) * 270f
        if (kotlin.math.abs(dialStateCelsius.angle - targetC) > 0.5f) {
            dialStateCelsius.updateAngle(targetC)
        }
    }

    // Right Dial (Fahrenheit): maps -58F..212F to -135deg..+135deg (270deg span)
    val initialAngleF = -135f + ((fahrenheit + 58f) / 270f) * 270f
    val dialStateFahrenheit = rememberDialState(
        initialAngle = initialAngleF,
        tickIntervalDegrees = 270f / 27f // Tick every 10 degrees Fahrenheit
    ) { newAngle ->
        val angle = newAngle.coerceIn(-135f, 135f)
        val fraction = (angle + 135f) / 270f
        val calculatedF = -58f + 270f * fraction
        viewModel.updateFahrenheit(calculatedF)
    }

    LaunchedEffect(fahrenheit) {
        val targetF = -135f + ((fahrenheit + 58f) / 270f) * 270f
        if (kotlin.math.abs(dialStateFahrenheit.angle - targetF) > 0.5f) {
            dialStateFahrenheit.updateAngle(targetF)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CabinetDark)
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Header Title
        Text(
            text = "THERMO-DYNAMIC ENGINE",
            style = TextStyle(
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = AntiqueBrass,
                textAlign = TextAlign.Center,
                letterSpacing = 2.sp
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 2.dp)
        )

        // 2. Dual Gear-Linked interactive dials side-by-side
        Row(
            modifier = Modifier
                .weight(1.0f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Dial: Celsius (Brass)
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "CELSIUS GEAR",
                    style = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = AntiqueBrass.copy(alpha = 0.7f)
                    )
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(CircleShape)
                        .background(CabinetSurface)
                        .border(3.dp, AntiqueBrass, CircleShape)
                        .dialDrag(dialStateCelsius)
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val center = Offset(cx, cy)
                        val r = size.width / 2f
                        val scaleR = r - 12.dp.toPx()

                        // Background cast iron dial face
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(MediumIron, DarkIron, CabinetDark),
                                center = center,
                                radius = r
                            ),
                            radius = r,
                            center = center
                        )

                        // Draw Celsius scale ticks (-50 to 100)
                        for (c in -50..100 step 5) {
                            val progress = (c + 50f) / 150f
                            val angleDeg = -135f + progress * 270f
                            val rad = ((angleDeg - 90f) * PI / 180f).toFloat()
                            val cosA = cos(rad)
                            val sinA = sin(rad)

                            val isMajor = c % 10 == 0
                            val tickLen = if (isMajor) 10.dp.toPx() else 5.dp.toPx()
                            val strokeW = if (isMajor) 2f else 1f
                            val tickColor = if (isMajor) AntiqueBrass else AntiqueBrass.copy(alpha = 0.5f)

                            drawLine(
                                color = tickColor,
                                start = Offset(cx + (scaleR - tickLen) * cosA, cy + (scaleR - tickLen) * sinA),
                                end = Offset(cx + scaleR * cosA, cy + scaleR * sinA),
                                strokeWidth = strokeW
                            )
                        }

                        // Draw Celsius Gear under the needle (rotates with Celsius angle)
                        GearDrawer.run {
                            drawGear(
                                centerX = cx,
                                centerY = cy,
                                radius = r * 0.62f,
                                rotationDegrees = dialStateCelsius.angle * 1.5f,
                                teethCount = 18,
                                spokeCount = 5,
                                metalType = MetalType.BRASS
                            )
                        }

                        // Celsius Needle (long brass pointer)
                        val activeRad = ((dialStateCelsius.angle - 90f) * PI / 180f).toFloat()
                        val cNeedleCos = cos(activeRad)
                        val cNeedleSin = sin(activeRad)

                        drawLine(
                            color = AntiqueBrass,
                            start = center,
                            end = Offset(cx + (scaleR - 2.dp.toPx()) * cNeedleCos, cy + (scaleR - 2.dp.toPx()) * cNeedleSin),
                            strokeWidth = 3.5f
                        )

                        // Center cap
                        drawCircle(color = DarkIron, radius = 5.dp.toPx(), center = center)
                        drawCircle(color = AntiqueBrass, radius = 5.dp.toPx(), center = center, style = Stroke(width = 1.5f))
                    }
                }
            }

            // Right Dial: Fahrenheit (Copper)
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "FAHRENHEIT GEAR",
                    style = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrushedCopper.copy(alpha = 0.7f)
                    )
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(CircleShape)
                        .background(CabinetSurface)
                        .border(3.dp, BrushedCopper, CircleShape)
                        .dialDrag(dialStateFahrenheit)
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val center = Offset(cx, cy)
                        val r = size.width / 2f
                        val scaleR = r - 12.dp.toPx()

                        // Background cast iron dial face
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(MediumIron, DarkIron, CabinetDark),
                                center = center,
                                radius = r
                            ),
                            radius = r,
                            center = center
                        )

                        // Draw Fahrenheit scale ticks (-58 to 212)
                        for (f in -50..210 step 10) {
                            val progress = (f + 58f) / 270f
                            if (progress in 0f..1f) {
                                val angleDeg = -135f + progress * 270f
                                val rad = ((angleDeg - 90f) * PI / 180f).toFloat()
                                val cosA = cos(rad)
                                val sinA = sin(rad)

                                val isMajor = f % 20 == 0
                                val tickLen = if (isMajor) 10.dp.toPx() else 5.dp.toPx()
                                val strokeW = if (isMajor) 2f else 1f
                                val tickColor = if (isMajor) BrushedCopper else BrushedCopper.copy(alpha = 0.5f)

                                drawLine(
                                    color = tickColor,
                                    start = Offset(cx + (scaleR - tickLen) * cosA, cy + (scaleR - tickLen) * sinA),
                                    end = Offset(cx + scaleR * cosA, cy + scaleR * sinA),
                                    strokeWidth = strokeW
                                )
                            }
                        }

                        // Draw Fahrenheit Gear under the needle (rotates in opposite direction to mesh visually!)
                        GearDrawer.run {
                            drawGear(
                                centerX = cx,
                                centerY = cy,
                                radius = r * 0.62f,
                                rotationDegrees = -dialStateFahrenheit.angle * 1.5f + 10f, // mesh alignment
                                teethCount = 18,
                                spokeCount = 5,
                                metalType = MetalType.COPPER
                            )
                        }

                        // Fahrenheit Needle (shorter copper pointer)
                        val activeRad = ((dialStateFahrenheit.angle - 90f) * PI / 180f).toFloat()
                        val fNeedleCos = cos(activeRad)
                        val fNeedleSin = sin(activeRad)

                        drawLine(
                            color = BrushedCopper,
                            start = center,
                            end = Offset(cx + (scaleR - 2.dp.toPx()) * fNeedleCos, cy + (scaleR - 2.dp.toPx()) * fNeedleSin),
                            strokeWidth = 3f
                        )

                        // Center cap
                        drawCircle(color = DarkIron, radius = 5.dp.toPx(), center = center)
                        drawCircle(color = BrushedCopper, radius = 5.dp.toPx(), center = center, style = Stroke(width = 1.5f))
                    }
                }
            }
        }

        // 3. Instruction Labels
        Text(
            text = "ROTATE EITHER DIAL TO ADJUST SYSTEMS",
            style = TextStyle(
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = AntiqueBrass.copy(alpha = 0.6f),
                textAlign = TextAlign.Center
            ),
            modifier = Modifier.fillMaxWidth()
        )

        // 4. Nixie readout cabin
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CabinetSurface, RoundedCornerShape(12.dp))
                .border(2.dp, CabinetBorder, RoundedCornerShape(12.dp))
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "CELSIUS",
                    style = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = AntiqueBrass
                    ),
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                NixieDisplay(text = String.format("%+05.1f*C", celsius))
            }

            // Central separation brass pillar
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(60.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, AntiqueBrass, Color.Transparent)
                        )
                    )
            )

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "FAHRENHEIT",
                    style = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrushedCopper
                    ),
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                NixieDisplay(text = String.format("%+05.1f*F", fahrenheit))
            }
        }
    }
}
