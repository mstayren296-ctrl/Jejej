package com.example.studio

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.AdminAmberColor
import com.example.ui.theme.AdminCrimson
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.OutfitDisplayFamily

/**
 * Exact preview of the non-dismissible Blocking Force Update screen that pops up
 * inside the User App when forceUpdate == true or userVersion < minRequiredVersionCode.
 */
@Composable
fun ForceUpdateGatePreview(
    schema: LiveUiSchema,
    modifier: Modifier = Modifier,
    onUpdateTap: (String) -> Unit = {}
) {
    val bg = parseHexColor(schema.theme.backgroundColor, Color(0xFF080B12))
    val surface = parseHexColor(schema.theme.surfaceColor, Color(0xFF101520))
    val primary = parseHexColor(schema.theme.primaryColor, Color(0xFF06B6D4))
    val accent = parseHexColor(schema.theme.accentColor, Color(0xFF10B981))
    val textColor = parseHexColor(schema.theme.textColor, Color(0xFFF1F5F9))
    val mutedColor = parseHexColor(schema.theme.mutedTextColor, Color(0xFF94A3B8))
    val onPrimary = if (primary.luminance() > 0.45f) Color(0xFF081018) else Color.White

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(primary.copy(alpha = 0.20f), bg, bg)
                )
            )
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = surface,
            shape = RoundedCornerShape(schema.theme.cornerRadiusDp.dp),
            border = BorderStroke(1.2.dp, primary.copy(alpha = 0.45f)),
            shadowElevation = 12.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Live Updated App Logo inside the Force Update popup!
                if (schema.branding.logoUrl.isNotBlank()) {
                    AsyncImage(
                        model = schema.branding.logoUrl,
                        contentDescription = schema.branding.appName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(18.dp))
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Brush.linearGradient(listOf(primary, accent))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.SystemUpdate,
                            contentDescription = null,
                            tint = onPrimary,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                // Required / Force Lock Badge
                Surface(
                    color = if (schema.update.forceUpdate) AdminCrimson.copy(alpha = 0.16f) else primary.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(
                        0.8.dp,
                        if (schema.update.forceUpdate) AdminCrimson.copy(alpha = 0.55f) else primary.copy(alpha = 0.5f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = if (schema.update.forceUpdate) AdminCrimson else primary,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = if (schema.update.forceUpdate) {
                                "বাধ্যতামূলক আপডেট • v${schema.update.latestVersionName}"
                            } else {
                                "নতুন ভার্সন • v${schema.update.latestVersionName}"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (schema.update.forceUpdate) AdminCrimson else primary
                        )
                    }
                }

                Text(
                    text = schema.branding.appName.ifBlank { "Vesper" },
                    style = MaterialTheme.typography.labelMedium,
                    color = mutedColor
                )

                Text(
                    text = schema.update.updateTitle.ifBlank { "নতুন আপডেট চলে এসেছে!" },
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = textColor,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = schema.update.updateMessage.ifBlank {
                        "নতুন লোগো ও ডিজাইন পেতে এখনই আপডেট করুন। আপডেট না করলে অ্যাপ ব্যবহার করা যাবে না।"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = mutedColor,
                    textAlign = TextAlign.Center
                )

                if (schema.update.changelog.isNotBlank()) {
                    Surface(
                        color = bg.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.08f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "নতুন কী এসেছে:",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = primary
                            )
                            Text(
                                text = schema.update.changelog,
                                style = MaterialTheme.typography.bodySmall,
                                color = textColor.copy(alpha = 0.9f)
                            )
                        }
                    }
                }

                Button(
                    onClick = { onUpdateTap(schema.update.updateUrl.ifBlank { "https://play.google.com/store/apps" }) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = primary,
                        contentColor = onPrimary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                ) {
                    Text(
                        text = schema.update.updateButtonText.ifBlank { "এখনই আপডেট করুন" },
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }

                if (schema.update.forceUpdate) {
                    Text(
                        text = "আপডেট না করলে অ্যাপটি ব্যবহার করা যাবে না।",
                        style = MaterialTheme.typography.labelSmall,
                        color = AdminAmberColor,
                        textAlign = TextAlign.Center
                    )
                } else if (schema.update.allowSkip) {
                    OutlinedButton(
                        onClick = { onUpdateTap("skip://dismiss") },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(0.8.dp, mutedColor.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Text("পরে আপডেট করব", color = mutedColor)
                    }
                }
            }
        }
    }
}

