package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import java.util.Locale
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarOutline
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.domain.ActiveSuggestion
import com.example.domain.UpdateSeverity
import com.example.ui.theme.AlertOrange
import com.example.ui.theme.AlertRed
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.OnAccentColor
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

private val MonospaceFont = FontFamily.Monospace

@Composable
fun EngagementDialogManager(
    activeSuggestion: ActiveSuggestion?,
    onSubmitRating: (Int, String?) -> Unit,
    onExecuteShare: (String) -> Unit,
    onDismissSuggestion: (Boolean) -> Unit,
    onServiceComponent: ((Long) -> Unit)? = null
) {
    if (activeSuggestion == null) return

    when (activeSuggestion) {
        is ActiveSuggestion.RateApp -> {
            RateAppModal(
                suggestion = activeSuggestion,
                onSubmitRating = onSubmitRating,
                onDismiss = { dontAskAgain -> onDismissSuggestion(dontAskAgain) }
            )
        }
        is ActiveSuggestion.ShareAchievement -> {
            ShareAchievementModal(
                suggestion = activeSuggestion,
                onExecuteShare = onExecuteShare,
                onDismiss = { onDismissSuggestion(false) }
            )
        }
        is ActiveSuggestion.SuggestUpdate -> {
            UpdateSuggestionModal(
                suggestion = activeSuggestion,
                onDismiss = { onDismissSuggestion(false) }
            )
        }
        is ActiveSuggestion.MaintenanceAlert -> {
            MaintenanceAlertModal(
                suggestion = activeSuggestion,
                onServiceComponent = {
                    onServiceComponent?.invoke(activeSuggestion.componentId)
                    onDismissSuggestion(false)
                },
                onDismiss = { onDismissSuggestion(false) }
            )
        }
    }
}

/**
 * 1. Smart Rate 5 Stars Modal Component
 */
