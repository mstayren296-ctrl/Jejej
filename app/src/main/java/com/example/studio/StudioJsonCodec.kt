package com.example.studio

import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

object StudioJsonCodec {

    private val SUPPORTED_BLOCK_TYPES = setOf(
        "hero_banner",
        "image_card",
        "announcement_box",
        "button_row",
        "stats_grid",
        "chip_row",
        "feed_card",
        "text_block",
        "feature_banner",
        "spacer",
        "divider"
    )

    fun toPrettyJson(schema: LiveUiSchema): String {
        val root = JSONObject().apply {
            put("version", schema.version)
            put("screen", schema.screen)
            if (schema.note.isNotBlank()) put("note", schema.note)

            put(
                "branding",
                JSONObject().apply {
                    put("appName", schema.branding.appName)
                    put("tagline", schema.branding.tagline)
                    put("logoUrl", schema.branding.logoUrl)
                    put("splashLogoUrl", schema.branding.splashLogoUrl)
                    put("badgeText", schema.branding.badgeText)
                    put("supportUrl", schema.branding.supportUrl)
                }
            )

            put(
                "update",
                JSONObject().apply {
                    put("forceUpdate", schema.update.forceUpdate)
                    put("showUpdateDialog", schema.update.showUpdateDialog)
                    put("latestVersionName", schema.update.latestVersionName)
                    put("latestVersionCode", schema.update.latestVersionCode)
                    put("minRequiredVersionCode", schema.update.minRequiredVersionCode)
                    put("updateTitle", schema.update.updateTitle)
                    put("updateMessage", schema.update.updateMessage)
                    put("updateButtonText", schema.update.updateButtonText)
                    put("updateUrl", schema.update.updateUrl)
                    put("changelog", schema.update.changelog)
                    put("allowSkip", schema.update.allowSkip)
                }
            )

            put(
                "theme",
                JSONObject().apply {
                    put("mode", schema.theme.mode)
                    put("primaryColor", schema.theme.primaryColor)
                    put("accentColor", schema.theme.accentColor)
                    put("backgroundColor", schema.theme.backgroundColor)
                    put("surfaceColor", schema.theme.surfaceColor)
                    put("textColor", schema.theme.textColor)
                    put("mutedTextColor", schema.theme.mutedTextColor)
                    put("cornerRadiusDp", schema.theme.cornerRadiusDp)
                }
            )

            put(
                "topBar",
                JSONObject().apply {
                    put("title", schema.topBar.title)
                    put("badgeText", schema.topBar.badgeText)
                    put("showSearch", schema.topBar.showSearch)
                    put("showNotificationDot", schema.topBar.showNotificationDot)
                }
            )

            put(
                "flags",
                JSONObject().apply {
                    put("isAppShutdown", schema.flags.isAppShutdown)
                    put("shutdownTitle", schema.flags.shutdownTitle)
                    put("shutdownMessage", schema.flags.shutdownMessage)
                    put("maintenanceEta", schema.flags.maintenanceEta)
                    put("announcementEnabled", schema.flags.announcementEnabled)
                    put("announcementText", schema.flags.announcementText)
                    put("announcementType", schema.flags.announcementType)
                    put("readOnlyMode", schema.flags.readOnlyMode)
                    put("uploadsDisabled", schema.flags.uploadsDisabled)
                    put("shortsDisabled", schema.flags.shortsDisabled)
                    put("photoPostsDisabled", schema.flags.photoPostsDisabled)
                    put("commentsDisabled", schema.flags.commentsDisabled)
                    put("likesDisabled", schema.flags.likesDisabled)
                    put("signupsDisabled", schema.flags.signupsDisabled)
                    put("groupCallsDisabled", schema.flags.groupCallsDisabled)
                    put("searchDisabled", schema.flags.searchDisabled)
                }
            )

            val blocksArr = JSONArray()
            schema.blocks.forEach { block ->
                blocksArr.put(blockToJson(block))
            }
            put("blocks", blocksArr)
        }
        return root.toString(2)
    }

