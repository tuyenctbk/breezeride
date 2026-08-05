package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AlertOrange
import com.example.ui.theme.AlertRed
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MonospaceFont
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.SurfaceBorder
import kotlin.math.roundToInt

@Composable
fun ProgressRing(
    progressRatio: Float, // 0.0f (brand new) to 1.0f (due now)
    size: Dp = 64.dp,
    strokeWidth: Dp = 6.dp,
    modifier: Modifier = Modifier
) {
    val clampedRatio = progressRatio.coerceIn(0f, 1f)
    val ringColor = when {
        clampedRatio > 0.90f -> AlertRed
        clampedRatio > 0.70f -> AlertOrange
        clampedRatio > 0.40f -> ElectricCyan
        else -> NeonGreen
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val strokePx = strokeWidth.toPx()
            val diameter = size.toPx() - strokePx
            val topLeft = Offset(strokePx / 2, strokePx / 2)
            val arcSize = Size(diameter, diameter)

            // Background Ring
            drawArc(
                color = SurfaceBorder,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            // Progress Ring
            drawArc(
                color = ringColor,
                startAngle = -90f,
                sweepAngle = 360f * clampedRatio,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }

        Text(
            text = "${(clampedRatio * 100).roundToInt()}%",
            style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
            color = ringColor,
            fontFamily = MonospaceFont,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp
        )
    }
}
