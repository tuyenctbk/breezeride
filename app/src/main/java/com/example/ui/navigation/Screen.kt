package com.example.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Timer
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object LiveHud : Screen("live_hud", "BreezeRide", Icons.Default.DirectionsBike)
    object MapRoutes : Screen("map_routes", "Scenic Map", Icons.Default.Map)
    object SosGuardian : Screen("sos_guardian", "SafeRide SOS", Icons.Default.Security)
    object Engagement : Screen("engagement", "Benefits", Icons.Default.AutoAwesome)
}
