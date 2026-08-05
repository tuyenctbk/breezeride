package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.domain.ActiveAdOverlay
import com.example.domain.AdMobConfigState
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
import kotlinx.coroutines.delay

private val MonospaceFont = FontFamily.Monospace

/**
 * Non-Intrusive Tactical Adaptive Banner Ad
 * User-Experience First:
 * - Hidden automatically if rider has active premium unlocked
 * - Hidden automatically if Remote Config `enableBannerAds` is false
 * - Compact height, clear "SPONSORED" labeling, dark theme integrated
 */
@Composable
fun AdMobBannerView(
    configState: AdMobConfigState,
    modifier: Modifier = Modifier,
    onAdClicked: () -> Unit = {}
) {
    if (!configState.enableBannerAds || configState.isPremiumUnlocked) {
        return
    }

    var isBannerDismissed by remember { mutableStateOf(false) }

    if (isBannerDismissed) return

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(DarkSurface)
            .border(1.dp, SurfaceBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag("admob_banner_container")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(AlertOrange.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "SPONSOR",
                        fontSize = 9.sp,
                        fontFamily = MonospaceFont,
                        fontWeight = FontWeight.Bold,
                        color = AlertOrange
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column {
                    Text(
                        text = "Metzeler & Brembo Performance Gear",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                    Text(
                        text = "Official telemetry partner for high-lean precision braking.",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        fontSize = 10.sp
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(
                    onClick = onAdClicked,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricCyan),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .height(30.dp)
                        .testTag("admob_banner_visit_button")
                ) {
                    Text("VIEW", fontSize = 9.sp, fontFamily = MonospaceFont, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.width(4.dp))

                IconButton(
                    onClick = { isBannerDismissed = true },
                    modifier = Modifier
                        .size(24.dp)
                        .testTag("admob_banner_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close Ad",
                        tint = TextMuted,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

/**
 * AdMob Full Overlay Dialog Manager (Interstitial & Rewarded Ads)
 * User-Experience First:
 * - Interstitial ads show a 5-second countdown skip button so rider can return immediately
 * - Rewarded ads simulate 15s sponsor video and grant 24-hour premium map cache upon completion!
 */
@Composable
fun AdMobOverlayManager(
    activeAdOverlay: ActiveAdOverlay?,
    onCompleteRewarded: () -> Unit,
    onDismissOverlay: () -> Unit
) {
    if (activeAdOverlay == null) return

    Dialog(
        onDismissRequest = { /* Prevent accidental background dismiss during ad */ },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .background(TotalBlack)
                .testTag("admob_overlay_dialog"),
            color = TotalBlack
        ) {
            when (activeAdOverlay) {
                is ActiveAdOverlay.InterstitialAd -> {
                    InterstitialAdContent(
                        ad = activeAdOverlay,
                        onDismiss = onDismissOverlay
                    )
                }
                is ActiveAdOverlay.RewardedAd -> {
                    RewardedAdContent(
                        ad = activeAdOverlay,
                        onComplete = onCompleteRewarded,
                        onCancel = onDismissOverlay
                    )
                }
            }
        }
    }
}

@Composable
private fun InterstitialAdContent(
    ad: ActiveAdOverlay.InterstitialAd,
    onDismiss: () -> Unit
) {
    var countdownSec by remember { mutableIntStateOf(5) }
    val canSkip = countdownSec <= 0

    LaunchedEffect(Unit) {
        while (countdownSec > 0) {
            delay(1000)
            countdownSec--
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        // Skip / Close Button Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .background(SurfaceBorder, RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "POST-RIDE SPONSORED SUMMARY",
                    fontSize = 10.sp,
                    fontFamily = MonospaceFont,
                    color = TextMuted,
                    fontWeight = FontWeight.Bold
                )
            }

            Button(
                onClick = onDismiss,
                enabled = canSkip,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (canSkip) NeonGreen else SurfaceBorder,
                    contentColor = if (canSkip) OnAccentColor else TextMuted
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.testTag("skip_interstitial_button")
            ) {
                Text(
                    text = if (canSkip) "CLOSE & SEE RIDE ➔" else "SKIP IN $countdownSec s",
                    fontFamily = MonospaceFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }
        }

        // Sponsor Showcase Main Card
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(DarkSurface)
                .border(1.dp, ElectricCyan.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(ElectricCyan.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Verified,
                    contentDescription = null,
                    tint = ElectricCyan,
                    modifier = Modifier.size(36.dp)
                )
            }

            Text(
                text = ad.sponsorTitle,
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
                fontFamily = MonospaceFont,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "CONGRATS ON FINISHING YOUR ${String.format("%.1f", ad.distanceMiles)} MILE RIDE!",
                style = MaterialTheme.typography.bodyMedium,
                color = NeonGreen,
                fontFamily = MonospaceFont,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = ad.sponsorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .testTag("interstitial_action_button"),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = OnAccentColor),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("EXPLORE SPONSOR SPECIAL OFFERS", fontFamily = MonospaceFont, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun RewardedAdContent(
    ad: ActiveAdOverlay.RewardedAd,
    onComplete: () -> Unit,
    onCancel: () -> Unit
) {
    var progressSec by remember { mutableIntStateOf(0) }
    val totalSec = ad.durationSec
    val isFinished = progressSec >= totalSec

    LaunchedEffect(Unit) {
        while (progressSec < totalSec) {
            delay(1000)
            progressSec++
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "SPONSORED VIDEO FOR REWARD",
                fontSize = 11.sp,
                fontFamily = MonospaceFont,
                color = AlertOrange,
                fontWeight = FontWeight.Bold
            )

            IconButton(
                onClick = onCancel,
                modifier = Modifier.testTag("cancel_rewarded_button")
            ) {
                Icon(Icons.Default.Close, contentDescription = "Cancel", tint = TextMuted)
            }
        }

        // Main Video Simulation Card
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(DarkSurface)
                .border(1.dp, AlertOrange.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .background(AlertOrange.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CardGiftcard,
                    contentDescription = null,
                    tint = AlertOrange,
                    modifier = Modifier.size(40.dp)
                )
            }

            Text(
                text = "REWARD: ${ad.rewardName}",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                fontFamily = MonospaceFont,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Watching sponsor presentation... (${progressSec}s / ${totalSec}s)",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                fontFamily = MonospaceFont
            )

            LinearProgressIndicator(
                progress = { progressSec.toFloat() / totalSec.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = AlertOrange,
                trackColor = SurfaceBorder
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onComplete,
                enabled = isFinished,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .testTag("claim_reward_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isFinished) NeonGreen else SurfaceBorder,
                    contentColor = if (isFinished) OnAccentColor else TextMuted
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isFinished) "CLAIM 24-HOUR PREMIUM MAP REWARD 🎁" else "WATCHING VIDEO...",
                    fontFamily = MonospaceFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }
        }
    }
}
