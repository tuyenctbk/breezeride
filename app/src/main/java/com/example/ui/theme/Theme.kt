package com.example.ui.theme

import android.content.Context
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

enum class ThemeMode {
    DARK, LIGHT, SYSTEM
}

object AppThemeManager {
    var currentThemeMode by mutableStateOf(ThemeMode.SYSTEM)
    var isDarkThemeActive by mutableStateOf(true)

    val colors: ThemeColors
        get() = if (isDarkThemeActive) DarkColors else LightColors

    fun updateThemeMode(context: Context, mode: ThemeMode) {
        currentThemeMode = mode
        context.getSharedPreferences("breezeride_theme_prefs", Context.MODE_PRIVATE)
            .edit()
            .putString("theme_mode", mode.name)
            .apply()
    }

    fun loadThemeMode(context: Context) {
        val saved = context.getSharedPreferences("breezeride_theme_prefs", Context.MODE_PRIVATE)
            .getString("theme_mode", "SYSTEM") ?: "SYSTEM"
        currentThemeMode = try {
            ThemeMode.valueOf(saved)
        } catch (e: Exception) {
            ThemeMode.SYSTEM
        }
    }
}

interface ThemeColors {
    val background: Color
    val surface: Color
    val surfaceCard: Color
    val surfaceBorder: Color
    val textPrimary: Color
    val textSecondary: Color
    val textMuted: Color
    val electricCyan: Color
    val neonGreen: Color
    val alertOrange: Color
    val alertRed: Color
    val mutedCyan: Color
    val onAccent: Color
}

object DarkColors : ThemeColors {
    override val background = Color(0xFF000000)
    override val surface = Color(0xFF090D12)
    override val surfaceCard = Color(0xFF111822)
    override val surfaceBorder = Color(0xFF1E293B)
    override val textPrimary = Color(0xFFF1F5F9)
    override val textSecondary = Color(0xFF94A3B8)
    override val textMuted = Color(0xFF64748B)
    override val electricCyan = Color(0xFF00FFFF)
    override val neonGreen = Color(0xFF00FF88)
    override val alertOrange = Color(0xFFFF6B00)
    override val alertRed = Color(0xFFFF2A4B)
    override val mutedCyan = Color(0x3300FFFF)
    override val onAccent = Color(0xFF000000)
}

object LightColors : ThemeColors {
    override val background = Color(0xFFF8FAFC)
    override val surface = Color(0xFFFFFFFF)
    override val surfaceCard = Color(0xFFEDF2F7)
    override val surfaceBorder = Color(0xFFCBD5E1)
    override val textPrimary = Color(0xFF0F172A)
    override val textSecondary = Color(0xFF475569)
    override val textMuted = Color(0xFF94A3B8)
    override val electricCyan = Color(0xFF0284C7)
    override val neonGreen = Color(0xFF059669)
    override val alertOrange = Color(0xFFEA580C)
    override val alertRed = Color(0xFFDC2626)
    override val mutedCyan = Color(0x220284C7)
    override val onAccent = Color(0xFFFFFFFF)
}

private val ApexDarkColorScheme = darkColorScheme(
    primary = Color(0xFF00FFFF), // ElectricCyan
    onPrimary = Color(0xFF000000), // TotalBlack
    secondary = Color(0xFF00FF88), // NeonGreen
    onSecondary = Color(0xFF000000),
    tertiary = Color(0xFFFF6B00), // AlertOrange
    onTertiary = Color(0xFF000000),
    background = Color(0xFF000000),
    onBackground = Color(0xFFF1F5F9), // TextPrimary
    surface = Color(0xFF090D12), // DarkSurface
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF111822), // SurfaceCard
    onSurfaceVariant = Color(0xFF94A3B8), // TextSecondary
    outline = Color(0xFF1E293B), // SurfaceBorder
    error = Color(0xFFFF2A4B), // AlertRed
    onError = Color(0xFF000000)
)

private val ApexLightColorScheme = lightColorScheme(
    primary = Color(0xFF0284C7),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFF059669),
    onSecondary = Color(0xFFFFFFFF),
    tertiary = Color(0xFFEA580C),
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFF8FAFC),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFEDF2F7),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFFCBD5E1),
    error = Color(0xFFDC2626),
    onError = Color(0xFFFFFFFF)
)

@Composable
fun ApexTheme(
    content: @Composable () -> Unit
) {
    val systemInDark = isSystemInDarkTheme()
    
    // Dynamically calculate dark state
    AppThemeManager.isDarkThemeActive = when (AppThemeManager.currentThemeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> systemInDark
    }

    val colors = if (AppThemeManager.isDarkThemeActive) ApexDarkColorScheme else ApexLightColorScheme

    MaterialTheme(
        colorScheme = colors,
        typography = Typography,
        content = content
    )
}
