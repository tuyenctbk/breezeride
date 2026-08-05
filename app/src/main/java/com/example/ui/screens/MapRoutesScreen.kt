package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DownloadForOffline
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.platform.LocalContext
import java.util.Locale
import com.example.data.GoldenRouteEntity
import com.example.data.OfflineMapRegionEntity
import com.example.ui.components.TacticalCard
import androidx.compose.foundation.horizontalScroll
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
fun MapRoutesScreen(
    regions: List<OfflineMapRegionEntity>,
    activeProfile: String,
    onSelectProfile: (String) -> Unit,
    onToggleDownloadRegion: (OfflineMapRegionEntity) -> Unit,
    goldenRoutes: List<GoldenRouteEntity>,
    activeRouteName: String,
    onSelectRoute: (GoldenRouteEntity) -> Unit,
    useMetric: Boolean = false,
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

            // Title Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f, fill = false)) {
                    Text(
                        text = "OFFLINE MAP & ROUTER",
                        style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        fontFamily = MonospaceFont,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Vector tiles & BRouter offline .rd5 routing",
                        style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(ElectricCyan.copy(alpha = 0.15f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "CLOUD FREE ⚡",
                        style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                        color = ElectricCyan,
                        fontFamily = MonospaceFont,
                        fontSize = 10.sp,
                        maxLines = 1
                    )
                }
            }

        // Vector Map Canvas Simulation
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(DarkSurface)
                .border(1.dp, SurfaceBorder, RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Draw offline map grid lines
                for (x in 0..w.toInt() step 40) {
                    drawLine(
                        color = Color(0xFF1E293B),
                        start = Offset(x.toFloat(), 0f),
                        end = Offset(x.toFloat(), h),
                        strokeWidth = 1f
                    )
                }
                for (y in 0..h.toInt() step 40) {
                    drawLine(
                        color = Color(0xFF1E293B),
                        start = Offset(0f, y.toFloat()),
                        end = Offset(w, y.toFloat()),
                        strokeWidth = 1f
                    )
                }

                // Draw Twisty Road Route Polyline (Mulholland serpentine curve)
                val routePath = Path().apply {
                    moveTo(w * 0.10f, h * 0.75f)
                    cubicTo(w * 0.25f, h * 0.20f, w * 0.40f, h * 0.90f, w * 0.55f, h * 0.35f)
                    cubicTo(w * 0.70f, h * 0.10f, w * 0.82f, h * 0.80f, w * 0.92f, h * 0.25f)
                }

                // Polyline shadow glow
                drawPath(
                    path = routePath,
                    color = ElectricCyan.copy(alpha = 0.3f),
                    style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                )

                // Polyline primary line
                drawPath(
                    path = routePath,
                    color = ElectricCyan,
                    style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                )

                // Start Marker Dot
                drawCircle(
                    color = NeonGreen,
                    radius = 8.dp.toPx(),
                    center = Offset(w * 0.10f, h * 0.75f)
                )

                // End Marker Dot
                drawCircle(
                    color = Color(0xFFFF2A4B),
                    radius = 8.dp.toPx(),
                    center = Offset(w * 0.92f, h * 0.25f)
                )

                // Current Rider Position Marker
                drawCircle(
                    color = TotalBlack,
                    radius = 12.dp.toPx(),
                    center = Offset(w * 0.55f, h * 0.35f)
                )
                drawCircle(
                    color = ElectricCyan,
                    radius = 8.dp.toPx(),
                    center = Offset(w * 0.55f, h * 0.35f)
                )
            }

            // Map Overlay Badges
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(TotalBlack.copy(alpha = 0.85f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "PROFILE: $activeProfile",
                            style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                            color = NeonGreen,
                            fontFamily = MonospaceFont,
                            fontSize = 10.sp
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(TotalBlack.copy(alpha = 0.85f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "3D TERRAIN ACTIVE",
                            style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            fontFamily = MonospaceFont,
                            fontSize = 10.sp
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(TotalBlack.copy(alpha = 0.85f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        val activeDistVal = if (useMetric) 14.8 * 1.60934 else 14.8
                        val activeDistUnit = if (useMetric) "KM" else "MI"
                        Text(
                            text = "$activeRouteName • ${String.format(Locale.US, "%.1f", activeDistVal)} $activeDistUnit",
                            style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontFamily = MonospaceFont
                        )
                    }
                }
            }
        }

        // Twisty Profile Filter Selector
        Text(
            text = "ROUTING PROFILE (BROUTER ENGINE)",
            style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
            color = TextMuted,
            letterSpacing = 1.sp
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val profiles = listOf("Twisty Curves", "Mountain Passes", "Scenic Coastal", "Fast Interstate")
            profiles.forEach { prof ->
                val selected = prof == activeProfile
                FilterChip(
                    selected = selected,
                    onClick = { onSelectProfile(prof) },
                    label = {
                        Text(
                            text = prof,
                            fontSize = 11.sp,
                            fontFamily = MonospaceFont,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ElectricCyan,
                        selectedLabelColor = OnAccentColor,
                        containerColor = DarkSurface,
                        labelColor = TextSecondary
                    ),
                    modifier = Modifier.testTag("profile_chip_$prof")
                )
            }
        }

        // Google Maps Companion Mode Card
        TacticalCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Map,
                            contentDescription = "Google Maps Companion",
                            tint = ElectricCyan,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "GOOGLE MAPS COMPANION",
                            style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            fontFamily = MonospaceFont,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(NeonGreen.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "COMPANION LINKED",
                            style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                            color = NeonGreen,
                            fontFamily = MonospaceFont,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Text(
                    text = "Launch your active route ($activeRouteName) directly in the Google Maps app for voice navigation & real-time traffic, while BreezeRide runs as your tactical telemetry dashboard.",
                    style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                val context = LocalContext.current
                Button(
                    onClick = {
                        val query = Uri.encode(activeRouteName)
                        val gmapsIntentUri = Uri.parse("geo:0,0?q=$query")
                        val mapIntent = Intent(Intent.ACTION_VIEW, gmapsIntentUri).apply {
                            setPackage("com.google.android.apps.maps")
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        try {
                            context.startActivity(mapIntent)
                        } catch (e: Exception) {
                            // Fallback: Web browser Google Maps URL
                            val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=$query")).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            context.startActivity(webIntent)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricCyan,
                        contentColor = OnAccentColor
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(44.dp).testTag("launch_google_maps_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Navigation,
                        contentDescription = "Launch Maps",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "LAUNCH GOOGLE MAPS GPS",
                        fontSize = 12.sp,
                        fontFamily = MonospaceFont,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Automated Zero-Maintenance Map Tile & Route Caching
        TacticalCard {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f, fill = false),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.DownloadForOffline,
                            contentDescription = "Map Regions",
                            tint = ElectricCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "AUTOMATIC TILE & GPX CACHE",
                            style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontFamily = MonospaceFont,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Text(
                        text = "ZERO-MAINTENANCE ⚡",
                        style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                        color = NeonGreen,
                        fontFamily = MonospaceFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        maxLines = 1
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(DarkSurface)
                        .border(1.dp, SurfaceBorder, RoundedCornerShape(10.dp))
                        .padding(10.dp)
                ) {
                    Text(
                        text = "💡 Solo Dev Advantage: Map vector tiles & GPX routes are dynamically cached on-the-fly as riders navigate. No hosting or manual .RD5 file bundling required!",
                        style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }

                regions.forEach { reg ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(TotalBlack)
                            .border(1.dp, SurfaceBorder, RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = reg.regionName,
                                    style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Auto-Tile Cache • ${reg.sizeMb} MB active storage",
                                    style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                                    color = TextMuted,
                                    fontSize = 11.sp
                                )
                            }

                            Button(
                                onClick = { onToggleDownloadRegion(reg) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (reg.isDownloaded) NeonGreen.copy(alpha = 0.2f) else SurfaceBorder,
                                    contentColor = if (reg.isDownloaded) NeonGreen else TextPrimary
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("download_region_${reg.id}")
                            ) {
                                Icon(
                                    imageVector = if (reg.isDownloaded) Icons.Default.CheckCircle else Icons.Default.Download,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (reg.isDownloaded) "AUTO-CACHED" else "CACHE TILES",
                                    fontSize = 11.sp,
                                    fontFamily = MonospaceFont,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Consolidated Route Selection & Healthy Pace Coach Target
        if (goldenRoutes.isNotEmpty()) {
            Text(
                text = "SELECT COMMUTE & SCENIC ROAD PLANS",
                style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                color = TextMuted,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(top = 8.dp)
            )

            goldenRoutes.forEach { r ->
                val isSelected = activeRouteName == r.routeName
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isSelected) ElectricCyan.copy(alpha = 0.08f) else SurfaceCard)
                        .border(
                            1.dp,
                            if (isSelected) ElectricCyan else SurfaceBorder,
                            RoundedCornerShape(16.dp)
                        )
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = r.routeName,
                                style = androidx.compose.material3.MaterialTheme.typography.bodyLarge,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            val routeDistVal = if (useMetric) r.distanceMiles * 1.60934 else r.distanceMiles
                            val routeDistUnit = if (useMetric) "km" else "mi"
                            Text(
                                text = "${r.regionName} • ${String.format(Locale.US, "%.1f", routeDistVal)} $routeDistUnit (Commute & Scenic Plan)",
                                style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                                color = TextMuted,
                                fontSize = 11.sp
                            )
                        }

                        Button(
                            onClick = { onSelectRoute(r) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSelected) ElectricCyan else SurfaceBorder,
                                contentColor = if (isSelected) OnAccentColor else TextPrimary
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("select_golden_route_${r.id}")
                        ) {
                            Text(
                                text = if (isSelected) "ACTIVE PLAN" else "SET PLAN",
                                fontSize = 10.sp,
                                fontFamily = MonospaceFont,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Export GPX & Share Route Tools
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = { /* Import GPX */ },
                modifier = Modifier.weight(1f).height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(imageVector = Icons.Default.Route, contentDescription = null, tint = ElectricCyan)
                Spacer(modifier = Modifier.width(6.dp))
                Text("IMPORT GPX", color = TextPrimary, fontSize = 12.sp, fontFamily = MonospaceFont)
            }

            OutlinedButton(
                onClick = { /* Export GPX */ },
                modifier = Modifier.weight(1f).height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(imageVector = Icons.Default.Share, contentDescription = null, tint = ElectricCyan)
                Spacer(modifier = Modifier.width(6.dp))
                Text("EXPORT GPX", color = TextPrimary, fontSize = 12.sp, fontFamily = MonospaceFont)
            }
        }

        Spacer(modifier = Modifier.height(80.dp))
    }
}
}