    private fun blockToJson(b: LiveUiBlock): JSONObject = JSONObject().apply {
        put("type", b.type)
        if (b.id.isNotBlank()) put("id", b.id)
        when (b.type) {
            "spacer" -> put("heightDp", b.heightDp)
            "divider" -> if (b.colorHex.isNotBlank()) put("colorHex", b.colorHex)
            "stats_grid" -> {
                if (b.title.isNotBlank()) put("title", b.title)
                val itemsArr = JSONArray()
                b.statItems.forEach { s ->
                    itemsArr.put(
                        JSONObject().apply {
                            put("label", s.label)
                            put("value", s.value)
                            put("accentHex", s.accentHex)
                        }
                    )
                }
                put("items", itemsArr)
            }
            "chip_row" -> {
                val itemsArr = JSONArray()
                b.chipItems.forEach { c ->
                    itemsArr.put(
                        JSONObject().apply {
                            put("label", c.label)
                            if (c.action.isNotBlank()) put("action", c.action)
                        }
                    )
                }
                put("items", itemsArr)
            }
            else -> {
                if (b.badge.isNotBlank()) put("badge", b.badge)
                if (b.title.isNotBlank()) put("title", b.title)
                if (b.subtitle.isNotBlank()) put("subtitle", b.subtitle)
                if (b.meta.isNotBlank()) put("meta", b.meta)
                if (b.buttonText.isNotBlank()) put("buttonText", b.buttonText)
                if (b.secondaryButtonText.isNotBlank()) put("secondaryButtonText", b.secondaryButtonText)
                if (b.action.isNotBlank()) put("action", b.action)
                if (b.secondaryAction.isNotBlank()) put("secondaryAction", b.secondaryAction)
                if (b.imageUrl.isNotBlank()) put("imageUrl", b.imageUrl)
                if (b.colorHex.isNotBlank()) put("colorHex", b.colorHex)
                if (b.gradientStart.isNotBlank()) put("gradientStart", b.gradientStart)
                if (b.gradientEnd.isNotBlank()) put("gradientEnd", b.gradientEnd)
                if (b.type == "button_row" || b.style != "filled") put("style", b.style)
                if (b.type == "text_block" && b.align != "start") put("align", b.align)
            }
        }
    }

    fun formatJson(raw: String): Result<String> = try {
        val obj = JSONObject(raw.trim())
        Result.success(obj.toString(2))
    } catch (e: Exception) {
        Result.failure(e)
    }

