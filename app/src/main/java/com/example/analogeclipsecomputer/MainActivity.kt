package com.example.analogeclipsecomputer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    eclipseViewModel: EclipseViewModel, // Kept for future Eclipse tab re-enablement
    temperatureViewModel: TemperatureViewModel
) {
    // Pure Temperature mode only (Eclipse code preserved for future)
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
        // Cabinet Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .background(CabinetDark)
                .border(1.dp, CabinetBorder, RoundedCornerShape(8.dp))
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "ANALOGUE THERMO-ENGINE",
                style = TextStyle(
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = AntiqueBrass,
                    letterSpacing = 2.sp
                )
            )
            
            Spacer(modifier = Modifier.weight(1f))
            
            Text(
                text = "ANALOGUE ONLY",
                style = TextStyle(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = Color(0xFF8B7355)
                )
            )
        }

        TemperatureScreen(
            viewModel = temperatureViewModel,
            modifier = Modifier.weight(1f)
        )
    }
}