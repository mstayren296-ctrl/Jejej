package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Command Center semantic tokens
val AdminBg = Color(0xFF080B12)
val AdminSurface = Color(0xFF101520)
val AdminSurfaceElevated = Color(0xFF182032)
val AdminBorder = Color(0xFF253048)
val AdminBorderSubtle = Color(0xFF1A2236)
val AdminTextPrimary = Color(0xFFF1F5F9)
val AdminTextSecondary = Color(0xFF94A3B8)
val AdminCrimson = Color(0xFFEF4444)
val AdminEmeraldColor = Color(0xFF10B981)
val AdminCobaltColor = Color(0xFF3B82F6)
val AdminAmberColor = Color(0xFFF59E0B)
val AdminVioletColor = Color(0xFF8B5CF6)

// Light mode tokens (optional toggle if needed)
val YouTubeLightSurface = Color(0xFFF1F5F9)
val YouTubeLightElevated = Color(0xFFE2E8F0)
val YouTubeLightCard = Color(0xFFFFFFFF)
val YouTubeBorder = Color(0xFFCBD5E1)
val YouTubeDarkText = Color(0xFF0F172A)
val YouTubeGrayText = Color(0xFF475569)

// Existing shared token aliases mapped cleanly to Command Center palette
val YoutubeRed = AdminCrimson
val YouTubeDarkBg = AdminBg
val YouTubeDarkSurface = AdminSurface
val YouTubeDarkElevated = AdminSurfaceElevated
val YouTubeDarkBorder = AdminBorder
val YouTubeDarkPrimaryText = AdminTextPrimary
val YouTubeDarkSecondaryText = AdminTextSecondary

val ObsidianVoid: Color
    @Composable get() = MaterialTheme.colorScheme.background

val ObsidianSurface: Color
    @Composable get() = MaterialTheme.colorScheme.surface

val ObsidianElevated: Color
    @Composable get() = MaterialTheme.colorScheme.surfaceVariant

val GlassSurface: Color
    @Composable get() = MaterialTheme.colorScheme.surface

val GlassSurfaceSoft: Color
    @Composable get() = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.82f)

val GlassBorder: Color
    @Composable get() = MaterialTheme.colorScheme.outline

val GlassBorderSubtle: Color
    @Composable get() = MaterialTheme.colorScheme.outlineVariant

val ChampagneGold = AdminAmberColor
val ChampagneGoldBright = Color(0xFFFBBF24)
val AmberGlow = Color(0xFFD97706)
val RoseSilk = AdminCrimson
val IridescentViolet = AdminVioletColor

val DeepAmethyst: Color
    @Composable get() = MaterialTheme.colorScheme.surfaceVariant

val IvoryText: Color
    @Composable get() = MaterialTheme.colorScheme.onBackground

val MutedSilver: Color
    @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant

val DimSlate: Color
    @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)

val RubyError = Color(0xFFEF4444)
val EmeraldSuccess = AdminEmeraldColor

val LuxuryGradientBrush = Brush.linearGradient(
    colors = listOf(Color(0xFFEF4444), Color(0xFFB91C1C))
)

val ShimmerGoldBrush = Brush.linearGradient(
    colors = listOf(AdminCobaltColor, AdminVioletColor)
)

val StoryRingBrush = Brush.sweepGradient(
    colors = listOf(
        AdminCrimson,
        AdminAmberColor,
        AdminEmeraldColor,
        AdminCobaltColor,
        AdminCrimson
    )
)
