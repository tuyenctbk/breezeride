package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.ui.components.TacticalCard
import com.example.ui.theme.AlertOrange
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.OnAccentColor
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TotalBlack

private val MonospaceFont = FontFamily.Monospace

data class OnboardingStep(
    val title: String,
    val subtitle: String,
    val description: String,
    val icon: ImageVector,
    val accentColor: Color
)

@Composable
fun OnboardingScreen(
    onOnboardingFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var currentStepIndex by remember { mutableStateOf(0) }

    val steps = listOf(
        OnboardingStep(
            title = "BREEZERIDE JOYHUD",
            subtitle = "Real-Time Rider Telemetry & OLED Heads-Up Display",
            description = "Track speed, lean angle dynamics, G-force acceleration, and curve profiles with precision high-contrast visual gauges designed for motorcycle cockpits.",
            icon = Icons.Default.DirectionsBike,
            accentColor = ElectricCyan
        ),
        OnboardingStep(
            title = "SAFERIDE SOS GUARDIAN",
            subtitle = "Unexpected Incident Detection & Auto Response",
            description = "High-G impact sensors monitor crash situations automatically. In an emergency, a 30s lock-screen alert countdown auto-dispatches location coordinates and dials preset contacts if unresponsive.",
            icon = Icons.Default.Security,
            accentColor = AlertOrange
        ),
        OnboardingStep(
            title = "SYSTEM SETUP & PERMISSIONS",
            subtitle = "Enable Background Tracking & Emergency Dispatch",
            description = "Grant necessary system permissions to allow real-time GPS telemetry, notification drop-down shade controls, and emergency contact SMS dispatching.",
            icon = Icons.Default.AutoAwesome,
            accentColor = NeonGreen
        )
    )

    val currentStep = steps[currentStepIndex]

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(TotalBlack)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Header indicator
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "BREEZERIDE ONBOARDING",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                fontFamily = MonospaceFont
            )

            // Step dots
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                steps.indices.forEach { index ->
                    Box(
                        modifier = Modifier
                            .size(if (index == currentStepIndex) 20.dp else 8.dp, 8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (index == currentStepIndex) currentStep.accentColor else SurfaceBorder)
                    )
                }
            }
        }

        // Main content slide
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Icon Badge
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(currentStep.accentColor.copy(alpha = 0.15f))
                    .border(2.dp, currentStep.accentColor, CircleShape)
            ) {
                Icon(
                    imageVector = currentStep.icon,
                    contentDescription = currentStep.title,
                    tint = currentStep.accentColor,
                    modifier = Modifier.size(48.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = currentStep.title,
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontFamily = MonospaceFont,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = currentStep.subtitle,
                style = MaterialTheme.typography.titleSmall,
                color = currentStep.accentColor,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = currentStep.description,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp)
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Step 3 Permission Interactive Panel
            if (currentStepIndex == 2) {
                PermissionsRequirementPanel(context)
            }
        }

        // Bottom Navigation Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (currentStepIndex > 0) {
                OutlinedButton(
                    onClick = { currentStepIndex-- },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("onboarding_back_button"),
                    border = androidx.compose.foundation.BorderStroke(1.dp, SurfaceBorder)
                ) {
                    Text("BACK", fontFamily = MonospaceFont, color = TextSecondary, fontWeight = FontWeight.Bold)
                }
            }

            Button(
                onClick = {
                    if (currentStepIndex < steps.size - 1) {
                        currentStepIndex++
                    } else {
                        // Mark finished
                        saveOnboardingFinished(context)
                        onOnboardingFinished()
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = currentStep.accentColor,
                    contentColor = OnAccentColor
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(if (currentStepIndex > 0) 1f else 2f)
                    .height(50.dp)
                    .testTag("onboarding_next_button")
            ) {
                Text(
                    text = if (currentStepIndex == steps.size - 1) "GET STARTED 🏁" else "NEXT ➔",
                    fontFamily = MonospaceFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
private fun PermissionsRequirementPanel(context: Context) {
    var hasLocationPerm by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        )
    }

    var hasNotificationPerm by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            } else true
        )
    }

    var hasSmsPerm by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED
        )
    }

    val locationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { map ->
        hasLocationPerm = map[Manifest.permission.ACCESS_FINE_LOCATION] == true || map[Manifest.permission.ACCESS_COARSE_LOCATION] == true
    }

    val notificationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        hasNotificationPerm = isGranted
    }

    val smsLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        hasSmsPerm = isGranted
    }

    TacticalCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "REQUIRED PERMISSIONS",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                fontFamily = MonospaceFont
            )

            // Location
            PermissionRowItem(
                title = "GPS Fine & Coarse Location",
                description = "For real-time speed, lean angle calculation & live route mapping",
                icon = Icons.Default.LocationOn,
                isGranted = hasLocationPerm,
                onRequest = {
                    locationLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                }
            )

            // Notifications
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                PermissionRowItem(
                    title = "System Shade Notifications",
                    description = "For ongoing background ride telemetry & drop-down system controls",
                    icon = Icons.Default.Notifications,
                    isGranted = hasNotificationPerm,
                    onRequest = { notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }
                )
            }

            // SMS Dispatch
            PermissionRowItem(
                title = "Emergency SMS Dispatch",
                description = "To automatically send SOS alert text with GPS coordinates upon impact",
                icon = Icons.Default.Security,
                isGranted = hasSmsPerm,
                onRequest = { smsLauncher.launch(Manifest.permission.SEND_SMS) }
            )
        }
    }
}

@Composable
private fun PermissionRowItem(
    title: String,
    description: String,
    icon: ImageVector,
    isGranted: Boolean,
    onRequest: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(DarkSurface)
            .border(1.dp, SurfaceBorder, RoundedCornerShape(12.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isGranted) NeonGreen else ElectricCyan,
                modifier = Modifier.size(22.dp)
            )

            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    fontSize = 10.sp
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        if (isGranted) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(NeonGreen.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Check, contentDescription = "Granted", tint = NeonGreen, modifier = Modifier.size(16.dp))
            }
        } else {
            Button(
                onClick = onRequest,
                colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = OnAccentColor),
                shape = RoundedCornerShape(8.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.height(30.dp)
            ) {
                Text("GRANT", fontSize = 10.sp, fontFamily = MonospaceFont, fontWeight = FontWeight.Bold)
            }
        }
    }
}

fun saveOnboardingFinished(context: Context) {
    context.getSharedPreferences("breezeride_prefs", Context.MODE_PRIVATE)
        .edit()
        .putBoolean("onboarding_finished", true)
        .apply()
}

fun isOnboardingFinished(context: Context): Boolean {
    return context.getSharedPreferences("breezeride_prefs", Context.MODE_PRIVATE)
        .getBoolean("onboarding_finished", false)
}