    fun parse(raw: String): LiveUiParseResult {
        val trimmed = raw.trim()
        if (trimmed.isBlank()) {
            return LiveUiParseResult.Invalid("JSON কোড খালি রাখা যাবে না।", lineHint = 1)
        }
        val root = try {
            JSONObject(trimmed)
        } catch (e: JSONException) {
            val hint = extractErrorLine(trimmed, e.message.orEmpty())
            return LiveUiParseResult.Invalid(
                message = "JSON সিনট্যাক্স ভুল: ${e.message ?: "অবৈধ ফরম্যাট"}",
                lineHint = hint
            )
        }

        val warnings = mutableListOf<String>()

        val brandingObj = root.optJSONObject("branding")
        val branding = if (brandingObj != null) {
            LiveBrandingConfig(
                appName = brandingObj.optString("appName", "Vesper"),
                tagline = brandingObj.optString("tagline", "Social Video & Live Lounge"),
                logoUrl = brandingObj.optString("logoUrl", ""),
                splashLogoUrl = brandingObj.optString("splashLogoUrl", ""),
                badgeText = brandingObj.optString("badgeText", "LIVE"),
                supportUrl = brandingObj.optString("supportUrl", "")
            )
        } else {
            LiveBrandingConfig()
        }

        val updateObj = root.optJSONObject("update")
        val update = if (updateObj != null) {
            val latestCode = updateObj.optInt("latestVersionCode", 2).coerceAtLeast(1)
            val minCode = updateObj.optInt("minRequiredVersionCode", latestCode).coerceAtLeast(1)
            LiveForceUpdateConfig(
                forceUpdate = updateObj.optBoolean("forceUpdate", false),
                showUpdateDialog = updateObj.optBoolean("showUpdateDialog", false),
                latestVersionName = updateObj.optString("latestVersionName", "2.0.0"),
                latestVersionCode = latestCode,
                minRequiredVersionCode = minCode,
                updateTitle = updateObj.optString("updateTitle", "নতুন আপডেট চলে এসেছে!"),
                updateMessage = updateObj.optString(
                    "updateMessage",
                    "নতুন লোগো ও ডিজাইন পেতে এখনই আপডেট করুন। আপডেট না করলে অ্যাপ ব্যবহার করা যাবে না।"
                ),
                updateButtonText = updateObj.optString("updateButtonText", "এখনই আপডেট করুন"),
                updateUrl = updateObj.optString("updateUrl", ""),
                changelog = updateObj.optString("changelog", ""),
                allowSkip = updateObj.optBoolean("allowSkip", false)
            )
        } else {
            LiveForceUpdateConfig()
        }

        if (update.forceUpdate && update.updateUrl.isBlank()) {
            warnings.add("forceUpdate চালু আছে, কিন্তু updateUrl খালি আছে।")
        }

        val themeObj = root.optJSONObject("theme")
        val theme = if (themeObj != null) {
            val primary = themeObj.optString("primaryColor", "#06B6D4")
            val accent = themeObj.optString("accentColor", "#10B981")
            val bg = themeObj.optString("backgroundColor", "#080B12")
            val surface = themeObj.optString("surfaceColor", "#101520")
            val text = themeObj.optString("textColor", "#F1F5F9")
            val muted = themeObj.optString("mutedTextColor", "#94A3B8")
            listOf(
                "primaryColor" to primary,
                "accentColor" to accent,
                "backgroundColor" to bg,
                "surfaceColor" to surface,
                "textColor" to text
            ).forEach { (key, value) ->
                if (!isValidHexColor(value)) {
                    warnings.add("theme.$key এর কালার কোড ('$value') সঠিক নয়।")
                }
            }
            LiveThemeTokens(
                mode = themeObj.optString("mode", "dark").lowercase().let { if (it == "light") "light" else "dark" },
                primaryColor = primary,
                accentColor = accent,
                backgroundColor = bg,
                surfaceColor = surface,
                textColor = text,
                mutedTextColor = muted,
                cornerRadiusDp = themeObj.optInt("cornerRadiusDp", 16).coerceIn(4, 28)
            )
        } else {
            LiveThemeTokens()
        }

        val topBarObj = root.optJSONObject("topBar")
        val topBar = if (topBarObj != null) {
            LiveTopBarConfig(
                title = topBarObj.optString("title", branding.appName),
                badgeText = topBarObj.optString("badgeText", branding.badgeText),
                showSearch = topBarObj.optBoolean("showSearch", true),
                showNotificationDot = topBarObj.optBoolean("showNotificationDot", true)
            )
        } else {
            LiveTopBarConfig(title = branding.appName, badgeText = branding.badgeText)
        }

        val flagsObj = root.optJSONObject("flags")
        val flags = if (flagsObj != null) {
            LiveAppFlags(
                isAppShutdown = flagsObj.optBoolean("isAppShutdown", false),
                shutdownTitle = flagsObj.optString("shutdownTitle", "অ্যাপ আপগ্রেড চলছে"),
                shutdownMessage = flagsObj.optString("shutdownMessage", "Scheduled updates in progress."),
                maintenanceEta = flagsObj.optString("maintenanceEta", "শীঘ্রই ফিরে আসছি"),
                announcementEnabled = flagsObj.optBoolean("announcementEnabled", false),
                announcementText = flagsObj.optString("announcementText", ""),
                announcementType = flagsObj.optString("announcementType", "info"),
                readOnlyMode = flagsObj.optBoolean("readOnlyMode", false),
                uploadsDisabled = flagsObj.optBoolean("uploadsDisabled", false),
                shortsDisabled = flagsObj.optBoolean("shortsDisabled", false),
                photoPostsDisabled = flagsObj.optBoolean("photoPostsDisabled", false),
                commentsDisabled = flagsObj.optBoolean("commentsDisabled", false),
                likesDisabled = flagsObj.optBoolean("likesDisabled", false),
                signupsDisabled = flagsObj.optBoolean("signupsDisabled", false),
                groupCallsDisabled = flagsObj.optBoolean("groupCallsDisabled", false),
                searchDisabled = flagsObj.optBoolean("searchDisabled", false)
            )
        } else {
            LiveAppFlags(announcementEnabled = false, announcementText = "")
        }

        val blocksArr = root.optJSONArray("blocks")
        val blocks = mutableListOf<LiveUiBlock>()
        if (blocksArr != null) {
            for (i in 0 until blocksArr.length()) {
                val obj = blocksArr.optJSONObject(i) ?: continue
                val type = obj.optString("type", "").trim().lowercase()
                if (type.isBlank()) {
                    return LiveUiParseResult.Invalid("blocks[$i] এ 'type' ফিল্ড আবশ্যক।")
                }
                if (type !in SUPPORTED_BLOCK_TYPES) {
                    warnings.add("blocks[$i]: অজানা টাইপ '$type'।")
                }
                val statItems = mutableListOf<LiveStatItem>()
                val chipItems = mutableListOf<LiveChipItem>()
                val itemsArr = obj.optJSONArray("items")
                if (itemsArr != null) {
                    for (j in 0 until itemsArr.length()) {
                        val itemObj = itemsArr.optJSONObject(j) ?: continue
                        when (type) {
                            "stats_grid" -> statItems.add(
                                LiveStatItem(
                                    label = itemObj.optString("label", "Metric"),
                                    value = itemObj.optString("value", "0"),
                                    accentHex = itemObj.optString("accentHex", theme.primaryColor)
                                )
                            )
                            "chip_row" -> chipItems.add(
                                LiveChipItem(
                                    label = itemObj.optString("label", "Tag"),
                                    action = itemObj.optString("action", "")
                                )
                            )
                        }
                    }
                }
                blocks.add(
                    LiveUiBlock(
                        id = obj.optString("id", "blk_${i + 1}"),
                        type = type,
                        title = obj.optString("title", ""),
                        subtitle = obj.optString("subtitle", ""),
                        badge = obj.optString("badge", ""),
                        meta = obj.optString("meta", ""),
                        buttonText = obj.optString("buttonText", ""),
                        secondaryButtonText = obj.optString("secondaryButtonText", ""),
                        action = obj.optString("action", ""),
                        secondaryAction = obj.optString("secondaryAction", ""),
                        imageUrl = obj.optString("imageUrl", ""),
                        colorHex = obj.optString("colorHex", ""),
                        gradientStart = obj.optString("gradientStart", ""),
                        gradientEnd = obj.optString("gradientEnd", ""),
                        style = obj.optString("style", "filled"),
                        align = obj.optString("align", "start"),
                        heightDp = obj.optInt("heightDp", 12).coerceIn(4, 64),
                        statItems = statItems,
                        chipItems = chipItems
                    )
                )
            }
        }

        return LiveUiParseResult.Valid(
            schema = LiveUiSchema(
                version = root.optString("version", "2.0.0").ifBlank { "2.0.0" },
                screen = root.optString("screen", "global_update").ifBlank { "global_update" },
                note = root.optString("note", ""),
                branding = branding,
                update = update,
                theme = theme,
                topBar = topBar,
                flags = flags,
                blocks = blocks
            ),
            warnings = warnings
        )
    }

