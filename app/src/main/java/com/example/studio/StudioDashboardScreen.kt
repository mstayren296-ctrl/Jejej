package com.example.studio

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.AppAdminConfig
import com.example.ui.theme.AdminAmberColor
import com.example.ui.theme.AdminCrimson
import com.example.ui.theme.AdminEmeraldColor
import com.example.ui.theme.AdminVioletColor
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.IvoryText
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.OutfitDisplayFamily
import com.example.ui.theme.StudioCyan

@Composable
fun StudioDashboardScreen(
    cloudState: CloudLiveUiState,
    appConfig: AppAdminConfig,
    activeSchema: LiveUiSchema,
    versionHistory: List<LiveUiVersionRecord>,
    hasUnsavedDraft: Boolean,
    isSyncingConfig: Boolean,
    onOpenCodeEditor: () -> Unit,
    onOpenBrandingEditor: () -> Unit,
    onOpenPreview: () -> Unit,
    onOpenVersions: () -> Unit,
    onLoadTemplate: (StudioTemplate) -> Unit,
    onToggleForceUpdate: (Boolean) -> Unit,
    onToggleMaintenance: (Boolean) -> Unit,
    onOpenConfigTab: () -> Unit,
    onPublishClick: () -> Unit
) {
    val liveRec = cloudState.versionRecord
    val isConnected = cloudState.rtdbConnected || cloudState.firestoreConnected
    val isForceLocked = cloudState.liveUpdate?.forceUpdate ?: activeSchema.update.forceUpdate
    val currentBrand = cloudState.liveBranding ?: activeSchema.branding
    val currentUpdate = cloudState.liveUpdate ?: activeSchema.update

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Force Update Lock Control Hero Card
        item {
            val heroStart = if (isForceLocked) Color(0xFF450A0A) else Color(0xFF0E4F63)
            val heroBorder = if (isForceLocked) AdminCrimson.copy(alpha = 0.65f) else StudioCyan.copy(alpha = 0.35f)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(listOf(heroStart, Color(0xFF101929), Color(0xFF0B111E)))
                    )
            ) {
                Surface(
                    color = Color.Transparent,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, heroBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = if (isConnected) AdminEmeraldColor.copy(alpha = 0.16f) else AdminAmberColor.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(999.dp),
                                border = BorderStroke(
                                    0.8.dp,
                                    if (isConnected) AdminEmeraldColor.copy(alpha = 0.5f) else AdminAmberColor.copy(alpha = 0.5f)
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (isConnected) Icons.Outlined.CloudDone else Icons.Outlined.CloudOff,
                                        contentDescription = null,
                                        tint = if (isConnected) AdminEmeraldColor else AdminAmberColor,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = if (isConnected) "social-b467d লাইভ সিঙ্ক" else "সংযোগ হচ্ছে...",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                        color = if (isConnected) AdminEmeraldColor else AdminAmberColor
                                    )
                                }
                            }

                            if (hasUnsavedDraft) {
                                Surface(
                                    color = AdminAmberColor.copy(alpha = 0.18f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "UNSAVED",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMonoFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = AdminAmberColor,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }

                        // Live Force Update Toggle Row
                        Surface(
                            color = Color.Black.copy(alpha = 0.28f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                0.9.dp,
                                if (isForceLocked) AdminCrimson.copy(alpha = 0.6f) else GlassBorder
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(11.dp))
                                        .background(
                                            if (isForceLocked) AdminCrimson.copy(alpha = 0.22f)
                                            else AdminEmeraldColor.copy(alpha = 0.16f)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isForceLocked) Icons.Outlined.Lock else Icons.Outlined.LockOpen,
                                        contentDescription = null,
                                        tint = if (isForceLocked) AdminCrimson else AdminEmeraldColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isForceLocked) "ফোর্স আপডেট চালু (লকড)" else "ফোর্স আপডেট বন্ধ",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (isForceLocked) Color(0xFFFCA5A5) else IvoryText
                                    )
                                    Text(
                                        text = if (isForceLocked) {
                                            "ইউজাররা v${currentUpdate.latestVersionName} আপডেট না করলে চালাতে পারবে না!"
                                        } else {
                                            "চালু করলে ইউজার অ্যাপের ভেতর বাধ্যতামূলক আপডেট আসবে।"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MutedSilver
                                    )
                                }
                                Switch(
                                    checked = isForceLocked,
                                    enabled = !isSyncingConfig,
                                    onCheckedChange = onToggleForceUpdate,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = AdminCrimson
                                    ),
                                    modifier = Modifier.testTag("dash_force_update_switch")
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "লাইভ রিলিজ ভার্সন",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedSilver
                                )
                                Text(
                                    text = "v${currentUpdate.latestVersionName} (code ${currentUpdate.latestVersionCode})",
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontFamily = OutfitDisplayFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = IvoryText
                                )
                                Text(
                                    text = liveRec?.let {
                                        "সর্বশেষ পুশ: ${formatStudioTimestamp(it.publishedAtMillis)}"
                                    } ?: "এখনো প্রথম আপডেট পুশ করা হয়নি",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedSilver
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onOpenCodeEditor,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = StudioCyan,
                                    contentColor = Color(0xFF041318)
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("dash_open_code_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Code,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("কোড এডিট", fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = onPublishClick,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AdminCrimson,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("dash_publish_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.RocketLaunch,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("আপডেট পুশ", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Live Logo & Branding Card
        item {
            val brandColor = parseHexColor(activeSchema.theme.primaryColor, StudioCyan)
            Surface(
                color = ObsidianSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(0.9.dp, GlassBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenBrandingEditor)
                    .testTag("dash_branding_card")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (currentBrand.logoUrl.isNotBlank()) {
                        AsyncImage(
                            model = currentBrand.logoUrl,
                            contentDescription = currentBrand.appName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            brandColor,
                                            parseHexColor(activeSchema.theme.accentColor, AdminEmeraldColor)
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Bolt,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ইউজার অ্যাপের বর্তমান লোগো ও নাম",
                            style = MaterialTheme.typography.labelSmall,
                            color = StudioCyan
                        )
                        Text(
                            text = currentBrand.appName.ifBlank { "Vesper" },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = IvoryText
                        )
                        Text(
                            text = if (currentBrand.logoUrl.isNotBlank()) "কাস্টম লোগো URL যুক্ত আছে" else "ডিফল্ট লোগো • বদলাতে ট্যাপ করুন",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSilver,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = MutedSilver,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Quick Controls Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "দ্রুত কন্ট্রোল",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = IvoryText
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        title = "লোগো ও আপডেট",
                        subtitle = "লোগো, নাম ও লিংক",
                        icon = Icons.Outlined.Brush,
                        accent = AdminVioletColor,
                        tag = "quick_branding_btn",
                        onClick = onOpenBrandingEditor,
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionTile(
                        title = "পপ-আপ প্রিভিউ",
                        subtitle = "ইউজার যা দেখবে",
                        icon = Icons.Outlined.PhoneAndroid,
                        accent = StudioCyan,
                        tag = "quick_preview_btn",
                        onClick = onOpenPreview,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        title = "অ্যাপ ফ্ল্যাগ",
                        subtitle = "ফিচার চালু/বন্ধ",
                        icon = Icons.Outlined.SystemUpdate,
                        accent = AdminAmberColor,
                        tag = "quick_config_btn",
                        onClick = onOpenConfigTab,
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionTile(
                        title = "রক্ষণাবেক্ষণ পজ",
                        subtitle = if (appConfig.isAppShutdown) "এখন পজ আছে" else "অ্যাপ চালু আছে",
                        icon = Icons.Outlined.Build,
                        accent = if (appConfig.isAppShutdown) AdminCrimson else AdminEmeraldColor,
                        tag = "quick_maintenance_btn",
                        onClick = {
                            if (!isSyncingConfig) onToggleMaintenance(!appConfig.isAppShutdown)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Starter Templates
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "রেডিমেড আপডেট টেমপ্লেট",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = IvoryText
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(StudioTemplates.all, key = { it.id }) { tpl ->
                        val accent = parseHexColor(tpl.accentHex, StudioCyan)
                        Surface(
                            color = ObsidianSurface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(0.9.dp, GlassBorder),
                            modifier = Modifier
                                .width(230.dp)
                                .clickable { onLoadTemplate(tpl) }
                                .testTag("template_card_${tpl.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .background(accent)
                                    )
                                    Surface(
                                        color = accent.copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = tpl.category,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = JetBrainsMonoFamily,
                                                fontSize = 10.sp
                                            ),
                                            color = accent,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = tpl.title,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = IvoryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = tpl.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedSilver,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "কোডে লোড করুন",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = accent
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Recent History
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "সাম্প্রতিক আপডেট হিস্ট্রি",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = IvoryText
                )
                Text(
                    text = "সব দেখুন",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = StudioCyan,
                    modifier = Modifier
                        .clickable { onOpenVersions() }
                        .padding(vertical = 12.dp, horizontal = 8.dp)
                )
            }
        }

        if (versionHistory.isEmpty()) {
            item {
                Surface(
                    color = ObsidianSurface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(0.9.dp, GlassBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.History,
                            contentDescription = null,
                            tint = MutedSilver,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "এখনো কোনো আপডেট পুশ হয়নি",
                                style = MaterialTheme.typography.titleSmall,
                                color = IvoryText
                            )
                            Text(
                                text = "লোগো বা কোড পরিবর্তন করে 'আপডেট পুশ' চাপলে এখানে দেখা যাবে।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedSilver
                            )
                        }
                    }
                }
            }
        } else {
            items(versionHistory.take(3), key = { it.id }) { rec ->
                Surface(
                    color = ObsidianSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(0.8.dp, if (rec.forceUpdate) AdminCrimson.copy(alpha = 0.45f) else GlassBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenVersions() }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    (if (rec.forceUpdate) AdminCrimson else StudioCyan).copy(alpha = 0.16f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (rec.forceUpdate) Icons.Outlined.Lock else Icons.Outlined.RocketLaunch,
                                contentDescription = null,
                                tint = if (rec.forceUpdate) AdminCrimson else StudioCyan,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = rec.releaseNote.ifBlank { "লাইভ আপডেট" },
                                style = MaterialTheme.typography.titleSmall,
                                color = IvoryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "v${rec.version} • ${if (rec.forceUpdate) "FORCE UPDATE" else "UI UPDATE"} • ${formatStudioTimestamp(rec.publishedAtMillis)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedSilver
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = MutedSilver,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = ObsidianSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(0.9.dp, GlassBorder),
        modifier = modifier
            .heightIn(min = 84.dp)
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = IvoryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSilver,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
