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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GuardianContactEntity
import java.util.Locale
import com.example.domain.CrashSensorState
import com.example.ui.components.TacticalCard
import com.example.ui.theme.AlertOrange
import com.example.ui.theme.AlertRed
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MonospaceFont
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.OnAccentColor
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TotalBlack

import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.widthIn

@Composable
fun SosGuardianScreen(
    crashState: CrashSensorState,
    guardianContact: GuardianContactEntity,
    onSaveGuardianContact: (GuardianContactEntity) -> Unit,
    onToggleMonitoring: () -> Unit,
    onSimulateCrash: () -> Unit,
    modifier: Modifier = Modifier
) {
    var guardianName by remember(guardianContact) { mutableStateOf(guardianContact.name) }
    var guardianPhone by remember(guardianContact) { mutableStateOf(guardianContact.phoneNumber) }
    var thresholdVal by remember(guardianContact) { mutableStateOf(guardianContact.gForceImpactThreshold.toFloat()) }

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
                        text = "CRASH DETECTION & SOS",
                        style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        fontFamily = MonospaceFont,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Local Accelerometer & Post-Impact Stillness logic",
                        style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Switch(
                    checked = crashState.isMonitoring,
                    onCheckedChange = { onToggleMonitoring() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = TotalBlack,
                        checkedTrackColor = ElectricCyan,
                        uncheckedThumbColor = TextMuted,
                        uncheckedTrackColor = DarkSurface
                    ),
                    modifier = Modifier.testTag("toggle_crash_monitoring")
                )
            }

        // Live G-Force Gauge Card
        TacticalCard {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Sensors,
                            contentDescription = "Sensors",
                            tint = ElectricCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "LIVE ACCELEROMETER TELEMETRY",
                            style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            fontFamily = MonospaceFont,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = if (crashState.isMonitoring) "ACTIVE" else "PAUSED",
                        style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                        color = if (crashState.isMonitoring) NeonGreen else TextMuted,
                        fontFamily = MonospaceFont
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("CURRENT G-FORCE", style = androidx.compose.material3.MaterialTheme.typography.labelSmall, color = TextMuted, fontSize = 10.sp)
                        Text(
                            text = "${String.format(Locale.US, "%.2f", crashState.currentGForce)} G",
                            style = androidx.compose.material3.MaterialTheme.typography.displayMedium,
                            color = if (crashState.currentGForce > thresholdVal) AlertRed else ElectricCyan,
                            fontFamily = MonospaceFont,
                            fontWeight = FontWeight.Black
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text("PEAK IMPACT HOLD", style = androidx.compose.material3.MaterialTheme.typography.labelSmall, color = TextMuted, fontSize = 10.sp)
                        Text(
                            text = "${String.format(Locale.US, "%.2f", crashState.maxPeakGForce)} G",
                            style = androidx.compose.material3.MaterialTheme.typography.headlineMedium,
                            color = TextPrimary,
                            fontFamily = MonospaceFont,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // G-Force Sensitivity Slider
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("IMPACT SPIKE THRESHOLD", style = androidx.compose.material3.MaterialTheme.typography.labelSmall, color = TextMuted, fontSize = 10.sp)
                        Text("${String.format(Locale.US, "%.1f", thresholdVal)} G", style = androidx.compose.material3.MaterialTheme.typography.labelSmall, color = ElectricCyan, fontFamily = MonospaceFont, fontWeight = FontWeight.Bold)
                    }

                    Slider(
                        value = thresholdVal,
                        onValueChange = { thresholdVal = it },
                        valueRange = 2.5f..8.0f,
                        colors = SliderDefaults.colors(
                            thumbColor = ElectricCyan,
                            activeTrackColor = ElectricCyan,
                            inactiveTrackColor = SurfaceBorder
                        ),
                        modifier = Modifier.testTag("gforce_threshold_slider")
                    )
                }
            }
        }

        // Guardian Contact Settings
        TacticalCard {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.ContactPhone, contentDescription = null, tint = ElectricCyan)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "GUARDIAN EMERGENCY CONTACT",
                        style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        fontFamily = MonospaceFont,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedTextField(
                    value = guardianName,
                    onValueChange = { guardianName = it },
                    label = { Text("Guardian Name") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricCyan,
                        unfocusedBorderColor = SurfaceBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("guardian_name_input")
                )

                OutlinedTextField(
                    value = guardianPhone,
                    onValueChange = { guardianPhone = it },
                    label = { Text("Guardian Phone Number (SMS)") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricCyan,
                        unfocusedBorderColor = SurfaceBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("guardian_phone_input")
                )

                Button(
                    onClick = {
                        val updated = guardianContact.copy(
                            name = guardianName,
                            phoneNumber = guardianPhone,
                            gForceImpactThreshold = thresholdVal.toDouble()
                        )
                        onSaveGuardianContact(updated)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = OnAccentColor),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_guardian_button")
                ) {
                    Icon(imageVector = Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("SAVE GUARDIAN CONFIG", fontFamily = MonospaceFont, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Test Crash Impact Simulation Button
        Button(
            onClick = onSimulateCrash,
            colors = ButtonDefaults.buttonColors(containerColor = AlertRed, contentColor = OnAccentColor),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(54.dp).testTag("simulate_crash_button")
        ) {
            Icon(imageVector = Icons.Default.Warning, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "TEST CRASH IMPACT SIMULATION",
                fontWeight = FontWeight.Black,
                fontFamily = MonospaceFont,
                fontSize = 13.sp
            )
        }

        Spacer(modifier = Modifier.height(80.dp))
    }
}
}
