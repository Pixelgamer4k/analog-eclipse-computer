package com.example.analogeclipsecomputer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.analogeclipsecomputer.ui.eclipse.EclipseScreen
import com.example.analogeclipsecomputer.ui.eclipse.EclipseViewModel
import com.example.analogeclipsecomputer.ui.temperature.TemperatureScreen
import com.example.analogeclipsecomputer.ui.temperature.TemperatureViewModel
import com.example.analogeclipsecomputer.ui.theme.*

class MainActivity : ComponentActivity() {
    private val eclipseViewModel: EclipseViewModel by viewModels()
    private val temperatureViewModel: TemperatureViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AnalogEclipseComputerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = CabinetDark
                ) {
                    AnalogDashboard(
                        eclipseViewModel = eclipseViewModel,
                        temperatureViewModel = temperatureViewModel
                    )
                }
            }
        }
    }
}

@Composable
fun AnalogDashboard(
    eclipseViewModel: EclipseViewModel,
    temperatureViewModel: TemperatureViewModel
) {
    // 0 = Eclipse Mode, 1 = Temperature Mode
    var currentMode by remember { mutableStateOf(0) }
    val haptic = LocalHapticFeedback.current

    // Animate knob rotation angle: 0 degrees for Eclipse, 90 degrees for Temperature
    val targetKnobAngle = if (currentMode == 0) -45f else 45f
    val knobAngle by animateFloatAsState(
        targetValue = targetKnobAngle,
        animationSpec = spring(
            dampingRatio = 0.55f, // bouncy snap
            stiffness = 300f
        ),
        label = "KnobAngle"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(CabinetDark, Color(0xFF130E0C))
                )
            )
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Cabinet Header Bar with rivets and glowing lights
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CabinetSurface, RoundedCornerShape(8.dp))
                .border(2.dp, CabinetBorder, RoundedCornerShape(8.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Mode Select Text Left
            Text(
                text = "ECLIPSE CALC",
                style = TextStyle(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (currentMode == 0) NixieOrange else AntiqueBrass.copy(alpha = 0.4f)
                ),
                modifier = Modifier.clickable {
                    if (currentMode != 0) {
                        currentMode = 0
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                }
            )

            // Heavy Rotating Selector Switch
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MediumIron)
                    .border(3.dp, AntiqueBrass, CircleShape)
                    .clickable {
                        currentMode = if (currentMode == 0) 1 else 0
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val center = Offset(cx, cy)
                    val r = size.width / 2f

                    // Draw metallic bevel background
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(MediumIron, DarkIron, CabinetDark),
                            center = center,
                            radius = r
                        ),
                        radius = r - 4f,
                        center = center
                    )

                    // Draw the rotating physical knob lever line
                    withTransform({
                        rotate(knobAngle, center)
                    }) {
                        // Main heavy rectangular lever switch pointer
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(AntiqueBrass, DarkCopper)
                            ),
                            topLeft = Offset(cx - 5.dp.toPx(), 4.dp.toPx()),
                            size = androidx.compose.ui.geometry.Size(10.dp.toPx(), cy - 4.dp.toPx())
                        )
                        // Bevel pointer line
                        drawLine(
                            color = Color.Black,
                            start = Offset(cx, 4.dp.toPx()),
                            end = Offset(cx, cy - 2.dp.toPx()),
                            strokeWidth = 2f
                        )
                    }

                    // Center rivet
                    drawCircle(color = DarkIron, radius = 5.dp.toPx(), center = center)
                    drawCircle(color = AntiqueBrass, radius = 5.dp.toPx(), center = center, style = Stroke(width = 1.5f))
                }
            }

            // Mode Select Text Right
            Text(
                text = "THERMO ENG",
                style = TextStyle(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (currentMode == 1) BrushedCopper else AntiqueBrass.copy(alpha = 0.4f)
                ),
                modifier = Modifier.clickable {
                    if (currentMode != 1) {
                        currentMode = 1
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                }
            )
        }

        // Main Dashboard Chamber hosting screens
        Box(
            modifier = Modifier
                .weight(1.0f)
                .fillMaxWidth()
                .background(CabinetSurface, RoundedCornerShape(12.dp))
                .border(3.dp, CabinetBorder, RoundedCornerShape(12.dp))
                .clip(RoundedCornerShape(12.dp))
        ) {
            AnimatedContent(
                targetState = currentMode,
                transitionSpec = {
                    if (targetState > initialState) {
                        (slideInHorizontally { width -> width } + fadeIn()).togetherWith(
                            slideOutHorizontally { width -> -width } + fadeOut()
                        )
                    } else {
                        (slideInHorizontally { width -> -width } + fadeIn()).togetherWith(
                            slideOutHorizontally { width -> width } + fadeOut()
                        )
                    }
                },
                label = "ScreenTransition"
            ) { targetMode ->
                when (targetMode) {
                    0 -> EclipseScreen(viewModel = eclipseViewModel)
                    1 -> TemperatureScreen(viewModel = temperatureViewModel)
                }
            }

            // Glass reflection bezel overlay (across entire viewport container)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        // Faint gloss sheen representing the glass window enclosing the computer cabinet
                        val shinePath = Path().apply {
                            moveTo(0f, 0f)
                            lineTo(size.width, 0f)
                            lineTo(0f, size.height * 0.15f)
                            close()
                        }
                        drawPath(path = shinePath, color = GlassHighlight.copy(alpha = 0.18f))
                    }
            )
        }
    }
}
