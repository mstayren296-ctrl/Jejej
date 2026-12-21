package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Vesper Studio — Dark Precision IDE semantic tokens
val AdminBg = Color(0xFF080B12)
val AdminSurface = Color(0xFF101520)
val AdminSurfaceElevated = Color(0xFF161E2E)
val AdminBorder = Color(0xFF253048)
val AdminBorderSubtle = Color(0xFF1A2236)
val AdminTextPrimary = Color(0xFFF1F5F9)
val AdminTextSecondary = Color(0xFF94A3B8)

// Studio Brand Accents (Electric Cyan + Live Emerald)
val StudioCyan = Color(0xFF06B6D4)
val StudioCyanBright = Color(0xFF22D3EE)
val StudioCyanSoft = Color(0xFF0E7490)
val AdminCrimson = Color(0xFFEF4444)
val AdminEmeraldColor = Color(0xFF10B981)
val AdminCobaltColor = Color(0xFF3B82F6)
val AdminAmberColor = Color(0xFFF59E0B)
val AdminVioletColor = Color(0xFF8B5CF6)

// Code Editor Syntax Highlighting Palette (One Dark / Tokyo Night inspired)
val EditorBackground = Color(0xFF0B0F19)
val EditorGutterBg = Color(0xFF0E1320)
val SyntaxKey = Color(0xFF38BDF8)       // sky cyan for JSON keys
val SyntaxString = Color(0xFF34D399)    // emerald green for strings
val SyntaxNumber = Color(0xFFFBBF24)    // amber gold for numbers
val SyntaxBoolean = Color(0xFFC084FC)   // violet for booleans / null
val SyntaxPunctuation = Color(0xFF64748B)
val SyntaxErrorBg = Color(0x33EF4444)

// Light mode tokens (optional)
val YouTubeLightSurface = Color(0xFFF1F5F9)
val YouTubeLightElevated = Color(0xFFE2E8F0)
val YouTubeLightCard = Color(0xFFFFFFFF)
val YouTubeBorder = Color(0xFFCBD5E1)
val YouTubeDarkText = Color(0xFF0F172A)
val YouTubeGrayText = Color(0xFF475569)

// Shared compatibility aliases
val YoutubeRed = StudioCyan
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
    @Composable get() = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)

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
    colors = listOf(StudioCyan, AdminEmeraldColor)
)

val ShimmerGoldBrush = Brush.linearGradient(
    colors = listOf(StudioCyan, AdminCobaltColor)
)

val StoryRingBrush = Brush.sweepGradient(
    colors = listOf(
        StudioCyan,
        AdminEmeraldColor,
        AdminCobaltColor,
        AdminVioletColor,
        StudioCyan
    )
)
