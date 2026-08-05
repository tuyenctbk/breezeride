package com.example.ui.components

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.LocationOff
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.ui.theme.AlertOrange
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MonospaceFont
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.OnAccentColor
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * State holder for location runtime permissions
 */
data class LocationPermissionState(
    val hasFineLocation: Boolean,
    val hasCoarseLocation: Boolean
) {
    val isGranted: Boolean get() = hasFineLocation || hasCoarseLocation
    val isHighAccuracy: Boolean get() = hasFineLocation
}

/**
 * Helper function to check current location permissions
 */
fun checkLocationPermissions(context: Context): LocationPermissionState {
    val fine = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED

    val coarse = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_COARSE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED

    return LocationPermissionState(hasFineLocation = fine, hasCoarseLocation = coarse)
}

/**
 * Compose boilerplate helper for requesting location permissions (FINE & COARSE)
 */
@Composable
fun rememberLocationPermissionState(): Pair<LocationPermissionState, () -> Unit> {
    val context = LocalContext.current
    var permissionState by remember { mutableStateOf(checkLocationPermissions(context)) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: permissionState.hasFineLocation
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: permissionState.hasCoarseLocation
        permissionState = LocationPermissionState(
            hasFineLocation = fineGranted,
            hasCoarseLocation = coarseGranted
        )
    }

    val requestPermissions = {
        permissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    return Pair(permissionState, requestPermissions)
}

/**
 * Tactical UI Card displaying Location Permission status and trigger button
 */
@Composable
fun LocationPermissionCard(
    modifier: Modifier = Modifier,
    onPermissionResult: ((LocationPermissionState) -> Unit)? = null
) {
    val context = LocalContext.current
    val (permState, launchPermissionRequest) = rememberLocationPermissionState()

    LaunchedEffect(permState) {
        onPermissionResult?.invoke(permState)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("location_permission_card"),
        shape = RoundedCornerShape(16.dp),
        color = SurfaceCard,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (permState.isHighAccuracy) NeonGreen.copy(alpha = 0.5f) else AlertOrange.copy(alpha = 0.5f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(
                                color = if (permState.isGranted) NeonGreen.copy(alpha = 0.15f) else AlertOrange.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(10.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (permState.isGranted) Icons.Filled.GpsFixed else Icons.Filled.LocationOff,
                            contentDescription = "GPS Status",
                            tint = if (permState.isGranted) NeonGreen else AlertOrange,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "GPS NAVIGATION LOCATION",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontFamily = MonospaceFont
                        )
                        Text(
                            text = if (permState.isHighAccuracy) "Fine GPS Active • High Precision"
                            else if (permState.hasCoarseLocation) "Coarse Location • Low Accuracy"
                            else "Permission Required for Navigation",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .background(
                            color = if (permState.isHighAccuracy) NeonGreen.copy(alpha = 0.2f) else AlertOrange.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (permState.isHighAccuracy) "ACCURATE" else if (permState.hasCoarseLocation) "COARSE" else "OFF",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (permState.isHighAccuracy) NeonGreen else AlertOrange,
                        fontFamily = MonospaceFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                }
            }

            if (!permState.isHighAccuracy) {
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "BreezeRide requires ACCESS_FINE_LOCATION and ACCESS_COARSE_LOCATION to map your ride, measure speed, calculate lean angles, and calculate live turn-by-turn routing.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    fontSize = 11.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = launchPermissionRequest,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .testTag("grant_location_permission_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricCyan,
                        contentColor = OnAccentColor
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "GRANT FINE GPS LOCATION PERMISSIONS",
                        fontWeight = FontWeight.Bold,
                        fontFamily = MonospaceFont,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}
