package com.example.studio

object StudioTemplates {

    val all: List<StudioTemplate> = listOf(
        StudioTemplate(
            id = "force_update_v2",
            title = "ফোর্স আপডেট (লক মোড)",
            subtitle = "আপডেট না করলে ইউজার অ্যাপ চালাতে পারবে না + নতুন লোগো",
            category = "Force Update",
            accentHex = "#EF4444",
            schema = LiveUiSchema(
                version = "2.0.0",
                screen = "global_update",
                note = "বাধ্যতামূলক আপডেট রিলিজ — নতুন লোগো ও ডিজাইন",
                branding = LiveBrandingConfig(
                    appName = "Vesper",
                    tagline = "Social Video & Live Lounge",
                    logoUrl = "",
                    splashLogoUrl = "",
                    badgeText = "v2.0"
                ),
                update = LiveForceUpdateConfig(
                    forceUpdate = true,
                    showUpdateDialog = true,
                    latestVersionName = "2.0.0",
                    latestVersionCode = 2,
                    minRequiredVersionCode = 2,
                    updateTitle = "নতুন আপডেট চলে এসেছে!",
                    updateMessage = "আমরা নতুন লোগো, দ্রুত ইন্টারফেস ও গুরুত্বপূর্ণ আপগ্রেড যুক্ত করেছি। অ্যাপটি চালিয়ে যেতে এখনই আপডেট করুন।",
                    updateButtonText = "এখনই আপডেট করুন",
                    updateUrl = "https://play.google.com/store/apps",
                    changelog = "• সম্পূর্ণ নতুন লোগো ও ব্র্যান্ড কালার\n• দ্রুতগতির ভিডিও প্লেব্যাক ও শর্টস\n• নিরাপত্তা ও পারফরম্যান্স উন্নতি",
                    allowSkip = false
                ),
                theme = LiveThemeTokens(
                    mode = "dark",
                    primaryColor = "#06B6D4",
                    accentColor = "#10B981",
                    backgroundColor = "#080B12",
                    surfaceColor = "#101520",
                    textColor = "#F1F5F9",
                    mutedTextColor = "#94A3B8",
                    cornerRadiusDp = 16
                ),
                topBar = LiveTopBarConfig(
                    title = "Vesper",
                    badgeText = "v2.0",
                    showSearch = true,
                    showNotificationDot = true
                ),
                flags = LiveAppFlags(
                    announcementEnabled = true,
                    announcementText = "নতুন ভার্সন v2.0.0 চালু হয়েছে! এখনই আপডেট করুন।",
                    announcementType = "warning"
                ),
                blocks = listOf(
                    LiveUiBlock(
                        id = "hero_main",
                        type = "hero_banner",
                        badge = "REQUIRED UPDATE",
                        title = "নতুন Vesper v2.0 এখন লাইভ",
                        subtitle = "নতুন লোগো ও ডিজাইন দেখতে অ্যাপটি আপডেট করে নিন।",
                        buttonText = "এখনই আপডেট করুন",
                        action = "vesper://update",
                        gradientStart = "#0E7490",
                        gradientEnd = "#0F172A"
                    ),
                    LiveUiBlock(
                        id = "stats_row",
                        type = "stats_grid",
                        title = "নতুন রিলিজ সারাংশ",
                        statItems = listOf(
                            LiveStatItem("ভার্সন", "v2.0", "#06B6D4"),
                            LiveStatItem("স্পিড", "+40%", "#10B981"),
                            LiveStatItem("নিরাপত্তা", "100%", "#F59E0B")
                        )
                    )
                )
            )
        ),
        StudioTemplate(
            id = "rebrand_logo",
            title = "লোগো ও কালার রি-ব্র্যান্ড",
            subtitle = "সরাসরি নতুন অ্যাপ নাম, লোগো URL ও উৎসব থিম পরিবর্তন",
            category = "Branding",
            accentHex = "#F59E0B",
            schema = LiveUiSchema(
                version = "2.1.0",
                screen = "global_update",
                note = "নতুন লোগো ও গোল্ডেন থিম আপডেট",
                branding = LiveBrandingConfig(
                    appName = "Vesper Pro",
                    tagline = "নতুন রূপে আপনার ভিডিও প্ল্যাটফর্ম",
                    logoUrl = "",
                    badgeText = "PRO"
                ),
                update = LiveForceUpdateConfig(
                    forceUpdate = false,
                    showUpdateDialog = true,
                    latestVersionName = "2.1.0",
                    latestVersionCode = 3,
                    minRequiredVersionCode = 1,
                    updateTitle = "নতুন লোগো ও থিম এসেছে",
                    updateMessage = "নতুন গোল্ডেন ব্র্যান্ডিং উপভোগ করতে আপডেট করে নিন।",
                    updateButtonText = "আপডেট নিন",
                    updateUrl = "https://play.google.com/store/apps",
                    changelog = "• নতুন লোগো ও আইকন\n• গোল্ডেন ফেস্টিভ্যাল থিম",
                    allowSkip = true
                ),
                theme = LiveThemeTokens(
                    mode = "dark",
                    primaryColor = "#F59E0B",
                    accentColor = "#EF4444",
                    backgroundColor = "#0D0A09",
                    surfaceColor = "#1A1412",
                    textColor = "#FEF3C7",
                    mutedTextColor = "#D6BFA0",
                    cornerRadiusDp = 20
                ),
                topBar = LiveTopBarConfig(
                    title = "Vesper Pro",
                    badgeText = "PRO",
                    showSearch = true,
                    showNotificationDot = true
                ),
                flags = LiveAppFlags(
                    announcementEnabled = true,
                    announcementText = "নতুন লোগো ও ব্র্যান্ডিং আপডেট লাইভ হয়েছে!",
                    announcementType = "promo"
                ),
                blocks = listOf(
                    LiveUiBlock(
                        id = "rebrand_hero",
                        type = "hero_banner",
                        badge = "NEW BRAND",
                        title = "নতুন লোগো ও স্টাইল!",
                        subtitle = "সরাসরি কোড আপডেটের মাধ্যমে সম্পূর্ণ লুক পরিবর্তন করা হয়েছে।",
                        buttonText = "এক্সপ্লোর করুন",
                        action = "vesper://home",
                        gradientStart = "#B45309",
                        gradientEnd = "#7F1D1D"
                    )
                )
            )
        ),
        StudioTemplate(
            id = "cinema_crimson",
            title = "সিনেমা ক্রিমসন ডিজাইন",
            subtitle = "YouTube/Cinema লাল অ্যাকসেন্টসহ পরিষ্কার ভিডিও লেআউট",
            category = "UI Theme",
            accentHex = "#06B6D4",
            schema = LiveUiSchema(
                version = "2.2.0",
                screen = "global_update",
                note = "সিনেমাটিক লাল থিম ও লাইভ লেআউট",
                branding = LiveBrandingConfig(
                    appName = "Vesper",
                    tagline = "Watch • Shorts • Live Lounge",
                    logoUrl = "",
                    badgeText = "HD"
                ),
                update = LiveForceUpdateConfig(
                    forceUpdate = false,
                    latestVersionName = "2.2.0",
                    latestVersionCode = 4,
                    minRequiredVersionCode = 2,
                    updateTitle = "নতুন সিনেমা থিম",
                    updateMessage = "নতুন লাল অ্যাকসেন্ট ও দ্রুত ভিডিও কার্ড উপভোগ করুন।",
                    updateButtonText = "আপডেট করুন",
                    updateUrl = "https://play.google.com/store/apps",
                    changelog = "• ক্রিমসন ভিডিও থিম\n• দ্রুত লোডিং কার্ড"
                ),
                theme = LiveThemeTokens(
                    mode = "dark",
                    primaryColor = "#EF4444",
                    accentColor = "#3B82F6",
                    backgroundColor = "#09090B",
                    surfaceColor = "#141417",
                    textColor = "#FAFAFA",
                    mutedTextColor = "#A1A1AA",
                    cornerRadiusDp = 12
                ),
                topBar = LiveTopBarConfig(
                    title = "Vesper",
                    badgeText = "HD",
                    showSearch = true,
                    showNotificationDot = false
                ),
                flags = LiveAppFlags(
                    announcementEnabled = false,
                    announcementText = ""
                ),
                blocks = listOf(
                    LiveUiBlock(
                        id = "cinema_chips",
                        type = "chip_row",
                        chipItems = listOf(
                            LiveChipItem("হোম", "vesper://home"),
                            LiveChipItem("সিনেমা", "vesper://cinema"),
                            LiveChipItem("শর্টস", "vesper://shorts")
                        )
                    ),
                    LiveUiBlock(
                        id = "cinema_feed_1",
                        type = "feed_card",
                        badge = "4K HDR",
                        title = "সিনেমাটিক ট্রাভেল ডকুমেন্টারি — রাতের ঢাকা",
                        subtitle = "@studio_frame • 120K ভিউ",
                        meta = "12:15",
                        colorHex = "#EF4444",
                        action = "vesper://watch/dhaka-night"
                    )
                )
            )
        ),
        StudioTemplate(
            id = "maintenance_notice",
            title = "জরুরি রক্ষণাবেক্ষণ পজ",
            subtitle = "সব ইউজারের জন্য সাময়িক অ্যাপ বন্ধ রাখার পজ স্ক্রিন",
            category = "System",
            accentHex = "#F59E0B",
            schema = LiveUiSchema(
                version = "2.0.1",
                screen = "global_update",
                note = "সাময়িক সার্ভার আপগ্রেড",
                branding = LiveBrandingConfig(
                    appName = "Vesper",
                    tagline = "Maintenance Mode",
                    logoUrl = "",
                    badgeText = "PAUSED"
                ),
                update = LiveForceUpdateConfig(
                    forceUpdate = true,
                    showUpdateDialog = true,
                    latestVersionName = "2.0.1",
                    latestVersionCode = 2,
                    minRequiredVersionCode = 2,
                    updateTitle = "সিস্টেম আপগ্রেড চলছে",
                    updateMessage = "নতুন আপডেট ইনস্টল করতে নিচের বাটনে চাপ দিন অথবা কিছুক্ষণ অপেক্ষা করুন।",
                    updateButtonText = "আপডেট চেক করুন",
                    updateUrl = "https://play.google.com/store/apps",
                    changelog = "• জরুরি সিস্টেম মেইনটেন্যান্স\n• নতুন নিরাপত্তা আপডেট"
                ),
                theme = LiveThemeTokens(
                    mode = "dark",
                    primaryColor = "#EF4444",
                    accentColor = "#F59E0B",
                    backgroundColor = "#0B0A10",
                    surfaceColor = "#181520",
                    textColor = "#F8FAFC",
                    mutedTextColor = "#94A3B8",
                    cornerRadiusDp = 18
                ),
                topBar = LiveTopBarConfig(
                    title = "Vesper",
                    badgeText = "PAUSED",
                    showSearch = false,
                    showNotificationDot = false
                ),
                flags = LiveAppFlags(
                    isAppShutdown = true,
                    shutdownTitle = "অ্যাপ আপগ্রেড চলছে",
                    shutdownMessage = "আমরা নতুন লোগো ও ডিজাইন যুক্ত করছি। কিছুক্ষণ পর আবার চেষ্টা করুন।",
                    maintenanceEta = "আনুমানিক ৩০ মিনিট",
                    announcementEnabled = true,
                    announcementText = "রক্ষণাবেক্ষণ কাজ চলছে — দ্রুতই চালু হবে।",
                    announcementType = "warning"
                ),
                blocks = listOf(
                    LiveUiBlock(
                        id = "maint_box",
                        type = "announcement_box",
                        title = "সিস্টেম আপগ্রেড চলছে",
                        subtitle = "আমাদের টিম লাইভ আপডেট পুশ করছে।",
                        colorHex = "#EF4444"
                    )
                )
            )
        )
    )

    val defaultSchema: LiveUiSchema = all.first().schema
    val defaultJson: String = StudioJsonCodec.toPrettyJson(defaultSchema)
}
