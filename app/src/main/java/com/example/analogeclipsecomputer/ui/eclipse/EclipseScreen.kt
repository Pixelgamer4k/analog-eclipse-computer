package com.example.analogeclipsecomputer.ui.eclipse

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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import kotlin.math.abs
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.analogeclipsecomputer.model.EclipseType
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
fun EclipseScreen(
    viewModel: EclipseViewModel,
    modifier: Modifier = Modifier
) {
    val year by viewModel.year.collectAsState()
    val dayOfYear by viewModel.dayOfYear.collectAsState()
    val hourOfDay by viewModel.hourOfDay.collectAsState()
    val latitude by viewModel.latitude.collectAsState()
    val result by viewModel.eclipseResult.collectAsState()

    // Map state inputs to dial rotations and sync bidirectionally
    // Date Dial: 1 day = 360 / 365 degrees
    val dateAngle = (dayOfYear - 1) * (360f / 365f)
    val dateDialState = rememberDialState(
        initialAngle = dateAngle,
        tickIntervalDegrees = 360f / 12f // Ticks on each month division
    ) { newAngle ->
        // Convert angle back to day of year, normalizing to 1-365
        var angle = newAngle % 360f
        if (angle < 0) angle += 360f
        val day = ((angle / 360f) * 365f).toInt() % 365 + 1
        viewModel.updateDayOfYear(day)
    }

    LaunchedEffect(dayOfYear) {
        val calculatedAngle = (dayOfYear - 1) * (360f / 365f)
        if (kotlin.math.abs(dateDialState.angle - calculatedAngle) > 0.5f) {
            dateDialState.updateAngle(calculatedAngle)
        }
    }

    // Time Dial: 1 hour = 360 / 24 degrees
    val timeAngle = hourOfDay * (360f / 24f)
    val timeDialState = rememberDialState(
        initialAngle = timeAngle,
        tickIntervalDegrees = 360f / 24f // Ticks on each hour division
    ) { newAngle ->
        var angle = newAngle % 360f
        if (angle < 0) angle += 360f
        val hour = (angle / 360f) * 24f
        viewModel.updateHourOfDay(hour)
    }

    LaunchedEffect(hourOfDay) {
        val calculatedAngle = hourOfDay * (360f / 24f)
        if (kotlin.math.abs(timeDialState.angle - calculatedAngle) > 0.5f) {
            timeDialState.updateAngle(calculatedAngle)
        }
    }

    // Latitude Dial: Map rotatable angle to -90 to +90 latitude
    val latAngle = (latitude + 90f) * (180f / 180f) // map -90..90 to 0..180
    val latDialState = rememberDialState(
        initialAngle = latAngle,
        tickIntervalDegrees = 10f
    ) { newAngle ->
        var angle = newAngle % 360f
        if (angle < 0) angle += 360f
        // Limit rotation from 0 to 180, mapping back to -90 to +90
        val clampedAngle = angle.coerceIn(0f, 180f)
        val lat = clampedAngle - 90f
        viewModel.updateLatitude(lat)
    }

    LaunchedEffect(latitude) {
        val calculatedAngle = (latitude + 90f) * (180f / 180f)
        if (kotlin.math.abs(latDialState.angle - calculatedAngle) > 0.5f) {
            latDialState.updateAngle(calculatedAngle)
        }
    }

    // Year Dial: Map year (2026 to 2046) to -150 to +150 degrees (300 degree span)
    val initialYearAngle = -150f + ((year - 2026f) / 20f) * 300f
    val yearDialState = rememberDialState(
        initialAngle = initialYearAngle,
        tickIntervalDegrees = 300f / 20f // Ticks on each year
    ) { newAngle ->
        val angle = newAngle.coerceIn(-150f, 150f)
        val fraction = (angle + 150f) / 300f
        val calcYear = 2026 + (fraction * 20f).toInt().coerceIn(0, 20)
        viewModel.updateYear(calcYear)
    }

    LaunchedEffect(year) {
        val calculatedAngle = -150f + ((year - 2026f) / 20f) * 300f
        if (kotlin.math.abs(yearDialState.angle - calculatedAngle) > 0.5f) {
            yearDialState.updateAngle(calculatedAngle)
        }
    }

    // Secondary decorative gear rotations
    val dateGearRotation = dateDialState.angle
    val timeGearRotation = timeDialState.angle
    val latGearRotation = latDialState.angle
    val yearGearRotation = yearDialState.angle

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CabinetDark)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Header Title
        Text(
            text = "ASTRONOMICAL ECLIPSE COMPUTER",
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
                .padding(vertical = 4.dp)
        )

        // 2. Main Mechanical Dial Board & Orrery
        Box(
            modifier = Modifier
                .weight(1.0f)
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(CircleShape)
                .background(CabinetSurface)
                .border(4.dp, AntiqueBrass, CircleShape)
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) {
            // Background mesh gears drawing
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f

                // Draw background casing texture
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(MediumIron, DarkIron, CabinetDark),
                        center = Offset(cx, cy),
                        radius = size.width / 2f
                    ),
                    radius = size.width / 2f,
                    center = Offset(cx, cy)
                )

                // Draw Date Dial Gear (Large outer ring)
                GearDrawer.run {
                    // Date Dial Secondary intermeshed gear
                    drawGear(
                        centerX = cx - size.width * 0.35f,
                        centerY = cy - size.height * 0.35f,
                        radius = size.width * 0.16f,
                        rotationDegrees = -dateGearRotation * 2.5f,
                        teethCount = 20,
                        metalType = MetalType.BRASS
                    )

                    // Time Dial Secondary intermeshed gear
                    drawGear(
                        centerX = cx + size.width * 0.35f,
                        centerY = cy + size.height * 0.35f,
                        radius = size.width * 0.14f,
                        rotationDegrees = -timeGearRotation * 3.0f,
                        teethCount = 18,
                        metalType = MetalType.COPPER
                    )
                }
            }

            // Interactive Outer Date Dial
            Box(
                modifier = Modifier
                    .fillMaxSize(0.96f)
                    .dialDrag(dateDialState),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val outerR = size.width / 2f
                    val innerR = outerR - 35.dp.toPx()

                    // Outer brass ring casing
                    drawCircle(
                        brush = Brush.sweepGradient(
                            colors = listOf(AntiqueBrass, DarkCopper, AntiqueBrass),
                            center = Offset(cx, cy)
                        ),
                        radius = outerR,
                        center = Offset(cx, cy),
                        style = Stroke(width = 4.dp.toPx())
                    )

                    // Month marking graduations on the ring
                    val months = listOf("JAN", "FEB", "MAR", "APR", "MAY", "JUN", "JUL", "AUG", "SEP", "OCT", "NOV", "DEC")
                    withTransform({
                        rotate(dateDialState.angle, Offset(cx, cy))
                    }) {
                        for (i in 0 until 12) {
                            val angleRad = (i * 30 * PI / 180f).toFloat()
                            val cosA = cos(angleRad)
                            val sinA = sin(angleRad)
                            
                            // Major tick
                            drawLine(
                                color = AntiqueBrass,
                                start = Offset(cx + innerR * cosA, cy + innerR * sinA),
                                end = Offset(cx + outerR * cosA, cy + outerR * sinA),
                                strokeWidth = 3f
                            )

                            // Minor ticks
                            for (j in 1..4) {
                                val minorAngleRad = ((i * 30 + j * 6) * PI / 180f).toFloat()
                                drawLine(
                                    color = AntiqueBrass.copy(alpha = 0.5f),
                                    start = Offset(cx + (innerR + 10.dp.toPx()) * cos(minorAngleRad), cy + (innerR + 10.dp.toPx()) * sin(minorAngleRad)),
                                    end = Offset(cx + outerR * cos(minorAngleRad), cy + outerR * sin(minorAngleRad)),
                                    strokeWidth = 1.5f
                                )
                            }
                        }
                    }
                }
            }

            // Interactive Inner Time Dial
            Box(
                modifier = Modifier
                    .fillMaxSize(0.68f)
                    .dialDrag(timeDialState),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val outerR = size.width / 2f
                    val innerR = outerR - 25.dp.toPx()

                    // Copper ring bezel
                    drawCircle(
                        brush = Brush.sweepGradient(
                            colors = listOf(BrushedCopper, DarkCopper, BrushedCopper),
                            center = Offset(cx, cy)
                        ),
                        radius = outerR,
                        center = Offset(cx, cy),
                        style = Stroke(width = 3.dp.toPx())
                    )

                    // Hour ticks
                    withTransform({
                        rotate(timeDialState.angle, Offset(cx, cy))
                    }) {
                        for (h in 0 until 24) {
                            val angleRad = (h * 15 * PI / 180f).toFloat()
                            val cosA = cos(angleRad)
                            val sinA = sin(angleRad)
                            
                            // Major tick
                            drawLine(
                                color = BrushedCopper,
                                start = Offset(cx + innerR * cosA, cy + innerR * sinA),
                                end = Offset(cx + outerR * cosA, cy + outerR * sinA),
                                strokeWidth = 2.5f
                            )
                        }
                    }
                }
            }

            // 3. Central Orrery Simulator
            Box(
                modifier = Modifier.fillMaxSize(0.46f),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val center = Offset(cx, cy)

                    // Draw inner brass chamber background
                    drawCircle(color = CabinetDark, radius = size.width / 2f, center = center)
                    drawCircle(color = CabinetBorder, radius = size.width / 2f, center = center, style = Stroke(width = 2f))

                    // Sun's orbit path
                    drawCircle(
                        color = CabinetBorder.copy(alpha = 0.4f),
                        radius = size.width * 0.38f,
                        center = center,
                        style = Stroke(width = 1.5f)
                    )

                    // Moon's orbit path
                    drawCircle(
                        color = CabinetBorder.copy(alpha = 0.4f),
                        radius = size.width * 0.18f,
                        center = center,
                        style = Stroke(width = 1f)
                    )

                    // Draw Moon's orbital precessing nodes axis
                    val nodeRad = (result.nodeLongitude * PI / 180f).toFloat()
                    val nCos = cos(nodeRad)
                    val nSin = sin(nodeRad)
                    val nodeLineLength = size.width * 0.44f
                    drawLine(
                        color = NeonBlueDim.copy(alpha = 0.3f),
                        start = Offset(cx - nodeLineLength * nCos, cy - nodeLineLength * nSin),
                        end = Offset(cx + nodeLineLength * nCos, cy + nodeLineLength * nSin),
                        strokeWidth = 2f
                    )
                    
                    // Draw Ascending Node and Descending Node indicators
                    drawCircle(color = NeonBlue, radius = 3.dp.toPx(), center = Offset(cx + nodeLineLength * nCos, cy + nodeLineLength * nSin))
                    drawCircle(color = NeonBlueDim, radius = 3.dp.toPx(), center = Offset(cx - nodeLineLength * nCos, cy - nodeLineLength * nSin))

                    // Draw central Earth
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF336699), Color(0xFF113355)),
                            center = center,
                            radius = 12.dp.toPx()
                        ),
                        radius = 12.dp.toPx(),
                        center = center
                    )
                    drawCircle(color = Color(0xFF00CCFF).copy(alpha = 0.4f), radius = 12.dp.toPx(), center = center, style = Stroke(width = 1f))

                    // Draw Sun
                    val sunRad = (result.sunLongitude * PI / 180f).toFloat()
                    val sX = cx + (size.width * 0.38f) * cos(sunRad)
                    val sY = cy + (size.width * 0.38f) * sin(sunRad)
                    val sunCenter = Offset(sX, sY)

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFFFD700), Color(0xFFFF4500)),
                            center = sunCenter,
                            radius = 8.dp.toPx()
                        ),
                        radius = 8.dp.toPx(),
                        center = sunCenter
                    )
                    // Sun glow ring
                    drawCircle(
                        color = Color(0xFFFFD700).copy(alpha = 0.4f),
                        radius = 14.dp.toPx(),
                        center = sunCenter,
                        style = Stroke(width = 1.dp.toPx())
                    )

                    // Draw Moon shadow path (cone) projecting backward from Moon to Earth (or Earth to space)
                    val moonRad = (result.moonLongitude * PI / 180f).toFloat()
                    val mX = cx + (size.width * 0.18f) * cos(moonRad)
                    val mY = cy + (size.width * 0.18f) * sin(moonRad)
                    val moonCenter = Offset(mX, mY)

                    // Draw shadow cone if Moon is in front of the Sun (Solar Eclipse check) or opposite (Lunar Eclipse check)
                    // Visualizing the shadow projection line
                    val shadowAngle = sunRad + PI.toFloat() // opposite of Sun
                    val shadowEndX = cx + (size.width * 0.48f) * cos(shadowAngle)
                    val shadowEndY = cy + (size.width * 0.48f) * sin(shadowAngle)
                    
                    drawLine(
                        color = Color.Black.copy(alpha = 0.7f),
                        start = center,
                        end = Offset(shadowEndX, shadowEndY),
                        strokeWidth = 8.dp.toPx()
                    )

                    // Draw Moon
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(LightSteel, Color(0xFF4A4D50)),
                            center = moonCenter,
                            radius = 4.dp.toPx()
                        ),
                        radius = 4.dp.toPx(),
                        center = moonCenter
                    )
                    drawCircle(color = Color.Black, radius = 4.dp.toPx(), center = moonCenter, style = Stroke(width = 0.5f))
                }
            }

            // Fixed index marker needles pointing from top
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f

                // Top pointer (index line) for Date
                val datePointerPath = Path().apply {
                    moveTo(cx, 0f)
                    lineTo(cx - 8.dp.toPx(), 12.dp.toPx())
                    lineTo(cx + 8.dp.toPx(), 12.dp.toPx())
                    close()
                }
                drawPath(path = datePointerPath, color = AntiqueBrass)

                // Inner pointer for Time
                val timePointerPath = Path().apply {
                    moveTo(cx, 35.dp.toPx())
                    lineTo(cx - 6.dp.toPx(), 44.dp.toPx())
                    lineTo(cx + 6.dp.toPx(), 44.dp.toPx())
                    close()
                }
                drawPath(path = timePointerPath, color = BrushedCopper)
            }
        }

        // 3. Lower Control Row: Latitude Wheel, Year Wheel & LED Lamp Indicators
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Latitude Steering Wheel Dial
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "LATITUDE",
                    style = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = AntiqueBrass.copy(alpha = 0.7f)
                    )
                )
                
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(MediumIron)
                        .border(2.dp, AntiqueBrass, CircleShape)
                        .dialDrag(latDialState),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val center = Offset(cx, cy)
                        val r = size.width / 2f

                        // Outer rim
                        drawCircle(color = AntiqueBrass, radius = r - 4f, center = center, style = Stroke(width = 4f))

                        // Spoke cross
                        withTransform({
                            rotate(latDialState.angle, center)
                        }) {
                            drawLine(color = AntiqueBrass, start = Offset(cx, 4f), end = Offset(cx, size.height - 4f), strokeWidth = 3f)
                            drawLine(color = AntiqueBrass, start = Offset(4f, cy), end = Offset(size.width - 4f, cy), strokeWidth = 3f)
                        }

                        // Center bolt
                        drawCircle(color = CabinetDark, radius = r * 0.3f, center = center)
                        drawCircle(color = AntiqueBrass, radius = r * 0.3f, center = center, style = Stroke(width = 2f))
                    }
                }
                
                Text(
                    text = String.format("%.0f°%s", abs(latitude), if (latitude >= 0) "N" else "S"),
                    style = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = NixieOrange
                    )
                )
            }

            // Year Steering Wheel / Gear Dial
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "YEAR",
                    style = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = AntiqueBrass.copy(alpha = 0.7f)
                    )
                )
                
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(MediumIron)
                        .border(2.dp, AntiqueBrass, CircleShape)
                        .dialDrag(yearDialState),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val r = size.width / 2f

                        // Draw a steel gear in the center of the year selector
                        GearDrawer.run {
                            drawGear(
                                centerX = cx,
                                centerY = cy,
                                radius = r - 6.dp.toPx(),
                                rotationDegrees = yearDialState.angle,
                                teethCount = 16,
                                spokeCount = 4,
                                metalType = MetalType.STEEL
                            )
                        }

                        // Small tick marker at top of frame
                        drawCircle(color = AntiqueBrass, radius = 3.dp.toPx(), center = Offset(cx, 6.dp.toPx()))
                    }
                }
                
                Text(
                    text = year.toString(),
                    style = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = NixieOrange
                    )
                )
            }

            // LED Status Indicators
            Column(
                modifier = Modifier
                    .padding(start = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalAlignment = Alignment.End
            ) {
                IndicatorLamp(
                    label = "SOLAR",
                    isActive = result.isEclipse && result.eclipseType.isSolar,
                    glowColor = NixieOrange
                )
                IndicatorLamp(
                    label = "LUNAR",
                    isActive = result.isEclipse && !result.eclipseType.isSolar && result.eclipseType != EclipseType.NONE,
                    glowColor = NeonBlue
                )
                IndicatorLamp(
                    label = "TOTAL / ANNULAR",
                    isActive = result.isEclipse && (result.eclipseType == EclipseType.SOLAR_TOTAL || result.eclipseType == EclipseType.SOLAR_ANNULAR || result.eclipseType == EclipseType.LUNAR_TOTAL),
                    glowColor = NeonJade
                )
            }
        }

        // 4. Nixie Digital Calculations Console
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(CabinetSurface, RoundedCornerShape(12.dp))
                .border(2.dp, CabinetBorder, RoundedCornerShape(12.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Nixie Rows
            NixieRow(label = "DATE:", value = String.format("D-%03d Y-%04d", dayOfYear, year))
            NixieRow(
                label = "TYPE:", 
                value = when (result.eclipseType) {
                    EclipseType.NONE -> "NO ECLIPSE"
                    EclipseType.SOLAR_TOTAL -> "SLR TOTAL"
                    EclipseType.SOLAR_ANNULAR -> "SLR ANNUL"
                    EclipseType.SOLAR_PARTIAL -> "SLR PARTL"
                    EclipseType.LUNAR_TOTAL -> "LNR TOTAL"
                    EclipseType.LUNAR_PARTIAL -> "LNR PARTL"
                    EclipseType.LUNAR_PENUMBRAL -> "LNR PENUM"
                }
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    NixieRow(label = "MAG:", value = String.format("M-%.2f", result.magnitude))
                }
                Box(modifier = Modifier.weight(1f)) {
                    NixieRow(label = "PEAK:", value = result.peakTimeStr)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    NixieRow(label = "DUR:", value = String.format("%03d MIN", result.durationMinutes))
                }
                Box(modifier = Modifier.weight(1f)) {
                    NixieRow(label = "VIS:", value = String.format("V-%03d%%", (result.observerVisibility * 100).toInt()))
                }
            }
        }
    }
}

@Composable
fun IndicatorLamp(
    label: String,
    isActive: Boolean,
    glowColor: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = label,
            style = TextStyle(
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = AntiqueBrass.copy(alpha = 0.7f)
            )
        )
        Box(
            modifier = Modifier
                .size(14.dp)
                .clip(CircleShape)
                .background(
                    if (isActive) glowColor else glowColor.copy(alpha = 0.15f)
                )
                .border(
                    2.dp,
                    if (isActive) glowColor.copy(alpha = 0.8f) else CabinetBorder,
                    CircleShape
                )
                .drawBehind {
                    if (isActive) {
                        // Draw outer radial glow halo
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(glowColor.copy(alpha = 0.6f), Color.Transparent),
                                center = center,
                                radius = size.width * 1.5f
                            ),
                            radius = size.width * 1.5f
                        )
                    }
                }
        )
    }
}

@Composable
fun NixieRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = TextStyle(
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = AntiqueBrass.copy(alpha = 0.7f)
            )
        )
        NixieDisplay(text = value.uppercase())
    }
}
