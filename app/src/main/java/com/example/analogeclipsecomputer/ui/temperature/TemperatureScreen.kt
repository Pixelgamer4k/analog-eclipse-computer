package com.example.analogeclipsecomputer.ui.temperature

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.analogeclipsecomputer.ui.components.GearDrawer
import com.example.analogeclipsecomputer.ui.components.GearDrawer.MetalType
import com.example.analogeclipsecomputer.ui.components.dialDrag
import com.example.analogeclipsecomputer.ui.components.rememberDialState
import com.example.analogeclipsecomputer.ui.components.rememberGyroscopeTilt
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
    val cGearRotation by viewModel.cGearRotation.collectAsState()
    val fGearRotation by viewModel.fGearRotation.collectAsState()
    val idlerRotation by viewModel.idlerRotation.collectAsState()

    // Gyroscope tilt for parallax + reflection
    val tilt = rememberGyroscopeTilt()
    val tiltX = tilt.first
    val tiltY = tilt.second

    // Left Dial (Celsius)
    val initialAngleC = -135f + ((celsius + 50f) / 150f) * 270f
    val dialStateCelsius = rememberDialState(
        initialAngle = initialAngleC,
        tickIntervalDegrees = 270f / 30f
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

    // Right Dial (Fahrenheit)
    val initialAngleF = -135f + ((fahrenheit + 58f) / 270f) * 270f
    val dialStateFahrenheit = rememberDialState(
        initialAngle = initialAngleF,
        tickIntervalDegrees = 270f / 27f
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
        // Header Title (minimal)
        Text(
            text = "THERMO-DYNAMIC ENGINE",
            style = TextStyle(
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = AntiqueBrass,
                textAlign = TextAlign.Center,
                letterSpacing = 2.sp
            ),
            modifier = Modifier.padding(vertical = 4.dp)
        )

        // Three-gear mechanical system (C - Idler - F)
        Row(
            modifier = Modifier
                .weight(1.0f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Dial: Celsius (Brass)
            Box(
                modifier = Modifier
                    .weight(1f)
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
                    val r = size.width / 2f
                    val scaleR = r - 12.dp.toPx()

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(MediumIron, DarkIron, CabinetDark),
                            center = Offset(cx, cy),
                            radius = r
                        ),
                        radius = r,
                        center = Offset(cx, cy)
                    )

                    GearDrawer.run {
                        drawGear(
                            centerX = cx,
                            centerY = cy,
                            radius = r * 0.58f,
                            rotationDegrees = dialStateCelsius.angle,
                            teethCount = 24,
                            spokeCount = 6,
                            metalType = MetalType.BRASS,
                            tiltX = tiltX,
                            tiltY = tiltY
                        )
                    }
                }
            }

            // Middle Idler Gear (visible mechanism)
            Box(
                modifier = Modifier
                    .weight(0.6f)
                    .aspectRatio(1f)
                    .padding(horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val r = size.width / 2f * 0.85f

                    GearDrawer.run {
                        drawGear(
                            centerX = cx,
                            centerY = cy,
                            radius = r,
                            rotationDegrees = idlerRotation,
                            teethCount = 18,
                            spokeCount = 5,
                            metalType = MetalType.STEEL,
                            tiltX = tiltX * 0.7f,
                            tiltY = tiltY * 0.7f
                        )
                    }
                }
            }

            // Right Dial: Fahrenheit (Copper)
            Box(
                modifier = Modifier
                    .weight(1f)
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
                    val r = size.width / 2f
                    val scaleR = r - 12.dp.toPx()

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(MediumIron, DarkIron, CabinetDark),
                            center = Offset(cx, cy),
                            radius = r
                        ),
                        radius = r,
                        center = Offset(cx, cy)
                    )

                    GearDrawer.run {
                        drawGear(
                            centerX = cx,
                            centerY = cy,
                            radius = r * 0.58f,
                            rotationDegrees = dialStateFahrenheit.angle,
                            teethCount = 24,
                            spokeCount = 6,
                            metalType = MetalType.COPPER,
                            tiltX = tiltX,
                            tiltY = tiltY
                        )
                    }
                }
            }
        }
    }
}