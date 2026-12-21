package com.example.studio

import androidx.compose.ui.graphics.Color

data class LiveBrandingConfig(
    val appName: String = "Vesper",
    val tagline: String = "Social Video & Live Lounge",
    val logoUrl: String = "",
    val splashLogoUrl: String = "",
    val badgeText: String = "LIVE",
    val supportUrl: String = ""
)

data class LiveForceUpdateConfig(
    val forceUpdate: Boolean = false,
    val showUpdateDialog: Boolean = false,
    val latestVersionName: String = "2.0.0",
    val latestVersionCode: Int = 2,
    val minRequiredVersionCode: Int = 2,
    val updateTitle: String = "নতুন আপডেট চলে এসেছে!",
    val updateMessage: String = "নতুন লোগো, উন্নত ডিজাইন এবং গুরুত্বপূর্ণ ফিচার পেতে এখনই আপডেট করুন। আপডেট না করলে অ্যাপ ব্যবহার করা যাবে না।",
    val updateButtonText: String = "এখনই আপডেট করুন",
    val updateUrl: String = "https://play.google.com/store/apps",
    val changelog: String = "• নতুন লোগো ও মডার্ন ইন্টারফেস\n• দ্রুতগতির ভিডিও লোডিং\n• বাগ ফিক্স ও সিকিউরিটি আপডেট",
    val allowSkip: Boolean = false
)

data class LiveThemeTokens(
    val mode: String = "dark",
    val primaryColor: String = "#06B6D4",
    val accentColor: String = "#10B981",
    val backgroundColor: String = "#080B12",
    val surfaceColor: String = "#101520",
    val textColor: String = "#F1F5F9",
    val mutedTextColor: String = "#94A3B8",
    val cornerRadiusDp: Int = 16
)

data class LiveTopBarConfig(
    val title: String = "Vesper",
    val badgeText: String = "LIVE",
    val showSearch: Boolean = true,
    val showNotificationDot: Boolean = true
)

data class LiveStatItem(
    val label: String,
    val value: String,
    val accentHex: String = "#06B6D4"
)

data class LiveChipItem(
    val label: String,
    val action: String = ""
)

data class LiveUiBlock(
    val id: String = "",
    val type: String = "text_block",
    val title: String = "",
    val subtitle: String = "",
    val badge: String = "",
    val meta: String = "",
    val buttonText: String = "",
    val secondaryButtonText: String = "",
    val action: String = "",
    val secondaryAction: String = "",
    val imageUrl: String = "",
    val colorHex: String = "",
    val gradientStart: String = "",
    val gradientEnd: String = "",
    val style: String = "filled",
    val align: String = "start",
    val heightDp: Int = 12,
    val statItems: List<LiveStatItem> = emptyList(),
    val chipItems: List<LiveChipItem> = emptyList()
)

data class LiveAppFlags(
    val isAppShutdown: Boolean = false,
    val shutdownTitle: String = "অ্যাপ আপগ্রেড চলছে",
    val shutdownMessage: String = "আমরা নতুন লোগো ও ফিচার আপডেট করছি। অনুগ্রহ করে কিছুক্ষণ পর আবার চেষ্টা করুন।",
    val maintenanceEta: String = "শীঘ্রই ফিরে আসছি",
    val announcementEnabled: Boolean = true,
    val announcementText: String = "নতুন আপডেট চালু হয়েছে! অ্যাপ আপডেট করে নতুন ডিজাইন উপভোগ করুন।",
    val announcementType: String = "info",
    val readOnlyMode: Boolean = false,
    val uploadsDisabled: Boolean = false,
    val shortsDisabled: Boolean = false,
    val photoPostsDisabled: Boolean = false,
    val commentsDisabled: Boolean = false,
    val likesDisabled: Boolean = false,
    val signupsDisabled: Boolean = false,
    val groupCallsDisabled: Boolean = false,
    val searchDisabled: Boolean = false
)

data class LiveUiSchema(
    val version: String = "2.0.0",
    val screen: String = "global_update",
    val note: String = "",
    val branding: LiveBrandingConfig = LiveBrandingConfig(),
    val update: LiveForceUpdateConfig = LiveForceUpdateConfig(),
    val theme: LiveThemeTokens = LiveThemeTokens(),
    val topBar: LiveTopBarConfig = LiveTopBarConfig(),
    val flags: LiveAppFlags = LiveAppFlags(),
    val blocks: List<LiveUiBlock> = emptyList()
)

data class LiveUiVersionRecord(
    val id: String = "",
    val version: String = "2.0.0",
    val screen: String = "global_update",
    val releaseNote: String = "",
    val schemaJson: String = "",
    val publishedBy: String = "",
    val publishedAtMillis: Long = 0L,
    val blockCount: Int = 0,
    val primaryColor: String = "#06B6D4",
    val appTitle: String = "Vesper",
    val logoUrl: String = "",
    val forceUpdate: Boolean = false,
    val latestVersionCode: Int = 1,
    val isRollback: Boolean = false
)

sealed interface LiveUiParseResult {
    data class Valid(
        val schema: LiveUiSchema,
        val warnings: List<String> = emptyList()
    ) : LiveUiParseResult

    data class Invalid(
        val message: String,
        val lineHint: Int? = null
    ) : LiveUiParseResult
}

data class StudioTemplate(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val accentHex: String,
    val schema: LiveUiSchema
)

fun parseHexColor(hex: String, fallback: Color): Color {
    val clean = hex.trim().removePrefix("#")
    val parsed = when (clean.length) {
        6 -> clean.toLongOrNull(16)?.or(0xFF000000L)
        8 -> clean.toLongOrNull(16)
        else -> null
    } ?: return fallback
    return Color(parsed.toInt())
}

fun isValidHexColor(hex: String): Boolean {
    val clean = hex.trim().removePrefix("#")
    return (clean.length == 6 || clean.length == 8) && clean.all {
        it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F'
    }
}

fun formatStudioTimestamp(millis: Long): String {
    if (millis <= 0L) return "এখনো পাবলিশ হয়নি"
    val diffMs = (System.currentTimeMillis() - millis).coerceAtLeast(0L)
    return when {
        diffMs < 60_000L -> "এইমাত্র"
        diffMs < 3_600_000L -> "${diffMs / 60_000L} মিনিট আগে"
        diffMs < 86_400_000L -> "${diffMs / 3_600_000L} ঘন্টা আগে"
        else -> {
            val fmt = java.text.SimpleDateFormat("dd MMM, hh:mm a", java.util.Locale.US)
            fmt.format(java.util.Date(millis))
        }
    }
}

fun bumpPatchVersion(version: String): String {
    val parts = version.trim().removePrefix("v").split(".").mapNotNull { it.toIntOrNull() }
    return if (parts.size >= 3) {
        "${parts[0]}.${parts[1]}.${parts[2] + 1}"
    } else if (parts.size == 2) {
        "${parts[0]}.${parts[1] + 1}.0"
    } else {
        "2.0.1"
    }
}