    fun snippetForType(type: String): String = when (type) {
        "hero_banner" -> """
{
  "type": "hero_banner",
  "badge": "NEW UPDATE",
  "title": "নতুন হিরো ব্যানার শিরোনাম",
  "subtitle": "এখান থেকে সরাসরি আপনার অ্যাপের ডিজাইন ও অফার আপডেট করুন।",
  "buttonText": "এখনই দেখুন",
  "action": "vesper://explore",
  "gradientStart": "#0891B2",
  "gradientEnd": "#0F172A"
}
        """.trimIndent()
        "button_row" -> """
{
  "type": "button_row",
  "buttonText": "আপডেট করুন",
  "action": "vesper://update",
  "secondaryButtonText": "বিস্তারিত",
  "secondaryAction": "vesper://changelog",
  "style": "filled"
}
        """.trimIndent()
        "announcement_box" -> """
{
  "type": "announcement_box",
  "title": "জরুরি আপডেট নোটিশ",
  "subtitle": "নতুন লোগো ও ডিজাইন চালু হয়েছে, এখনই আপডেট নিন।",
  "colorHex": "#F59E0B"
}
        """.trimIndent()
        "stats_grid" -> """
{
  "type": "stats_grid",
  "title": "আপডেট সারাংশ",
  "items": [
    { "label": "ভার্সন", "value": "v2.0", "accentHex": "#06B6D4" },
    { "label": "স্পিড", "value": "+40%", "accentHex": "#10B981" },
    { "label": "ফিক্স", "value": "12টি", "accentHex": "#F59E0B" }
  ]
}
        """.trimIndent()
        "chip_row" -> """
{
  "type": "chip_row",
  "items": [
    { "label": "সব", "action": "vesper://feed" },
    { "label": "ট্রেন্ডিং", "action": "vesper://trending" },
    { "label": "শর্টস", "action": "vesper://shorts" }
  ]
}
        """.trimIndent()
        "feed_card" -> """
{
  "type": "feed_card",
  "badge": "FEATURED",
  "title": "ফিচার্ড ভিডিও কার্ড প্রিভিউ",
  "subtitle": "@vesper_official • 24K ভিউ",
  "meta": "4:18",
  "accentHex": "#EF4444",
  "action": "vesper://watch/featured"
}
        """.trimIndent()
        "image_card" -> """
{
  "type": "image_card",
  "badge": "PROMO",
  "title": "কাস্টম লোগো ও ব্যানার কার্ড",
  "subtitle": "ইমেজ লিংক বদলালেই সাথে সাথে বদলে যাবে।",
  "imageUrl": "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=800",
  "buttonText": "খুলুন",
  "action": "vesper://campaign"
}
        """.trimIndent()
        "feature_banner" -> """
{
  "type": "feature_banner",
  "badge": "NEW",
  "title": "নতুন ভয়েস লাউঞ্জ মোড",
  "subtitle": "বন্ধুদের সাথে সরাসরি লাইভ আড্ডা দিন।",
  "action": "vesper://lounge"
}
        """.trimIndent()
        "text_block" -> """
{
  "type": "text_block",
  "title": "নতুন সেকশন হেডিং",
  "subtitle": "এখানে আপনার অ্যাপের যেকোনো টেক্সট লিখুন।"
}
        """.trimIndent()
        "divider" -> """{ "type": "divider" }"""
        else -> """{ "type": "spacer", "heightDp": 16 }"""
    }