@Composable
fun RateAppModal(
    suggestion: ActiveSuggestion.RateApp,
    onSubmitRating: (Int, String?) -> Unit,
    onDismiss: (Boolean) -> Unit
) {
    var selectedStars by remember { mutableIntStateOf(5) }
    var feedbackText by remember { mutableStateOf("") }
    var isSubmitted by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = { onDismiss(false) },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(24.dp))
                .border(1.dp, ElectricCyan.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                .testTag("rate_app_modal"),
            color = DarkSurface
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Header Badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .background(ElectricCyan.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                            .border(1.dp, ElectricCyan.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "SMART SUGGESTION • RIDER DELIGHT",
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricCyan,
                            fontFamily = MonospaceFont,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    IconButton(
                        onClick = { onDismiss(false) },
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("rate_modal_close")
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Close modal", tint = TextMuted)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Title
                Text(
                    text = "Enjoying BreezeRide?",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Trigger Reason Badge
                Text(
                    text = "Triggered by: ${suggestion.triggerReason}",
                    style = MaterialTheme.typography.bodySmall,
                    color = NeonGreen,
                    fontFamily = MonospaceFont,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Interactive Star Rating Selector
                Row(
                    modifier = Modifier.padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    (1..5).forEach { starIndex ->
                        val isSelected = starIndex <= selectedStars
                        val scale by animateFloatAsState(targetValue = if (isSelected) 1.15f else 1.0f, label = "star_scale")

                        Icon(
                            imageVector = if (isSelected) Icons.Filled.Star else Icons.Filled.StarOutline,
                            contentDescription = "Star $starIndex",
                            tint = if (isSelected) AlertOrange else TextMuted,
                            modifier = Modifier
                                .size(44.dp)
                                .scale(scale)
                                .clickable { selectedStars = starIndex }
                                .testTag("star_$starIndex")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Conditional UI based on star count:
                if (selectedStars == 5) {
                    Text(
                        text = "5-Star Ratings directly support independent cycling tech development!",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            isSubmitted = true
                            onSubmitRating(5, null)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("rate_5_stars_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricCyan,
                            contentColor = OnAccentColor
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.Star, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "RATE 5 STARS ON GOOGLE PLAY",
                            fontWeight = FontWeight.Bold,
                            fontFamily = MonospaceFont,
                            fontSize = 13.sp
                        )
                    }
                } else {
                    Text(
                        text = "How can we make BreezeRide 5-star worthy for your next ride?",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = feedbackText,
                        onValueChange = { feedbackText = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .testTag("feedback_input"),
                        placeholder = { Text("Enter rider feedback or feature request...", color = TextMuted, fontSize = 12.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricCyan,
                            unfocusedBorderColor = SurfaceBorder,
                            focusedContainerColor = SurfaceCard,
                            unfocusedContainerColor = SurfaceCard,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            isSubmitted = true
                            onSubmitRating(selectedStars, feedbackText)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("send_rider_feedback_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SurfaceCard,
                            contentColor = ElectricCyan
                        ),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, ElectricCyan)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("SUBMIT DIRECT RIDER FEEDBACK", fontWeight = FontWeight.Bold, fontFamily = MonospaceFont, fontSize = 12.sp)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Dismiss buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Remind me later",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextMuted,
                        fontFamily = MonospaceFont,
                        modifier = Modifier
                            .clickable { onDismiss(false) }
                            .padding(8.dp)
                            .testTag("remind_later_button")
                    )

                    Text(
                        text = "Don't ask again",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextMuted,
                        fontFamily = MonospaceFont,
                        modifier = Modifier
                            .clickable { onDismiss(true) }
                            .padding(8.dp)
                            .testTag("dont_ask_again_button")
                    )
                }
            }
        }
    }
}

/**
 * 2. Smart Share Telemetry Achievement Modal
 */
@Composable
fun ShareAchievementModal(
    suggestion: ActiveSuggestion.ShareAchievement,
    onExecuteShare: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(24.dp))
                .border(1.dp, NeonGreen.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                .testTag("share_achievement_modal"),
            color = DarkSurface
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .background(NeonGreen.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                            .border(1.dp, NeonGreen.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "SMART SUGGESTION • TELEMETRY TROPHY",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonGreen,
                            fontFamily = MonospaceFont,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("share_modal_close")
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Close modal", tint = TextMuted)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = suggestion.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = suggestion.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Achievement Graphic Display Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(SurfaceCard)
                        .border(1.dp, SurfaceBorder, RoundedCornerShape(16.dp))
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "ACHIEVEMENT UNLOCKED",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                            fontFamily = MonospaceFont,
                            letterSpacing = 2.sp
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = suggestion.metricHighlight,
                            style = MaterialTheme.typography.displayMedium,
                            color = ElectricCyan,
                            fontFamily = MonospaceFont,
                            fontWeight = FontWeight.Black,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "TRACKED BY BREEZERIDE TELEMETRY",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonGreen,
                            fontFamily = MonospaceFont,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Actions
                Button(
                    onClick = { onExecuteShare(suggestion.shareText) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("execute_share_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonGreen,
                        contentColor = OnAccentColor
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "SHARE WITH RIDING COMMUNITY",
                        fontWeight = FontWeight.Bold,
                        fontFamily = MonospaceFont,
                        fontSize = 13.sp
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = ClipData.newPlainText("BreezeRide Achievement", suggestion.shareText)
                        clipboard.setPrimaryClip(clip)
                        Toast.makeText(context, "Copied achievement text to clipboard!", Toast.LENGTH_SHORT).show()
                        onDismiss()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("copy_share_text_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, SurfaceBorder)
                ) {
                    Text(
                        text = "COPY TEXT TO CLIPBOARD",
                        color = TextSecondary,
                        fontFamily = MonospaceFont,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

/**
 * 3. Smart Update Suggestion Modal (Optional or Critical)
 */
@Composable
fun UpdateSuggestionModal(
    suggestion: ActiveSuggestion.SuggestUpdate,
    onDismiss: () -> Unit
) {
    val isCritical = suggestion.severity == UpdateSeverity.CRITICAL
    var isSimulatingDownload by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableStateOf(0f) }
    var isUpdateComplete by remember { mutableStateOf(false) }

    LaunchedEffect(isSimulatingDownload) {
        if (isSimulatingDownload) {
            downloadProgress = 0f
            while (downloadProgress < 1.0f) {
                delay(120)
                downloadProgress += 0.08f
            }
            downloadProgress = 1.0f
            isUpdateComplete = true
            delay(1000)
            onDismiss()
        }
    }

    Dialog(
        onDismissRequest = { if (!isCritical) onDismiss() },
        properties = DialogProperties(
            dismissOnBackPress = !isCritical,
            dismissOnClickOutside = !isCritical,
            usePlatformDefaultWidth = false
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(24.dp))
                .border(
                    width = 1.dp,
                    color = if (isCritical) AlertRed else ElectricCyan,
                    shape = RoundedCornerShape(24.dp)
                )
                .testTag("update_suggestion_modal"),
            color = DarkSurface
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Tag
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                color = if (isCritical) AlertRed.copy(alpha = 0.2f) else ElectricCyan.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .border(
                                width = 1.dp,
                                color = if (isCritical) AlertRed else ElectricCyan,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (isCritical) "CRITICAL SAFETY PATCH v${suggestion.version}" else "SYSTEM UPDATE AVAILABLE v${suggestion.version}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isCritical) AlertRed else ElectricCyan,
                            fontFamily = MonospaceFont,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (!isCritical) {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("update_modal_close")
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = "Close modal", tint = TextMuted)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Icon(
                    imageVector = if (isCritical) Icons.Filled.Warning else Icons.Filled.SystemUpdate,
                    contentDescription = null,
                    tint = if (isCritical) AlertRed else ElectricCyan,
                    modifier = Modifier.size(48.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = if (isCritical) "Critical Safety Update Required" else "BreezeRide v${suggestion.version} Available",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = if (isCritical)
                        "This release contains urgent fixes for emergency crash detection sensors. Please update before your next ride."
                    else
                        "A new version is available with improved telemetry calibration and ghost replays.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Release Notes Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceCard)
                        .border(1.dp, SurfaceBorder, RoundedCornerShape(14.dp))
                        .padding(14.dp)
                ) {
                    Column {
                        Text(
                            text = "WHAT'S NEW IN THIS RELEASE:",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                            fontFamily = MonospaceFont,
                            fontSize = 10.sp
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = suggestion.releaseNotes,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary,
                            fontFamily = MonospaceFont,
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                if (isSimulatingDownload) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (isUpdateComplete) "UPDATE APPLIED!" else "DOWNLOADING PATCH...",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isUpdateComplete) NeonGreen else ElectricCyan,
                                fontFamily = MonospaceFont
                            )
                            Text(
                                text = "${(downloadProgress * 100).toInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextPrimary,
                                fontFamily = MonospaceFont
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        LinearProgressIndicator(
                            progress = { downloadProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape),
                            color = if (isUpdateComplete) NeonGreen else ElectricCyan,
                            trackColor = SurfaceBorder
                        )
                    }
                } else {
                    Button(
                        onClick = { isSimulatingDownload = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("apply_update_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isCritical) AlertRed else ElectricCyan,
                            contentColor = OnAccentColor
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isCritical) "INSTALL CRITICAL PATCH NOW" else "UPDATE BREEZERIDE NOW",
                            fontWeight = FontWeight.Bold,
                            fontFamily = MonospaceFont,
                            fontSize = 13.sp
                        )
                    }

                    if (!isCritical) {
                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Skip version / Remind me later",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextMuted,
                            fontFamily = MonospaceFont,
                            modifier = Modifier
                                .clickable { onDismiss() }
                                .padding(8.dp)
                                .testTag("skip_update_button")
                        )
                    }
                }
            }
        }
    }
}

/**
 * 4. Top Optional Update Banner for Non-Modal Display
 */
@Composable
fun SmartUpdateBanner(
    version: String,
    releaseNotes: String,
    onUpdateClicked: () -> Unit,
    onDismissClicked: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceCard)
            .border(1.dp, ElectricCyan.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
            .padding(12.dp)
            .testTag("smart_update_banner")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(ElectricCyan.copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.SystemUpdate, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(20.dp))
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "BreezeRide v$version Available",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Tap to review release notes & install",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(
                    onClick = onUpdateClicked,
                    modifier = Modifier.height(36.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = OnAccentColor),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp)
                ) {
                    Text("UPDATE", fontWeight = FontWeight.Bold, fontFamily = MonospaceFont, fontSize = 11.sp)
                }

                Spacer(modifier = Modifier.width(4.dp))

                IconButton(
                    onClick = onDismissClicked,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Dismiss update banner", tint = TextMuted)
                }
            }
        }
    }
}

/**
 * 4. Bike Maintenance Interval Alert Modal
 */
@Composable
fun MaintenanceAlertModal(
    suggestion: ActiveSuggestion.MaintenanceAlert,
    onServiceComponent: () -> Unit,
    onDismiss: () -> Unit
) {
    val isOverdue = suggestion.isOverdue
    val accentColor = if (isOverdue) AlertRed else AlertOrange
    val progress = ((suggestion.targetIntervalMiles - suggestion.remainingMiles.coerceAtLeast(0.0)) / suggestion.targetIntervalMiles)
        .coerceIn(0.0, 1.0).toFloat()

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(24.dp))
                .border(width = 1.dp, color = accentColor, shape = RoundedCornerShape(24.dp))
                .testTag("maintenance_alert_modal"),
            color = DarkSurface
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header Tag
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .background(color = accentColor.copy(alpha = 0.15f), shape = RoundedCornerShape(12.dp))
                            .border(width = 1.dp, color = accentColor, shape = RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (isOverdue) "🚨 SERVICE OVERDUE" else "🔧 SERVICE DUE SOON",
                            style = MaterialTheme.typography.labelSmall,
                            color = accentColor,
                            fontFamily = MonospaceFont,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Filled.Close, contentDescription = "Dismiss", tint = TextMuted)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .background(accentColor.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isOverdue) Icons.Filled.Warning else Icons.Filled.Build,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = suggestion.componentName,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontFamily = MonospaceFont
                )

                Text(
                    text = "CATEGORY: ${suggestion.category.uppercase()} • ODOMETER: ${String.format(Locale.US, "%.0f", suggestion.currentOdometerMiles)} MI",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                    fontFamily = MonospaceFont
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Progress Bar Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceCard,
                    border = androidx.compose.foundation.BorderStroke(1.dp, SurfaceBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Interval Usage (${suggestion.targetIntervalMiles.toInt()} mi)",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted,
                                fontFamily = MonospaceFont
                            )
                            Text(
                                text = if (isOverdue) {
                                    "${kotlin.math.abs(suggestion.remainingMiles).toInt()} mi overdue"
                                } else {
                                    "${suggestion.remainingMiles.toInt()} mi left"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = accentColor,
                                fontWeight = FontWeight.Bold,
                                fontFamily = MonospaceFont
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = accentColor,
                            trackColor = SurfaceBorder
                        )
                    }
                }

                if (suggestion.notes.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceCard.copy(alpha = 0.5f)
                    ) {
                        Text(
                            text = "💡 Service Instructions:\n${suggestion.notes}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            modifier = Modifier.padding(12.dp),
                            fontSize = 11.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = onServiceComponent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .testTag("mark_serviced_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = OnAccentColor),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "MARK COMPONENT AS SERVICED",
                        fontWeight = FontWeight.Bold,
                        fontFamily = MonospaceFont,
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .testTag("dismiss_maintenance_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, SurfaceBorder)
                ) {
                    Text(
                        text = "REMIND ME LATER",
                        color = TextSecondary,
                        fontFamily = MonospaceFont,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}
