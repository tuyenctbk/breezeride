package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MonospaceFont
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LeanAngleGauge(
    currentLeanAngle: Int,
    maxLeft: Int,
    maxRight: Int,
    modifier: Modifier = Modifier
) {
    val animatedAngle by animateFloatAsState(
        targetValue = currentLeanAngle.toFloat(),
        animationSpec = tween(durationMillis = 200),
        label = "leanAngleAnim"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(DarkSurface)
            .border(1.dp, SurfaceBorder, RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "LEAN ANGLE TELEMETRY",
                    style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    letterSpacing = 1.sp
                )
                Text(
                    text = if (currentLeanAngle < 0) "${abs(currentLeanAngle)}° LEFT" else if (currentLeanAngle > 0) "${currentLeanAngle}° RIGHT" else "0° UPRIGHT",
                    style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                    color = ElectricCyan,
                    fontFamily = MonospaceFont,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Horizon Arc Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxWidth().height(80.dp)) {
                    val cx = size.width / 2f
                    val cy = size.height - 10f
                    val radius = size.height * 0.85f

                    // Baseline horizon arc
                    for (deg in -50..50 step 10) {
                        val rad = Math.toRadians((deg - 90).toDouble())
                        val x1 = cx + (radius - 12) * cos(rad).toFloat()
                        val y1 = cy + (radius - 12) * sin(rad).toFloat()
                        val x2 = cx + radius * cos(rad).toFloat()
                        val y2 = cy + radius * sin(rad).toFloat()

                        val isCenter = deg == 0
                        drawLine(
                            color = if (isCenter) ElectricCyan else SurfaceBorder,
                            start = Offset(x1, y1),
                            end = Offset(x2, y2),
                            strokeWidth = if (isCenter) 3.dp.toPx() else 1.5.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }

                    // Bike Lean Needle
                    val needleRad = Math.toRadians((animatedAngle - 90).toDouble())
                    val nx = cx + (radius + 5) * cos(needleRad).toFloat()
                    val ny = cy + (radius + 5) * sin(needleRad).toFloat()

                    drawLine(
                        color = NeonGreen,
                        start = Offset(cx, cy),
                        end = Offset(nx, ny),
                        strokeWidth = 4.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Peak Lean Record Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "PEAK LEFT: ",
                        style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                    Text(
                        text = "${maxLeft}°",
                        style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                        color = ElectricCyan,
                        fontFamily = MonospaceFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "PEAK RIGHT: ",
                        style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                    Text(
                        text = "${maxRight}°",
                        style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                        color = ElectricCyan,
                        fontFamily = MonospaceFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}