    fun insertBlockIntoJson(currentJson: String, snippetJson: String): Result<String> = try {
        val root = JSONObject(currentJson.trim())
        val blocks = root.optJSONArray("blocks") ?: JSONArray().also { root.put("blocks", it) }
        blocks.put(JSONObject(snippetJson))
        Result.success(root.toString(2))
    } catch (e: Exception) {
        Result.failure(e)
    }

    fun updateToRtdbMap(
        update: LiveForceUpdateConfig,
        branding: LiveBrandingConfig,
        theme: LiveThemeTokens,
        updatedBy: String
    ): Map<String, Any> = hashMapOf(
        "forceUpdate" to update.forceUpdate,
        "showUpdateDialog" to (update.forceUpdate || update.showUpdateDialog),
        "latestVersionName" to update.latestVersionName,
        "latestVersionCode" to update.latestVersionCode,
        "minRequiredVersionCode" to update.minRequiredVersionCode,
        "updateTitle" to update.updateTitle,
        "updateMessage" to update.updateMessage,
        "updateButtonText" to update.updateButtonText,
        "updateUrl" to update.updateUrl,
        "changelog" to update.changelog,
        "allowSkip" to if (update.forceUpdate) false else update.allowSkip,
        "appName" to branding.appName,
        "tagline" to branding.tagline,
        "logoUrl" to branding.logoUrl,
        "splashLogoUrl" to branding.splashLogoUrl,
        "badgeText" to branding.badgeText,
        "supportUrl" to branding.supportUrl,
        "primaryColor" to theme.primaryColor,
        "accentColor" to theme.accentColor,
        "backgroundColor" to theme.backgroundColor,
        "surfaceColor" to theme.surfaceColor,
        "updatedAtMillis" to System.currentTimeMillis(),
        "updatedBy" to updatedBy
    )