/**
 * Native Jetpack Compose Server-Driven UI (SDUI) Renderer.
 * Renders declarative JSON schemas into real, interactive Material 3 UI live with custom Logo URL.
 */
@Composable
fun LiveUiCanvas(
    schema: LiveUiSchema,
    modifier: Modifier = Modifier,
    overrideLightMode: Boolean? = null,
    onAction: (String) -> Unit = {}
) {
    val isLight = overrideLightMode ?: (schema.theme.mode == "light")
    val bgColor = if (overrideLightMode == null) {
        parseHexColor(schema.theme.backgroundColor, if (isLight) Color(0xFFF8FAFC) else Color(0xFF080B12))
    } else if (isLight) Color(0xFFF8FAFC) else Color(0xFF080B12)

    val surfaceColor = if (overrideLightMode == null) {
        parseHexColor(schema.theme.surfaceColor, if (isLight) Color.White else Color(0xFF101520))
    } else if (isLight) Color.White else Color(0xFF101520)

    val textColor = if (overrideLightMode == null) {
        parseHexColor(schema.theme.textColor, if (isLight) Color(0xFF0F172A) else Color(0xFFF1F5F9))
    } else if (isLight) Color(0xFF0F172A) else Color(0xFFF1F5F9)

    val mutedColor = if (overrideLightMode == null) {
        parseHexColor(schema.theme.mutedTextColor, if (isLight) Color(0xFF475569) else Color(0xFF94A3B8))
    } else if (isLight) Color(0xFF475569) else Color(0xFF94A3B8)

    val primaryColor = parseHexColor(schema.theme.primaryColor, Color(0xFF06B6D4))
    val accentColor = parseHexColor(schema.theme.accentColor, Color(0xFF10B981))
    val borderColor = if (isLight) Color(0xFFE2E8F0) else Color(0xFF253048)
    val radius = schema.theme.cornerRadiusDp.dp
    val onPrimaryColor = if (primaryColor.luminance() > 0.45f) Color(0xFF081018) else Color.White

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(bgColor)
    ) {
        // Dynamic Top Bar with Live Custom Logo!
        Surface(
            color = surfaceColor,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (schema.branding.logoUrl.isNotBlank()) {
                    AsyncImage(
                        model = schema.branding.logoUrl,
                        contentDescription = schema.branding.appName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Brush.linearGradient(listOf(primaryColor, accentColor))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Bolt,
                            contentDescription = null,
                            tint = onPrimaryColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = schema.branding.appName.ifBlank { schema.topBar.title.ifBlank { "Vesper" } },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val badge = schema.branding.badgeText.ifBlank { schema.topBar.badgeText }
                if (badge.isNotBlank()) {
                    Spacer(Modifier.width(6.dp))
                    Surface(
                        color = primaryColor.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(0.7.dp, primaryColor.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = primaryColor,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(Modifier.weight(1f))
                if (schema.topBar.showSearch) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "সার্চ",
                        tint = mutedColor,
                        modifier = Modifier
                            .size(20.dp)
                            .clickable { onAction("vesper://search") }
                    )
                    Spacer(Modifier.width(10.dp))
                }
                if (schema.topBar.showNotificationDot) {
                    Box {
                        Icon(
                            imageVector = Icons.Filled.Notifications,
                            contentDescription = "নোটিফিকেশন",
                            tint = mutedColor,
                            modifier = Modifier
                                .size(20.dp)
                                .clickable { onAction("vesper://notifications") }
                        )
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFEF4444))
                                .align(Alignment.TopEnd)
                        )
                    }
                }
            }
        }
        HorizontalDivider(color = borderColor, thickness = 0.8.dp)

        if (schema.flags.isAppShutdown) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Spacer(Modifier.height(16.dp))
                Surface(
                    color = Color(0xFFEF4444).copy(alpha = 0.14f),
                    shape = CircleShape,
                    modifier = Modifier.size(64.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Build,
                            contentDescription = null,
                            tint = Color(0xFFEF4444),
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
                Text(
                    text = schema.flags.shutdownTitle.ifBlank { "অ্যাপ আপগ্রেড চলছে" },
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = textColor,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = schema.flags.shutdownMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = mutedColor,
                    textAlign = TextAlign.Center
                )
                Surface(
                    color = surfaceColor,
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, borderColor)
                ) {
                    Text(
                        text = "আনুমানিক সময়: ${schema.flags.maintenanceEta}",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFF59E0B),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
                Spacer(Modifier.height(20.dp))
            }
        } else {
            if (schema.flags.announcementEnabled && schema.flags.announcementText.isNotBlank()) {
                val annColor = when (schema.flags.announcementType.lowercase()) {
                    "warning" -> Color(0xFFF59E0B)
                    "error" -> Color(0xFFEF4444)
                    "promo" -> Color(0xFF10B981)
                    else -> primaryColor
                }
                Surface(
                    color = annColor.copy(alpha = 0.14f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Campaign,
                            contentDescription = null,
                            tint = annColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = schema.flags.announcementText,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = textColor,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (schema.blocks.isEmpty()) {
                    Surface(
                        color = surfaceColor,
                        shape = RoundedCornerShape(radius),
                        border = BorderStroke(1.dp, borderColor),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "blocks অ্যারে খালি আছে। কোড এডিটর থেকে কম্পোনেন্ট যোগ করুন।",
                            style = MaterialTheme.typography.bodySmall,
                            color = mutedColor,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                } else {
                    schema.blocks.forEach { block ->
                        when (block.type) {
                            "hero_banner" -> RenderHeroBanner(block, primaryColor, accentColor, schema.theme.cornerRadiusDp, onAction)
                            "image_card" -> RenderImageCard(block, surfaceColor, borderColor, textColor, mutedColor, primaryColor, onPrimaryColor, schema.theme.cornerRadiusDp, onAction)
                            "announcement_box" -> RenderAnnouncementBox(block, textColor, mutedColor, primaryColor, schema.theme.cornerRadiusDp)
                            "button_row" -> RenderButtonRow(block, primaryColor, onPrimaryColor, borderColor, textColor, schema.theme.cornerRadiusDp, onAction)
                            "stats_grid" -> RenderStatsGrid(block, surfaceColor, borderColor, textColor, mutedColor, schema.theme.cornerRadiusDp)
                            "chip_row" -> RenderChipRow(block, primaryColor, onPrimaryColor, surfaceColor, borderColor, textColor, onAction)
                            "feed_card" -> RenderFeedCard(block, surfaceColor, borderColor, textColor, mutedColor, primaryColor, schema.theme.cornerRadiusDp, onAction)
                            "feature_banner" -> RenderFeatureBanner(block, surfaceColor, borderColor, textColor, mutedColor, primaryColor, accentColor, schema.theme.cornerRadiusDp, onAction)
                            "text_block" -> RenderTextBlock(block, textColor, mutedColor)
                            "spacer" -> Spacer(Modifier.height(block.heightDp.dp))
                            "divider" -> HorizontalDivider(
                                color = if (block.colorHex.isNotBlank()) parseHexColor(block.colorHex, borderColor) else borderColor,
                                thickness = 1.dp
                            )
                            else -> Surface(
                                color = surfaceColor,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, borderColor),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Custom block: ${block.type}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                                    color = mutedColor,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RenderHeroBanner(
    block: LiveUiBlock,
    primaryColor: Color,
    accentColor: Color,
    radiusDp: Int,
    onAction: (String) -> Unit
) {
    val start = if (block.gradientStart.isNotBlank()) parseHexColor(block.gradientStart, primaryColor) else primaryColor
    val end = if (block.gradientEnd.isNotBlank()) parseHexColor(block.gradientEnd, Color(0xFF0F172A)) else Color(0xFF0F172A)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(radiusDp.dp))
            .background(Brush.linearGradient(listOf(start, end)))
            .clickable(enabled = block.action.isNotBlank()) { onAction(block.action) }
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (block.badge.isNotBlank()) {
                Surface(color = Color.White.copy(alpha = 0.18f), shape = RoundedCornerShape(999.dp)) {
                    Text(
                        text = block.badge,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            if (block.title.isNotBlank()) {
                Text(text = block.title, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
            }
            if (block.subtitle.isNotBlank()) {
                Text(text = block.subtitle, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.88f))
            }
            if (block.buttonText.isNotBlank()) {
                Spacer(Modifier.height(2.dp))
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape((radiusDp * 0.7f).coerceAtLeast(8f).dp),
                    modifier = Modifier.clickable { onAction(block.action.ifBlank { "vesper://hero" }) }
                ) {
                    Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(text = block.buttonText, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Color(0xFF0F172A))
                        Spacer(Modifier.width(6.dp))
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = accentColor, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun RenderImageCard(
    block: LiveUiBlock,
    surfaceColor: Color,
    borderColor: Color,
    textColor: Color,
    mutedColor: Color,
    primaryColor: Color,
    onPrimaryColor: Color,
    radiusDp: Int,
    onAction: (String) -> Unit
) {
    Surface(color = surfaceColor, shape = RoundedCornerShape(radiusDp.dp), border = BorderStroke(0.9.dp, borderColor), modifier = Modifier.fillMaxWidth()) {
        Column {
            if (block.imageUrl.isNotBlank()) {
                AsyncImage(model = block.imageUrl, contentDescription = block.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().height(140.dp))
            } else {
                Box(modifier = Modifier.fillMaxWidth().height(100.dp).background(primaryColor.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) {
                    Icon(imageVector = Icons.Outlined.Image, contentDescription = null, tint = primaryColor, modifier = Modifier.size(28.dp))
                }
            }
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (block.badge.isNotBlank()) Text(text = block.badge, style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold), color = primaryColor)
                if (block.title.isNotBlank()) Text(text = block.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = textColor)
                if (block.subtitle.isNotBlank()) Text(text = block.subtitle, style = MaterialTheme.typography.bodySmall, color = mutedColor)
                if (block.buttonText.isNotBlank()) {
                    Button(
                        onClick = { onAction(block.action.ifBlank { "vesper://card" }) },
                        colors = ButtonDefaults.buttonColors(containerColor = primaryColor, contentColor = onPrimaryColor),
                        shape = RoundedCornerShape((radiusDp * 0.65f).coerceAtLeast(8f).dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) { Text(block.buttonText, style = MaterialTheme.typography.labelMedium) }
                }
            }
        }
    }
}

@Composable
private fun RenderAnnouncementBox(block: LiveUiBlock, textColor: Color, mutedColor: Color, fallbackAccent: Color, radiusDp: Int) {
    val accent = if (block.colorHex.isNotBlank()) parseHexColor(block.colorHex, fallbackAccent) else fallbackAccent
    Surface(color = accent.copy(alpha = 0.12f), shape = RoundedCornerShape(radiusDp.dp), border = BorderStroke(0.9.dp, accent.copy(alpha = 0.45f)), modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
            Icon(imageVector = Icons.Outlined.Campaign, contentDescription = null, tint = accent, modifier = Modifier.padding(top = 2.dp).size(18.dp))
            Spacer(Modifier.width(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                if (block.title.isNotBlank()) Text(text = block.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = textColor)
                if (block.subtitle.isNotBlank()) Text(text = block.subtitle, style = MaterialTheme.typography.bodySmall, color = mutedColor)
            }
        }
    }
}

@Composable
private fun RenderButtonRow(block: LiveUiBlock, primaryColor: Color, onPrimaryColor: Color, borderColor: Color, textColor: Color, radiusDp: Int, onAction: (String) -> Unit) {
    val shape = RoundedCornerShape((radiusDp * 0.7f).coerceAtLeast(8f).dp)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        if (block.buttonText.isNotBlank()) {
            Button(
                onClick = { onAction(block.action.ifBlank { "vesper://primary" }) },
                shape = shape,
                colors = ButtonDefaults.buttonColors(containerColor = primaryColor, contentColor = onPrimaryColor),
                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
            ) { Text(text = block.buttonText, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis) }
        }
        if (block.secondaryButtonText.isNotBlank()) {
            OutlinedButton(
                onClick = { onAction(block.secondaryAction.ifBlank { "vesper://secondary" }) },
                shape = shape,
                border = BorderStroke(1.dp, borderColor),
                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
            ) { Text(text = block.secondaryButtonText, style = MaterialTheme.typography.labelLarge, color = textColor, maxLines = 1, overflow = TextOverflow.Ellipsis) }
        }
    }
}

@Composable
private fun RenderStatsGrid(block: LiveUiBlock, surfaceColor: Color, borderColor: Color, textColor: Color, mutedColor: Color, radiusDp: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (block.title.isNotBlank()) Text(text = block.title, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = mutedColor)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            block.statItems.take(4).forEach { item ->
                val accent = parseHexColor(item.accentHex, Color(0xFF06B6D4))
                Surface(color = surfaceColor, shape = RoundedCornerShape((radiusDp * 0.8f).coerceAtLeast(8f).dp), border = BorderStroke(0.8.dp, borderColor), modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(text = item.value, style = MaterialTheme.typography.titleMedium.copy(fontFamily = OutfitDisplayFamily, fontWeight = FontWeight.Bold), color = accent, maxLines = 1)
                        Text(text = item.label, style = MaterialTheme.typography.labelSmall, color = textColor.copy(alpha = 0.82f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

@Composable
private fun RenderChipRow(block: LiveUiBlock, primaryColor: Color, onPrimaryColor: Color, surfaceColor: Color, borderColor: Color, textColor: Color, onAction: (String) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        block.chipItems.forEachIndexed { idx, chip ->
            val selected = idx == 0
            Surface(
                color = if (selected) primaryColor else surfaceColor,
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(0.8.dp, if (selected) primaryColor else borderColor),
                modifier = Modifier.clickable { onAction(chip.action.ifBlank { "vesper://chip/${chip.label}" }) }
            ) {
                Text(text = chip.label, style = MaterialTheme.typography.labelMedium, color = if (selected) onPrimaryColor else textColor, modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp))
            }
        }
    }
}

@Composable
private fun RenderFeedCard(block: LiveUiBlock, surfaceColor: Color, borderColor: Color, textColor: Color, mutedColor: Color, primaryColor: Color, radiusDp: Int, onAction: (String) -> Unit) {
    val accent = if (block.colorHex.isNotBlank()) parseHexColor(block.colorHex, primaryColor) else primaryColor
    Surface(color = surfaceColor, shape = RoundedCornerShape(radiusDp.dp), border = BorderStroke(0.8.dp, borderColor), modifier = Modifier.fillMaxWidth().clickable { onAction(block.action.ifBlank { "vesper://watch" }) }) {
        Column {
            Box(modifier = Modifier.fillMaxWidth().aspectRatio(16f / 8.5f).background(Brush.linearGradient(listOf(accent.copy(alpha = 0.45f), Color(0xFF0F172A))))) {
                Surface(color = Color.Black.copy(alpha = 0.55f), shape = CircleShape, modifier = Modifier.size(44.dp).align(Alignment.Center)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(imageVector = Icons.Filled.PlayArrow, contentDescription = "প্লে", tint = Color.White, modifier = Modifier.size(24.dp))
                    }
                }
                if (block.badge.isNotBlank()) {
                    Surface(color = accent, shape = RoundedCornerShape(6.dp), modifier = Modifier.align(Alignment.TopStart).padding(10.dp)) {
                        Text(text = block.badge, style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily, fontSize = 9.sp, fontWeight = FontWeight.Bold), color = Color.White, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                }
                if (block.meta.isNotBlank()) {
                    Surface(color = Color.Black.copy(alpha = 0.72f), shape = RoundedCornerShape(5.dp), modifier = Modifier.align(Alignment.BottomEnd).padding(10.dp)) {
                        Text(text = block.meta, style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily), color = Color.White, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                }
            }
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(text = block.title.ifBlank { "ভিডিও শিরোনাম" }, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = textColor, maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (block.subtitle.isNotBlank()) Text(text = block.subtitle, style = MaterialTheme.typography.bodySmall, color = mutedColor)
            }
        }
    }
}

@Composable
private fun RenderFeatureBanner(block: LiveUiBlock, surfaceColor: Color, borderColor: Color, textColor: Color, mutedColor: Color, primaryColor: Color, accentColor: Color, radiusDp: Int, onAction: (String) -> Unit) {
    Surface(color = surfaceColor, shape = RoundedCornerShape(radiusDp.dp), border = BorderStroke(0.9.dp, borderColor), modifier = Modifier.fillMaxWidth().clickable { onAction(block.action.ifBlank { "vesper://feature" }) }) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(primaryColor.copy(alpha = 0.16f)), contentAlignment = Alignment.Center) {
                Icon(imageVector = Icons.Outlined.Bolt, contentDescription = null, tint = primaryColor, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(text = block.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = textColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (block.badge.isNotBlank()) {
                        Surface(color = accentColor.copy(alpha = 0.18f), shape = RoundedCornerShape(5.dp)) {
                            Text(text = block.badge, style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily, fontSize = 9.sp, fontWeight = FontWeight.Bold), color = accentColor, modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp))
                        }
                    }
                }
                if (block.subtitle.isNotBlank()) Text(text = block.subtitle, style = MaterialTheme.typography.bodySmall, color = mutedColor, maxLines = 2)
            }
            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = mutedColor, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun RenderTextBlock(block: LiveUiBlock, textColor: Color, mutedColor: Color) {
    val align = if (block.align == "center") TextAlign.Center else TextAlign.Start
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (block.title.isNotBlank()) Text(text = block.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = textColor, textAlign = align, modifier = Modifier.fillMaxWidth())
        if (block.subtitle.isNotBlank()) Text(text = block.subtitle, style = MaterialTheme.typography.bodySmall, color = mutedColor, textAlign = align, modifier = Modifier.fillMaxWidth())
    }
}
