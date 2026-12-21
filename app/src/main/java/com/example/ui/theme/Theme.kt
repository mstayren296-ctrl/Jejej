package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val VesperLightColorScheme = lightColorScheme(
    primary = StudioCyanSoft,
    onPrimary = Color.White,
    primaryContainer = YouTubeLightSurface,
    onPrimaryContainer = YouTubeDarkText,
    secondary = AdminEmeraldColor,
    onSecondary = Color.White,
    secondaryContainer = YouTubeLightElevated,
    onSecondaryContainer = YouTubeDarkText,
    tertiary = AdminCobaltColor,
    onTertiary = Color.White,
    background = Color(0xFFF8FAFC),
    onBackground = YouTubeDarkText,
    surface = YouTubeLightCard,
    onSurface = YouTubeDarkText,
    surfaceVariant = YouTubeLightElevated,
    onSurfaceVariant = YouTubeGrayText,
    outline = YouTubeBorder,
    outlineVariant = Color(0xFFE2E8F0),
    error = AdminCrimson,
    onError = Color.White
)

private val VesperDarkColorScheme = darkColorScheme(
    primary = StudioCyan,
    onPrimary = Color(0xFF041318),
    primaryContainer = AdminSurfaceElevated,
    onPrimaryContainer = AdminTextPrimary,
    secondary = AdminEmeraldColor,
    onSecondary = Color(0xFF022014),
    secondaryContainer = AdminSurfaceElevated,
    onSecondaryContainer = AdminTextPrimary,
    tertiary = AdminCobaltColor,
    onTertiary = Color.White,
    background = AdminBg,
    onBackground = AdminTextPrimary,
    surface = AdminSurface,
    onSurface = AdminTextPrimary,
    surfaceVariant = AdminSurfaceElevated,
    onSurfaceVariant = AdminTextSecondary,
    outline = AdminBorder,
    outlineVariant = AdminBorderSubtle,
    error = Color(0xFFF87171),
    onError = Color.Black
)

val VesperShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

@Composable
fun VesperTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) VesperDarkColorScheme else VesperLightColorScheme,
        typography = VesperTypography,
        shapes = VesperShapes,
        content = content
    )
}