    fun flagsToAppConfigMap(
        flags: LiveAppFlags,
        update: LiveForceUpdateConfig,
        branding: LiveBrandingConfig,
        theme: LiveThemeTokens,
        updatedBy: String
    ): Map<String, Any> {
        val now = System.currentTimeMillis()
        return hashMapOf(
            "isAppShutdown" to flags.isAppShutdown,
            "shutdownTitle" to flags.shutdownTitle,
            "shutdownMessage" to flags.shutdownMessage,
            "maintenanceEta" to flags.maintenanceEta,
            "announcementEnabled" to flags.announcementEnabled,
            "announcementText" to flags.announcementText,
            "announcementType" to flags.announcementType,
            "readOnlyMode" to flags.readOnlyMode,
            "uploadsDisabled" to flags.uploadsDisabled,
            "shortsDisabled" to flags.shortsDisabled,
            "photoPostsDisabled" to flags.photoPostsDisabled,
            "commentsDisabled" to flags.commentsDisabled,
            "likesDisabled" to flags.likesDisabled,
            "signupsDisabled" to flags.signupsDisabled,
            "groupCallsDisabled" to flags.groupCallsDisabled,
            "searchDisabled" to flags.searchDisabled,
            // Force Update + Branding mirrored straight onto system/appConfig too
            "forceUpdate" to update.forceUpdate,
            "latestVersionName" to update.latestVersionName,
            "latestVersionCode" to update.latestVersionCode,
            "minRequiredVersionCode" to update.minRequiredVersionCode,
            "updateTitle" to update.updateTitle,
            "updateMessage" to update.updateMessage,
            "updateUrl" to update.updateUrl,
            "changelog" to update.changelog,
            "appName" to branding.appName,
            "logoUrl" to branding.logoUrl,
            "primaryColor" to theme.primaryColor,
            "accentColor" to theme.accentColor,
            "updatedAtMillis" to now,
            "updatedBy" to updatedBy
        )
    }

    private fun extractErrorLine(text: String, message: String): Int? {
        val regex = Regex("at character (\\d+)")
        val match = regex.find(message) ?: return null
        val index = match.groupValues[1].toIntOrNull() ?: return null
        val safeIdx = index.coerceIn(0, text.length)
        return text.substring(0, safeIdx).count { it == '\n' } + 1
    }
}
