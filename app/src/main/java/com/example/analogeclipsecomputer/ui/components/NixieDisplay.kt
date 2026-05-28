package com.example.analogeclipsecomputer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.analogeclipsecomputer.ui.theme.AntiqueBrass
import com.example.analogeclipsecomputer.ui.theme.CabinetBorder
import com.example.analogeclipsecomputer.ui.theme.CabinetDark
import com.example.analogeclipsecomputer.ui.theme.GlassHighlight
import com.example.analogeclipsecomputer.ui.theme.NixieGlow
import com.example.analogeclipsecomputer.ui.theme.NixieOrange
import com.example.analogeclipsecomputer.ui.theme.NixieOrangeDim

@Composable
fun NixieTube(
    char: Char,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .width(36.dp)
            .height(60.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(CabinetDark)
            .border(1.5.dp, CabinetBorder, RoundedCornerShape(6.dp))
            .drawBehind {
                // 1. Draw a faint background cathode grid mesh (horizontal lines)
                val gridColor = Color(0x1FAD5D2D)
                val spacing = 4.dp.toPx()
                var y = 0f
                while (y < size.height) {
                    drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                    y += spacing
                }

                // 2. Draw a gorgeous vertical orange reflection inside the glass
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            NixieOrange.copy(alpha = 0.05f),
                            NixieOrange.copy(alpha = 0.15f),
                            Color.Transparent
                        ),
                        startX = 0f,
                        endX = size.width
                    ),
                    topLeft = Offset(0f, 0f),
                    size = size
                )

                // 3. Highlight reflection on the glass surface
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(GlassHighlight, Color.Transparent),
                        startY = 0f,
                        endY = size.height * 0.4f
                    )
                )
                
                // Fine left-side reflection
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(GlassHighlight.copy(alpha = 0.4f), Color.Transparent),
                        startX = 0f,
                        endX = size.width * 0.15f
                    )
                )
            },
        contentAlignment = Alignment.Center
    ) {
        // Background unlit cathode stacked numbers (gives realistic depth)
        if (char.isDigit()) {
            Text(
                text = "8",
                style = TextStyle(
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 32.sp,
                    color = NixieOrangeDim.copy(alpha = 0.08f),
                    textAlign = TextAlign.Center
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Active glowing neon number
        Text(
            text = char.toString(),
            style = TextStyle(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp,
                color = NixieOrange,
                shadow = Shadow(
                    color = NixieGlow,
                    offset = Offset(0f, 0f),
                    blurRadius = 16f
                ),
                textAlign = TextAlign.Center
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun NixieDisplay(
    text: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .background(Color(0xFF070504), RoundedCornerShape(8.dp))
            .border(2.dp, AntiqueBrass.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
            .padding(6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (char in text) {
            NixieTube(char = char)
        }
    }
}
