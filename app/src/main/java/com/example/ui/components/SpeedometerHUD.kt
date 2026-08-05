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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AlertOrange
import com.example.ui.theme.AlertRed
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MonospaceFont
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.OnAccentColor
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TotalBlack
import kotlin.math.roundToInt

@Composable
fun SpeedometerHUD(
    speedMph: Double,
    maxSpeedMph: Double,
    avgSpeedMph: Double,
    rpm: Int,
    gear: String,
    useMetric: Boolean = false,
    modifier: Modifier = Modifier
) {
    val displaySpeed = if (useMetric) (speedMph * 1.60934).roundToInt() else speedMph.roundToInt()
    val displayMaxSpeed = if (useMetric) (maxSpeedMph * 1.60934).roundToInt() else maxSpeedMph.roundToInt()
    val displayAvgSpeed = if (useMetric) (avgSpeedMph * 1.60934).roundToInt() else avgSpeedMph.roundToInt()
    val speedLabel = if (useMetric) "KM/H" else "MPH"

    val animatedRpmProgress by animateFloatAsState(
        targetValue = (rpm / 12000f).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 250),
        label = "rpmProgress"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(DarkSurface, TotalBlack)
                )
            )
            .border(1.dp, SurfaceBorder, RoundedCornerShape(24.dp))
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Tachometer RPM Gauge Arc Canvas
            Box(
                modifier = Modifier.size(240.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(230.dp)) {
                    val strokeWidth = 14.dp.toPx()
                    val diameter = size.minDimension - strokeWidth
                    val topLeft = Offset(strokeWidth / 2, strokeWidth / 2)
                    val arcSize = Size(diameter, diameter)

                    // Track Arc (135° start, 270° sweep)
                    drawArc(
                        color = SurfaceBorder,
                        startAngle = 135f,
                        sweepAngle = 270f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )

                    // Active RPM Arc
                    val activeColor = when {
                        animatedRpmProgress > 0.85f -> AlertRed
                        animatedRpmProgress > 0.65f -> AlertOrange
                        else -> ElectricCyan
                    }

                    drawArc(
                        color = activeColor,
                        startAngle = 135f,
                        sweepAngle = 270f * animatedRpmProgress,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }

                // Center Speed Display
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "$displaySpeed",
                        style = androidx.compose.material3.MaterialTheme.typography.displayLarge,
                        color = ElectricCyan,
                        fontSize = 68.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = MonospaceFont
                    )
                    Text(
                        text = speedLabel,
                        style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        fontSize = 13.sp,
                        letterSpacing = 2.sp
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Gear Indicator Pill
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (gear == "N") SurfaceCard else ElectricCyan)
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "GEAR $gear",
                            style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                            color = if (gear == "N") TextPrimary else OnAccentColor,
                            fontWeight = FontWeight.Bold,
                            fontFamily = MonospaceFont,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // RPM and Telemetry Readouts
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // RPM Counter
                Column(horizontalAlignment = Alignment.Start) {
                    Text(
                        text = "ENGINE RPM",
                        style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        fontSize = 10.sp
                    )
                    Text(
                        text = "$rpm",
                        style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        fontFamily = MonospaceFont,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Max Speed
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "TOP SPEED",
                        style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        fontSize = 10.sp
                    )
                    Text(
                        text = "$displayMaxSpeed $speedLabel",
                        style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                        color = NeonGreen,
                        fontFamily = MonospaceFont,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Avg Speed
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "AVG SPEED",
                        style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        fontSize = 10.sp
                    )
                    Text(
                        text = "$displayAvgSpeed $speedLabel",
                        style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                        color = TextSecondary,
                        fontFamily = MonospaceFont,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
