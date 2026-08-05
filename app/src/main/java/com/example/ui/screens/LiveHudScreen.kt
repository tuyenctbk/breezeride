package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MaintenanceComponentEntity
import com.example.domain.GhostState
import com.example.domain.RideMode
import com.example.domain.TelemetryState
import com.example.domain.WindSenseState
import com.example.ui.components.ComponentMileageWarningCard
import com.example.ui.components.LeanAngleGauge
import com.example.ui.components.LocationPermissionCard
import java.util.Locale
import kotlin.math.roundToInt
import com.example.ui.components.SpeedometerHUD
import com.example.ui.components.TacticalCard
import com.example.ui.theme.AlertOrange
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

import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.widthIn

@Composable
fun LiveHudScreen(
    telemetryState: TelemetryState,
    windSenseState: WindSenseState,
    ghostState: GhostState,
    onToggleRecording: () -> Unit,
    onRideModeSelected: (RideMode) -> Unit,
    onToggleUnits: () -> Unit,
    maintenanceComponents: List<MaintenanceComponentEntity> = emptyList(),
    currentOdometer: Double = 12850.0,
    onServiceComponent: ((Long) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(TotalBlack),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // Location Permission & Precision Status Card
            LocationPermissionCard()

            // Bike Component Mileage Threshold Warning Card (Room DB)
            ComponentMileageWarningCard(
                components = maintenanceComponents,
                currentOdometerMiles = currentOdometer,
                onServiceComponent = onServiceComponent
            )

            // Top Status Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Wind Sense Weather Badge
                Box(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .clip(RoundedCornerShape(12.dp))
                        .background(DarkSurface)
                        .border(1.dp, SurfaceBorder, RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Air,
                            contentDescription = "Wind Sense",
                            tint = ElectricCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        val tempStr = if (telemetryState.useMetric) {
                            "${((windSenseState.temperatureF - 32) * 5.0 / 9.0).roundToInt()}°C"
                        } else {
                            "${windSenseState.temperatureF}°F"
                        }
                        val windStr = if (telemetryState.useMetric) {
                            "${(windSenseState.windSpeedMph * 1.60934).roundToInt()}km/h"
                        } else {
                            "${windSenseState.windSpeedMph}mph"
                        }
                        Text(
                            text = "$tempStr • $windStr ${windSenseState.windDirectionCardinal}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextPrimary,
                            fontFamily = MonospaceFont,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // GPS Lock Status
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(DarkSurface)
                        .border(1.dp, SurfaceBorder, RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(NeonGreen)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "GPS LOCK ACTIVE",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonGreen,
                            fontFamily = MonospaceFont,
                            fontSize = 10.sp,
                            maxLines = 1
                        )
                    }
                }
            }

        // Title Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "BREEZERIDE HUD",
                    style = MaterialTheme.typography.titleMedium,
                    color = ElectricCyan,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp,
                    fontFamily = MonospaceFont
                )
                Text(
                    text = "Hobby, Health & Commute Assistant",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

            // Sleek unit switcher badge
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(DarkSurface)
                    .border(1.dp, SurfaceBorder, RoundedCornerShape(10.dp))
                    .clickable { onToggleUnits() }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag("toggle_units_button")
            ) {
                Text(
                    text = if (telemetryState.useMetric) "SI (METRIC)" else "US (IMPERIAL)",
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricCyan,
                    fontFamily = MonospaceFont,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // 1. RIDE PURPOSE SELECTOR (Commute, Countryside, Lite Exercise, daily leisure spin)
        TacticalCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "SELECT RIDE PURPOSE / MODE",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    fontFamily = MonospaceFont,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RideMode.values().forEach { mode ->
                        val isSelected = telemetryState.currentRideMode == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) ElectricCyan else DarkSurface)
                                .border(1.dp, if (isSelected) ElectricCyan else SurfaceBorder, RoundedCornerShape(10.dp))
                                .clickable { onRideModeSelected(mode) }
                                .padding(vertical = 10.dp, horizontal = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = when (mode) {
                                        RideMode.COMMUTE_WORK_SCHOOL -> "🏫 COMMUTE"
                                        RideMode.LEISURE_EXPLORER -> "🌳 SCENIC"
                                        RideMode.LITE_EXERCISE -> "⚡ CARDIO"
                                        RideMode.DAILY_COMMUTE -> "🚴 SPIN"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) OnAccentColor else TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = MonospaceFont,
                                    fontSize = 8.sp
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "${telemetryState.currentRideMode.label}: ${telemetryState.currentRideMode.desc}",
                    style = MaterialTheme.typography.bodySmall,
                    color = ElectricCyan,
                    fontSize = 11.sp
                )
            }
        }

        // Main Speedometer HUD (Cadence/Pedal cadence and comfortable hobbyist ranges)
        SpeedometerHUD(
            speedMph = telemetryState.currentSpeedMph,
            maxSpeedMph = telemetryState.maxSpeedMph,
            avgSpeedMph = telemetryState.avgSpeedMph,
            rpm = telemetryState.rpm,
            gear = telemetryState.currentGear,
            useMetric = telemetryState.useMetric
        )

        // 2. HEALTH & COMMUTE ECO-BENEFITS PANEL (Proactively added for exquisite hobbyist value!)
        TacticalCard {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "HEALTH & GREEN IMPACT",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        fontFamily = MonospaceFont,
                        fontWeight = FontWeight.Bold
                    )
                    
                    // Active Heart Rate Indicator
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "Pulse",
                            tint = Color.Red,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${telemetryState.heartRateBpm} BPM",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextPrimary,
                            fontFamily = MonospaceFont,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Calories Card
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(DarkSurface)
                            .border(1.dp, SurfaceBorder, RoundedCornerShape(12.dp))
                            .padding(10.dp)
                    ) {
                        Column {
                            Text("CALORIES BURNED", fontSize = 9.sp, color = TextMuted, fontFamily = MonospaceFont)
                            Text(
                                text = "${String.format(Locale.US, "%.1f", telemetryState.caloriesBurned)} kcal",
                                style = MaterialTheme.typography.titleMedium,
                                color = NeonGreen,
                                fontFamily = MonospaceFont,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "≈ ${(telemetryState.caloriesBurned / 70.0).toInt()} mins walking",
                                fontSize = 9.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    // CO2 Offset Card
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(DarkSurface)
                            .border(1.dp, SurfaceBorder, RoundedCornerShape(12.dp))
                            .padding(10.dp)
                    ) {
                        Column {
                            Text("CO2 EMISSIONS SAVED", fontSize = 9.sp, color = TextMuted, fontFamily = MonospaceFont)
                            Text(
                                text = "${String.format(Locale.US, "%.3f", telemetryState.co2SavedKg)} kg",
                                style = MaterialTheme.typography.titleMedium,
                                color = ElectricCyan,
                                fontFamily = MonospaceFont,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "≈ ${String.format(Locale.US, "%.1f", telemetryState.co2SavedKg * 1000)}g gas offset",
                                fontSize = 9.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }

                // Heart rate zones
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceCard)
                        .padding(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Cardio Zone: ${telemetryState.heartRateZone}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Active: ${telemetryState.activeMinutes} mins",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonGreen,
                            fontFamily = MonospaceFont
                        )
                    }
                }
            }
        }

        // Gentle Ride Balance & Lean Angle Check (Softened for hobbyists!)
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "SAFE RIDING BALANCE CHECK",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                fontFamily = MonospaceFont,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            LeanAngleGauge(
                currentLeanAngle = telemetryState.currentLeanAngle,
                maxLeft = telemetryState.maxLeanAngleLeft,
                maxRight = telemetryState.maxLeanAngleRight
            )
        }

        // Turn-by-Turn Nav & Pace Coach Overlay
        TacticalCard {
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
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(ElectricCyan.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Navigation,
                            contentDescription = "Turn Instruction",
                            tint = ElectricCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    val turnDistanceStr = if (telemetryState.useMetric) {
                        "${(telemetryState.distanceToTurnFt * 0.3048).roundToInt()} m"
                    } else {
                        "${telemetryState.distanceToTurnFt} ft"
                    }
                    Column {
                        Text(
                            text = "In $turnDistanceStr: Sharp Left to Country Orchard",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "SAFE SCENIC ROUTE: ${telemetryState.activeRouteName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                            fontSize = 10.sp
                        )
                    }
                }

                // Pace Coach Comfort Target Delta Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (ghostState.deltaSeconds <= 0) NeonGreen.copy(alpha = 0.2f) else AlertOrange.copy(alpha = 0.2f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (ghostState.deltaSeconds <= 0) "PACE -${String.format(Locale.US, "%.1f", Math.abs(ghostState.deltaSeconds))}s" else "PACE +${String.format(Locale.US, "%.1f", ghostState.deltaSeconds)}s",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (ghostState.deltaSeconds <= 0) NeonGreen else AlertOrange,
                        fontFamily = MonospaceFont,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Live Ride Recording Floating Action Bar
        TacticalCard(backgroundColor = DarkSurface) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (telemetryState.isRecording) "RIDE RECORDING ACTIVE" else "READY TO SPIN",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (telemetryState.isRecording) NeonGreen else TextMuted,
                            fontFamily = MonospaceFont
                        )
                        val distVal = if (telemetryState.useMetric) telemetryState.distanceMiles * 1.60934 else telemetryState.distanceMiles
                        val distUnit = if (telemetryState.useMetric) "KM" else "MI"
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${String.format(Locale.US, "%.2f", distVal)} $distUnit",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary,
                                fontFamily = MonospaceFont,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "${telemetryState.rideTimeSeconds / 60}m ${telemetryState.rideTimeSeconds % 60}s",
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextSecondary,
                                fontFamily = MonospaceFont
                            )
                        }
                    }

                    Button(
                        onClick = onToggleRecording,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("toggle_ride_recording"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (telemetryState.isRecording) AlertOrange else ElectricCyan,
                            contentColor = OnAccentColor
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            imageVector = if (telemetryState.isRecording) Icons.Default.Stop else Icons.Default.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (telemetryState.isRecording) "STOP RIDE" else "START RIDE",
                            fontWeight = FontWeight.Black,
                            fontFamily = MonospaceFont,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(80.dp))
    }
}
}
