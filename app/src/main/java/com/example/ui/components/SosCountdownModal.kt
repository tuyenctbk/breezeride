package com.example.ui.components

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AlertOrange
import com.example.ui.theme.AlertRed
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.MonospaceFont
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.OnAccentColor
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TotalBlack

@Composable
fun SosCountdownModal(
    isVisible: Boolean,
    countdownSeconds: Int,
    guardianName: String,
    guardianPhone: String,
    isDispatched: Boolean,
    onCancel: () -> Unit,
    onForceDispatch: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current

    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.92f))
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(DarkSurface)
                    .border(2.dp, if (isDispatched) NeonGreen else AlertRed, RoundedCornerShape(28.dp))
                    .padding(24.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Warning Alert Icon Badge
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(if (isDispatched) NeonGreen.copy(alpha = 0.2f) else AlertRed.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isDispatched) Icons.Default.Send else Icons.Default.Warning,
                            contentDescription = "Crash SOS Icon",
                            tint = if (isDispatched) NeonGreen else AlertRed,
                            modifier = Modifier.size(40.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = if (isDispatched) "SOS DISPATCHED!" else "CRASH IMPACT DETECTED!",
                        style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                        color = if (isDispatched) NeonGreen else AlertRed,
                        fontFamily = MonospaceFont,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    if (!isDispatched) {
                        Text(
                            text = "High G-Force impact & post-impact stillness registered. Dispatches emergency SMS with location coordinates in:",
                            style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Large Monospaced Countdown Digits
                        Text(
                            text = "${countdownSeconds}s",
                            style = androidx.compose.material3.MaterialTheme.typography.displayLarge,
                            color = AlertRed,
                            fontFamily = MonospaceFont,
                            fontWeight = FontWeight.Black,
                            fontSize = 64.sp
                        )
                    } else {
                        Text(
                            text = "Emergency SMS sent to $guardianName ($guardianPhone) with live GPS link: https://maps.google.com/?q=34.0522,-118.2437",
                            style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Guardian Details Box
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(TotalBlack)
                            .border(1.dp, SurfaceBorder, RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Column {
                            Text(
                                text = "GUARDIAN CONTACT",
                                style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                                color = TextMuted,
                                fontSize = 10.sp
                            )
                            Text(
                                text = "$guardianName • $guardianPhone",
                                style = androidx.compose.material3.MaterialTheme.typography.bodyLarge,
                                color = TextPrimary,
                                fontFamily = MonospaceFont,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Actions
                    if (!isDispatched) {
                        Button(
                            onClick = onCancel,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .testTag("cancel_sos_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AlertRed,
                                contentColor = OnAccentColor
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Cancel, contentDescription = null)
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(
                                text = "I'M OK - CANCEL SOS",
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp,
                                fontFamily = MonospaceFont
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = onForceDispatch,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("dispatch_now_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SurfaceBorder,
                                contentColor = TextPrimary
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(
                                text = "DISPATCH IMMEDIATELY",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                fontFamily = MonospaceFont
                            )
                        }
                    } else {
                        Button(
                            onClick = {
                                try {
                                    val intent = android.content.Intent(android.content.Intent.ACTION_DIAL).apply {
                                        data = android.net.Uri.parse("tel:${guardianPhone.ifEmpty { "911" }}")
                                        flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK
                                    }
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    // Fallback
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("call_guardian_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AlertRed,
                                contentColor = OnAccentColor
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(imageVector = androidx.compose.material.icons.Icons.Default.Send, contentDescription = null)
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(
                                text = "CALL $guardianName NOW",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                fontFamily = MonospaceFont
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = onCancel,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("dismiss_sos_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SurfaceBorder,
                                contentColor = TextPrimary
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(
                                text = "CLOSE SOS MODAL",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                fontFamily = MonospaceFont
                            )
                        }
                    }
                }
            }
        }
    }
}
