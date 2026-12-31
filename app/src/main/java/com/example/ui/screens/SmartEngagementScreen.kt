package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material3.LinearProgressIndicator
import com.example.data.MaintenanceComponentEntity
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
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
import com.example.domain.AdMobManager
import com.example.domain.EngagementState
import com.example.domain.SmartEngagementEngine
import com.example.domain.UpdateSeverity
import com.example.ui.components.AdMobBannerView
import com.example.ui.components.ComponentMileageWarningCard
import com.example.ui.components.TacticalCard
import com.example.ui.theme.AlertOrange
import com.example.ui.theme.AlertRed
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TotalBlack
import com.example.ui.theme.OnAccentColor
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.widthIn

private val MonospaceFont = FontFamily.Monospace

@Composable
fun SmartEngagementScreen(
    engine: SmartEngagementEngine,
    adMobManager: AdMobManager? = null,
    maintenanceComponents: List<MaintenanceComponentEntity> = emptyList(),
    onServiceComponent: ((Long) -> Unit)? = null,
    currentOdometer: Double = 12850.0,
    modifier: Modifier = Modifier
) {
    val state by engine.state.collectAsState()

    var customSimulatedVersion by remember { mutableStateOf("2.3.0") }
    var customSimulatedNotes by remember { mutableStateOf("• High-speed telemetry smoothing\n• Added Bluetooth HUD helmet display link") }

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

            // Title Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f, fill = false)) {
                    Text(
                        text = "SMART ENGAGEMENT ENGINE",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        fontFamily = MonospaceFont,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "INTELLIGENT TRIGGER & SUGGESTION MATRIX",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan,
                        fontFamily = MonospaceFont,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                OutlinedButton(
                    onClick = { engine.resetEngagementData() },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AlertOrange),
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, AlertOrange.copy(alpha = 0.5f)),
                    modifier = Modifier.testTag("reset_engagement_data_button")
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("RESET", fontSize = 10.sp, fontFamily = MonospaceFont, fontWeight = FontWeight.Bold)
                }
            }

        // 3-Way Theme Selection Card
        TacticalCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "BREEZERIDE THEME SELECTION",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    fontFamily = MonospaceFont
                )
                
                Text(
                    text = "Select your preferred visual style. BreezeRide supports high-contrast Light Theme, OLED Dark Theme, or automatic System synchronization.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    fontSize = 11.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val context = androidx.compose.ui.platform.LocalContext.current
                    val currentMode = com.example.ui.theme.AppThemeManager.currentThemeMode
                    
                    com.example.ui.theme.ThemeMode.values().forEach { mode ->
                        val isSelected = currentMode == mode
                        Button(
                            onClick = {
                                com.example.ui.theme.AppThemeManager.updateThemeMode(context, mode)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSelected) ElectricCyan else SurfaceCard,
                                contentColor = if (isSelected) OnAccentColor else TextPrimary
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .testTag("theme_button_${mode.name.lowercase()}"),
                            border = if (!isSelected) androidx.compose.foundation.BorderStroke(1.dp, SurfaceBorder) else null
                        ) {
                            Text(
                                text = mode.name,
                                fontSize = 11.sp,
                                fontFamily = MonospaceFont,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Live Metric Telemetry Summary
        TacticalCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "ALGORITHM METRICS & COOL-OFF HISTORY",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    fontFamily = MonospaceFont
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MetricBox("TOTAL RIDES", "${state.totalRidesCount}", ElectricCyan)
                    MetricBox("TOTAL DISTANCE", "${String.format("%.1f", state.totalDistanceMiles)} mi", ElectricCyan)
                    MetricBox("PEAK LEAN", "${state.maxLeanAngleEver}°", NeonGreen)
                    MetricBox("GHOST PBs", "${state.ghostPbCount}", AlertOrange)
                }
            }
        }

        // 1. RATE 5 STARS SUGGESTION ALGORITHM CARD
        TacticalCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(AlertOrange.copy(alpha = 0.2f), RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Star, contentDescription = null, tint = AlertOrange, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("1. Rate This App Suggestion", style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                            Text("Triggered by ride delight score (Lean angle, distance, PBs)", style = MaterialTheme.typography.bodySmall, color = TextSecondary, fontSize = 11.sp)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .background(
                                color = if (state.hasRated) NeonGreen.copy(alpha = 0.2f) else ElectricCyan.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (state.hasRated) "RATED ✅" else if (state.neverRateAgain) "MUTED 🔕" else "READY ⚡",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (state.hasRated) NeonGreen else ElectricCyan,
                            fontFamily = MonospaceFont,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                RuleRow("Delight Threshold", "Lean >= 25° OR Ride >= 2.0 mi OR Ghost PB")
                RuleRow("Cool-off Period", "7 Days minimum between prompts (Max 3 Lifetime)")
                RuleRow("Lifetime Prompt Count", "${state.ratePromptCount} / 3 Prompts Used")

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = { engine.triggerManualRatePrompt() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .testTag("test_rate_prompt_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = AlertOrange, contentColor = OnAccentColor),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Filled.Star, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("SIMULATE RIDE DELIGHT RATE PROMPT", fontFamily = MonospaceFont, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
        }

        // 2. SHARE APP SUGGESTION ALGORITHM CARD
        TacticalCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(NeonGreen.copy(alpha = 0.2f), RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = null, tint = NeonGreen, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("2. Share App & Achievement", style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                            Text("Triggered on telemetry trophies & Ghost PB records", style = MaterialTheme.typography.bodySmall, color = TextSecondary, fontSize = 11.sp)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .background(NeonGreen.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("ACTIVE 🏁", style = MaterialTheme.typography.labelSmall, color = NeonGreen, fontFamily = MonospaceFont, fontWeight = FontWeight.Bold)
                    }
                }

                RuleRow("Trigger Milestones", "Lean >= 32° | Distance >= 10 mi | Ghost Record")
                RuleRow("Cool-off Period", "5 Days between automated share prompts")

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = { engine.triggerManualSharePrompt() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .testTag("test_share_prompt_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = OnAccentColor),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("SIMULATE TELEMETRY TROPHY SHARE", fontFamily = MonospaceFont, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
        }

        // 3. CHECK & SUGGEST UPDATE ALGORITHM CARD
        TacticalCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(ElectricCyan.copy(alpha = 0.2f), RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.SystemUpdate, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("3. Smart Update Suggestion", style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                            Text("Background auto-check for optional vs critical patches", style = MaterialTheme.typography.bodySmall, color = TextSecondary, fontSize = 11.sp)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .background(
                                color = if (state.remoteLatestVersionCode > state.currentVersionCode) AlertOrange.copy(alpha = 0.2f) else SurfaceBorder,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (state.remoteLatestVersionCode > state.currentVersionCode) "UPDATE READY 🚀" else "UP TO DATE ✅",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (state.remoteLatestVersionCode > state.currentVersionCode) AlertOrange else TextSecondary,
                            fontFamily = MonospaceFont,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                RuleRow("Installed Version", "v${state.currentVersion} (Code: ${state.currentVersionCode})")
                RuleRow("Remote Latest Version", "v${state.remoteLatestVersion} (Code: ${state.remoteLatestVersionCode})")
                RuleRow("Severity Mode", "${state.remoteUpdateSeverity}")

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { engine.triggerManualUpdatePrompt(UpdateSeverity.OPTIONAL) },
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .testTag("test_optional_update_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = OnAccentColor),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("OPTIONAL v2.1.0", fontFamily = MonospaceFont, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                    }

                    Button(
                        onClick = { engine.triggerManualUpdatePrompt(UpdateSeverity.CRITICAL) },
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .testTag("test_critical_update_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = AlertRed, contentColor = OnAccentColor),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("CRITICAL v2.2.0", fontFamily = MonospaceFont, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Custom Remote Version Simulator Input
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceCard)
                        .padding(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("REMOTE VERSION SIMULATOR", style = MaterialTheme.typography.labelSmall, color = TextMuted, fontFamily = MonospaceFont)

                        OutlinedTextField(
                            value = customSimulatedVersion,
                            onValueChange = { customSimulatedVersion = it },
                            label = { Text("Simulate Remote Version (e.g. 2.5.0)") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ElectricCyan,
                                unfocusedBorderColor = SurfaceBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("simulated_version_input")
                        )

                        Button(
                            onClick = {
                                val code = customSimulatedVersion.replace(".", "").toIntOrNull() ?: 250
                                engine.simulateRemoteUpdate(
                                    version = customSimulatedVersion,
                                    versionCode = code,
                                    severity = UpdateSeverity.OPTIONAL,
                                    notes = customSimulatedNotes
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(38.dp)
                                .testTag("apply_simulated_remote_version_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = SurfaceBorder, contentColor = TextPrimary),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("PUSH REMOTE VERSION UPDATE", fontFamily = MonospaceFont, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 4. BIKE MAINTENANCE DISTANCE NOTIFICATION MATRIX CARD
        TacticalCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(AlertOrange.copy(alpha = 0.2f), RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Build, contentDescription = null, tint = AlertOrange, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("4. Bike Maintenance Distance Trigger", style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                            Text("Automatic distance-based component service alerts", style = MaterialTheme.typography.bodySmall, color = TextSecondary, fontSize = 11.sp)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .background(AlertOrange.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "ODOMETER: ${currentOdometer.toInt()} MI",
                            style = MaterialTheme.typography.labelSmall,
                            color = AlertOrange,
                            fontFamily = MonospaceFont,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                RuleRow("Trigger Condition", "Alerts when component service remaining distance <= 100 miles or <= 15%")
                RuleRow("System Notification", "Posts high-priority system shade notification + HUD overlay modal")

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = { engine.triggerManualMaintenanceAlert() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .testTag("test_maintenance_alert_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = AlertOrange, contentColor = OnAccentColor),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Filled.Build, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("TRIGGER SIMULATED MAINTENANCE NOTIFICATION", fontFamily = MonospaceFont, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }

                if (maintenanceComponents.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))

                    // Tactical Mileage Threshold Warning Component (Room Database)
                    ComponentMileageWarningCard(
                        components = maintenanceComponents,
                        currentOdometerMiles = currentOdometer,
                        onServiceComponent = onServiceComponent
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("TRACKED BIKE COMPONENTS & SERVICE INTERVALS:", style = MaterialTheme.typography.labelSmall, color = TextMuted, fontFamily = MonospaceFont)

                    maintenanceComponents.forEach { comp ->
                        val nextService = comp.lastServiceOdometerMiles + comp.serviceIntervalMiles
                        val remaining = nextService - currentOdometer
                        val isOverdue = remaining <= 0
                        val isApproaching = remaining <= minOf(100.0, comp.serviceIntervalMiles * 0.15)
                        val badgeColor = if (isOverdue) AlertRed else if (isApproaching) AlertOrange else NeonGreen
                        val badgeText = if (isOverdue) "OVERDUE" else if (isApproaching) "DUE SOON" else "OK"
                        val progress = ((comp.serviceIntervalMiles - remaining.coerceAtLeast(0.0)) / comp.serviceIntervalMiles).coerceIn(0.0, 1.0).toFloat()

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = SurfaceCard,
                            border = androidx.compose.foundation.BorderStroke(1.dp, SurfaceBorder)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(comp.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary, fontWeight = FontWeight.Bold, fontFamily = MonospaceFont)
                                        Text("${comp.category} • Every ${comp.serviceIntervalMiles.toInt()} mi", style = MaterialTheme.typography.bodySmall, color = TextMuted, fontSize = 11.sp)
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .background(badgeColor.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(badgeText, style = MaterialTheme.typography.labelSmall, color = badgeColor, fontFamily = MonospaceFont, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                        }

                                        Spacer(modifier = Modifier.width(6.dp))

                                        OutlinedButton(
                                            onClick = { onServiceComponent?.invoke(comp.id) },
                                            modifier = Modifier.height(30.dp),
                                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp),
                                            shape = RoundedCornerShape(6.dp),
                                            border = androidx.compose.foundation.BorderStroke(1.dp, badgeColor)
                                        ) {
                                            Text("SERVICE", fontSize = 9.sp, color = badgeColor, fontFamily = MonospaceFont, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(2.dp)),
                                    color = badgeColor,
                                    trackColor = SurfaceBorder
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Last service: ${comp.lastServiceOdometerMiles.toInt()} mi", style = MaterialTheme.typography.bodySmall, color = TextMuted, fontSize = 10.sp)
                                    Text(
                                        if (isOverdue) "${kotlin.math.abs(remaining).toInt()} mi overdue" else "${remaining.toInt()} mi left",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = badgeColor,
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

        // 5. FIREBASE REMOTE CONFIG & ADMOB MONETIZATION (UX FIRST)
        if (adMobManager != null) {
            val adConfig by adMobManager.configState.collectAsState()

            TacticalCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(NeonGreen.copy(alpha = 0.2f), RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = NeonGreen, modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("4. Firebase & AdMob (UX First)", style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                                Text("Dynamic Remote Config toggles & safety rules", style = MaterialTheme.typography.bodySmall, color = TextSecondary, fontSize = 11.sp)
                            }
                        }

                        Box(
                            modifier = Modifier
                                .background(
                                    color = if (adConfig.isPremiumUnlocked) NeonGreen.copy(alpha = 0.2f) else AlertOrange.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (adConfig.isPremiumUnlocked) "PREMIUM UNLOCKED 🎁" else "FREE TIER ⚡",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (adConfig.isPremiumUnlocked) NeonGreen else AlertOrange,
                                fontFamily = MonospaceFont,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    RuleRow("UX Safeguard #1", "No Ads During Riding or Live HUD Telemetry")
                    RuleRow("UX Safeguard #2", "No Ads During SOS Emergency Sensors")
                    RuleRow("Min Ride Duration for Ad", "${adConfig.minRideTimeForAdSec}s")
                    RuleRow("Interstitial Cooldown", "${adConfig.interstitialCooldownSec}s")

                    Spacer(modifier = Modifier.height(4.dp))

                    // AdMob Banner Preview
                    AdMobBannerView(configState = adConfig)

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                adMobManager.evaluatePostRideInterstitial(
                                    rideDurationSec = 240,
                                    distanceMiles = 8.5,
                                    isRidingActive = false,
                                    isSosActive = false
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .testTag("test_interstitial_ad_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = OnAccentColor),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("TEST INTERSTITIAL", fontFamily = MonospaceFont, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                        }

                        Button(
                            onClick = { adMobManager.promptRewardedAd() },
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .testTag("test_rewarded_ad_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = OnAccentColor),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("REWARDED AD 🎁", fontFamily = MonospaceFont, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                        }
                    }

                    // Remote Config Live Toggle Switches
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurfaceCard)
                            .padding(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("FIREBASE REMOTE CONFIG TOGGLES", style = MaterialTheme.typography.labelSmall, color = TextMuted, fontFamily = MonospaceFont)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Enable Banner Ads", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                                Switch(
                                    checked = adConfig.enableBannerAds,
                                    onCheckedChange = { checked ->
                                        adMobManager.updateRemoteConfigSimulated(
                                            enableBanner = checked,
                                            enableInterstitial = adConfig.enableInterstitialAds,
                                            enableRewarded = adConfig.enableRewardedAds,
                                            minRideSec = adConfig.minRideTimeForAdSec,
                                            cooldownSec = adConfig.interstitialCooldownSec
                                        )
                                    },
                                    colors = SwitchDefaults.colors(checkedThumbColor = NeonGreen),
                                    modifier = Modifier.testTag("toggle_banner_ads_switch")
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Enable Interstitial Ads", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                                Switch(
                                    checked = adConfig.enableInterstitialAds,
                                    onCheckedChange = { checked ->
                                        adMobManager.updateRemoteConfigSimulated(
                                            enableBanner = adConfig.enableBannerAds,
                                            enableInterstitial = checked,
                                            enableRewarded = adConfig.enableRewardedAds,
                                            minRideSec = adConfig.minRideTimeForAdSec,
                                            cooldownSec = adConfig.interstitialCooldownSec
                                        )
                                    },
                                    colors = SwitchDefaults.colors(checkedThumbColor = NeonGreen),
                                    modifier = Modifier.testTag("toggle_interstitial_ads_switch")
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Enable Rewarded Ads", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                                Switch(
                                    checked = adConfig.enableRewardedAds,
                                    onCheckedChange = { checked ->
                                        adMobManager.updateRemoteConfigSimulated(
                                            enableBanner = adConfig.enableBannerAds,
                                            enableInterstitial = adConfig.enableInterstitialAds,
                                            enableRewarded = checked,
                                            minRideSec = adConfig.minRideTimeForAdSec,
                                            cooldownSec = adConfig.interstitialCooldownSec
                                        )
                                    },
                                    colors = SwitchDefaults.colors(checkedThumbColor = NeonGreen),
                                    modifier = Modifier.testTag("toggle_rewarded_ads_switch")
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(80.dp))
    }
}
}

@Composable
private fun MetricBox(label: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted, fontSize = 9.sp)
        Text(value, style = MaterialTheme.typography.titleMedium, color = color, fontFamily = MonospaceFont, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun RuleRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = TextMuted, fontSize = 11.sp)
        Text(value, style = MaterialTheme.typography.bodySmall, color = TextSecondary, fontFamily = MonospaceFont, fontSize = 11.sp, fontWeight = FontWeight.Medium)
    }
}
