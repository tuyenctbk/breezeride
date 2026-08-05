package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MaintenanceComponentEntity
import com.example.ui.theme.AlertOrange
import com.example.ui.theme.AlertRed
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MonospaceFont
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.OnAccentColor
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.abs

/**
 * Dedicated UI Component displaying a tactical warning if any bike component's usage
 * exceeds its predefined mileage threshold stored in the Room database.
 */
@Composable
fun ComponentMileageWarningCard(
    components: List<MaintenanceComponentEntity>,
    currentOdometerMiles: Double,
    onServiceComponent: ((Long) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    // Calculate overdue components (usage >= serviceIntervalMiles)
    val overdueComponents = remember(components, currentOdometerMiles) {
        components.filter { comp ->
            val usage = (currentOdometerMiles - comp.lastServiceOdometerMiles).coerceAtLeast(0.0)
            usage >= comp.serviceIntervalMiles
        }
    }

    // Calculate components approaching threshold (within 15% or 100 miles)
    val approachingComponents = remember(components, currentOdometerMiles) {
        components.filter { comp ->
            val usage = (currentOdometerMiles - comp.lastServiceOdometerMiles).coerceAtLeast(0.0)
            val remaining = comp.serviceIntervalMiles - usage
            remaining > 0 && remaining <= minOf(100.0, comp.serviceIntervalMiles * 0.15)
        }
    }

    var isExpanded by remember { mutableStateOf(true) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("component_mileage_warning_container"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (overdueComponents.isNotEmpty()) {
            // HIGH PRIORITY WARNING CARD
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("component_warning_card_overdue"),
                shape = RoundedCornerShape(16.dp),
                color = SurfaceCard,
                border = androidx.compose.foundation.BorderStroke(1.5.dp, AlertRed)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    // Header Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(AlertRed.copy(alpha = 0.2f), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Warning,
                                    contentDescription = "Warning",
                                    tint = AlertRed,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column {
                                Text(
                                    text = "MILEAGE THRESHOLD EXCEEDED",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = AlertRed,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = MonospaceFont
                                )
                                Text(
                                    text = "${overdueComponents.size} component(s) exceed Room DB mileage limit",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .background(AlertRed.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "ACTION REQ",
                                style = MaterialTheme.typography.labelSmall,
                                color = AlertRed,
                                fontFamily = MonospaceFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Detail list of overdue components
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        overdueComponents.forEach { comp ->
                            val usage = (currentOdometerMiles - comp.lastServiceOdometerMiles).coerceAtLeast(0.0)
                            val threshold = comp.serviceIntervalMiles
                            val exceededBy = usage - threshold
                            val progress = (usage / threshold).coerceIn(1.0, 2.0).toFloat()

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("overdue_item_${comp.id}"),
                                shape = RoundedCornerShape(10.dp),
                                color = AlertRed.copy(alpha = 0.08f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, AlertRed.copy(alpha = 0.4f))
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = comp.name,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = TextPrimary,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = MonospaceFont,
                                                fontSize = 13.sp
                                            )
                                            Text(
                                                text = "${comp.category} • Predefined DB Limit: ${threshold.toInt()} mi",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextMuted,
                                                fontSize = 10.sp
                                            )
                                        }

                                        Button(
                                            onClick = { onServiceComponent?.invoke(comp.id) },
                                            modifier = Modifier
                                                .height(32.dp)
                                                .testTag("service_button_${comp.id}"),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = AlertRed,
                                                contentColor = OnAccentColor
                                            ),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Build,
                                                contentDescription = null,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "RESET THRESHOLD",
                                                fontFamily = MonospaceFont,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.sp
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    LinearProgressIndicator(
                                        progress = { 1.0f },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(5.dp)
                                            .clip(RoundedCornerShape(3.dp)),
                                        color = AlertRed,
                                        trackColor = AlertRed.copy(alpha = 0.2f)
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Usage: ${usage.toInt()} mi / ${threshold.toInt()} mi",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary,
                                            fontSize = 10.sp,
                                            fontFamily = MonospaceFont
                                        )
                                        Text(
                                            text = "EXCEEDED BY ${exceededBy.toInt()} MI",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = AlertRed,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp,
                                            fontFamily = MonospaceFont
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else if (approachingComponents.isNotEmpty()) {
            // CAUTION CARD: DUE SOON
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("component_warning_card_approaching"),
                shape = RoundedCornerShape(16.dp),
                color = SurfaceCard,
                border = androidx.compose.foundation.BorderStroke(1.dp, AlertOrange.copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier
                        .padding(14.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .background(AlertOrange.copy(alpha = 0.2f), RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ReportProblem,
                                contentDescription = "Approaching Limit",
                                tint = AlertOrange,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column {
                            Text(
                                text = "MAINTENANCE DUE SOON",
                                style = MaterialTheme.typography.titleSmall,
                                color = AlertOrange,
                                fontWeight = FontWeight.Bold,
                                fontFamily = MonospaceFont,
                                fontSize = 12.sp
                            )
                            Text(
                                text = "${approachingComponents.firstOrNull()?.name ?: "Component"} approaching Room DB threshold",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .background(AlertOrange.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "DUE SOON",
                            style = MaterialTheme.typography.labelSmall,
                            color = AlertOrange,
                            fontFamily = MonospaceFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        } else {
            // OK STATUS CARD
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("component_warning_card_ok"),
                shape = RoundedCornerShape(12.dp),
                color = SurfaceCard,
                border = androidx.compose.foundation.BorderStroke(1.dp, SurfaceBorder)
            ) {
                Row(
                    modifier = Modifier
                        .padding(12.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "All Good",
                            tint = NeonGreen,
                            modifier = Modifier.size(18.dp)
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = "BIKE COMPONENTS WITHIN THRESHOLDS",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontFamily = MonospaceFont,
                            fontSize = 11.sp
                        )
                    }

                    Box(
                        modifier = Modifier
                            .background(NeonGreen.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "${components.size} DB TRACKED",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonGreen,
                            fontFamily = MonospaceFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp
                        )
                    }
                }
            }
        }
    }
}
