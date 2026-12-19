package com.example.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CommentsDisabled
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.EditOff
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.HeartBroken
import androidx.compose.material.icons.filled.ImageNotSupported
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.PersonAddDisabled
import androidx.compose.material.icons.filled.PersonOff
import androidx.compose.material.icons.filled.PhoneDisabled
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.ReportOff
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppAdminConfig
import com.example.data.ContentReport
import com.example.data.GroupRoom
import com.example.data.PostItem
import com.example.data.UserProfile
import com.example.data.formatYouTubeCount
import com.example.ui.components.VesperTextField
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.RubyError
import com.example.ui.theme.YoutubeRed

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminHomeDashboardScreen(
    config: AppAdminConfig,
    users: List<UserProfile>,
    posts: List<PostItem>,
    reports: List<ContentReport>,
    groups: List<GroupRoom>,
    onNavigateBottomTab: (Int) -> Unit,
    onSelectUserForInspect: (UserProfile) -> Unit,
    onToggleFlag: (String, Boolean, String) -> Unit,
    onUpdateConfig: (Map<String, Any?>, String) -> Unit,
    onApplyPreset: (String) -> Unit,
    onAddBlockedKeyword: (String) -> Unit,
    onRemoveBlockedKeyword: (String) -> Unit,
    onClearBlockedKeywords: () -> Unit,
    onBulkUsers: (Long, Long, Long, Boolean?, Boolean, String) -> Unit,
    onBulkPosts: (List<PostItem>, String?, Long, Long, String) -> Unit,
    onClearResolvedReports: () -> Unit,
    onRecalculateStats: () -> Unit,
    onForceSync: () -> Unit
) {
    // 0 = Overview & 92 Features, 1 = Kill-Switches & Policy
    var subMode by remember { mutableIntStateOf(0) }
    var featureSearch by remember { mutableStateOf("") }
    var categoryFilter by remember { mutableStateOf("All") }

    var shutdownTitleDraft by remember(config.shutdownTitle) { mutableStateOf(config.shutdownTitle) }
    var shutdownMsgDraft by remember(config.shutdownMessage) { mutableStateOf(config.shutdownMessage) }
    var etaDraft by remember(config.maintenanceEta) { mutableStateOf(config.maintenanceEta) }
    var announcementDraft by remember(config.announcementText) { mutableStateOf(config.announcementText) }
    var keywordDraft by remember { mutableStateOf("") }

    val mapMatrixTab: (Int) -> Unit = { legacyTab ->
        when (legacyTab) {
            0 -> subMode = 0
            1 -> subMode = 1
            2 -> onNavigateBottomTab(1) // Users
            3 -> onNavigateBottomTab(2) // Content
            4 -> onNavigateBottomTab(3) // Reports
            5 -> onNavigateBottomTab(4) // Groups & System
        }
    }

    val all92Features = remember(config, users, posts, groups) {
        build92AdminControls(
            config = config,
            users = users,
            posts = posts,
            groups = groups,
            onNavigateTab = mapMatrixTab,
            onSelectTopUser = onSelectUserForInspect,
            onToggleFlag = onToggleFlag,
            onUpdateConfig = onUpdateConfig,
            onApplyPreset = onApplyPreset,
            onBulkUsers = onBulkUsers,
            onBulkPosts = onBulkPosts,
            onClearResolvedReports = onClearResolvedReports,
            onRecalculateStats = onRecalculateStats,
            onForceSync = onForceSync,
            onClearKeywords = onClearBlockedKeywords
        )
    }

    val filteredFeatures = remember(all92Features, featureSearch, categoryFilter) {
        val q = featureSearch.trim().lowercase()
        all92Features.filter { spec ->
            val catOk = categoryFilter == "All" || spec.category.equals(categoryFilter, ignoreCase = true)
            val queryOk = q.isBlank() ||
                spec.title.lowercase().contains(q) ||
                spec.description.lowercase().contains(q) ||
                spec.category.lowercase().contains(q) ||
                "#${spec.number}" == q
            catOk && queryOk
        }
    }

    val categories = remember { listOf("All", "App Control", "Users", "Content", "Safety", "Groups & Sys") }
    val pendingReportsCount = remember(reports) { reports.count { it.status.equals("pending", true) } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Sub-mode segmented switcher
        item(key = "home_submode_switcher") {
            Surface(
                color = ObsidianSurface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(0.8.dp, ObsidianElevated),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SubModePill(
                        label = "Overview & 92 Features",
                        selected = subMode == 0,
                        accent = AdminEmerald,
                        onClick = { subMode = 0 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_subtab_matrix")
                    )
                    SubModePill(
                        label = "Kill-Switches & Rules",
                        selected = subMode == 1,
                        accent = RubyError,
                        onClick = { subMode = 1 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_subtab_switches")
                    )
                }
            }
        }

        if (subMode == 0) {
            item(key = "overview_emergency_bar") {
                AdminSectionCard(
                    title = "Instant Emergency App Switch (App Bondo)",
                    subtitle = if (config.isAppShutdown) "LOCKED — Non-admin users see maintenance screen" else "ONLINE — All regular users can access Vesper",
                    accent = if (config.isAppShutdown) RubyError else AdminEmerald
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onToggleFlag("isAppShutdown", !config.isAppShutdown, "Master App Shutdown") },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (config.isAppShutdown) AdminEmerald else RubyError
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("admin_overview_shutdown_button")
                        ) {
                            Icon(Icons.Filled.PowerSettingsNew, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (config.isAppShutdown) "Turn App ON" else "Shutdown App",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        OutlinedButton(
                            onClick = { onApplyPreset("NORMAL") },
                            border = BorderStroke(1.dp, AdminBlue),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("admin_reset_locks_button")
                        ) {
                            Text("Reset Locks", color = AdminBlue, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            item(key = "overview_kpis") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AdminKpiCard("Users", formatYouTubeCount(users.size.toLong()), AdminBlue, Icons.Filled.Group, Modifier.weight(1f))
                        AdminKpiCard("Verified", "${users.count { it.isOfficialAccount }}", AdminEmerald, Icons.Filled.Verified, Modifier.weight(1f))
                        AdminKpiCard("Banned", "${users.count { it.isBanned }}", RubyError, Icons.Filled.Block, Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AdminKpiCard("Posts", formatYouTubeCount(posts.size.toLong()), YoutubeRed, Icons.Filled.Movie, Modifier.weight(1f))
                        AdminKpiCard("Views", formatYouTubeCount(posts.sumOf { it.viewsCount }), AdminViolet, Icons.Filled.Visibility, Modifier.weight(1f))
                        AdminKpiCard("Likes", formatYouTubeCount(posts.sumOf { it.likesCount }), AdminEmerald, Icons.Filled.Favorite, Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AdminKpiCard("Vid / Short", "${posts.count { it.isLongVideo }}/${posts.count { it.isShortVideo }}", AdminBlue, Icons.Filled.SlowMotionVideo, Modifier.weight(1f))
                        AdminKpiCard("Reports", "$pendingReportsCount", AdminAmber, Icons.Filled.Flag, Modifier.weight(1f))
                        AdminKpiCard("Groups", "${groups.size}", AdminEmerald, Icons.Filled.Public, Modifier.weight(1f))
                    }
                }
            }

            item(key = "matrix_search") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "92-Feature Command Matrix",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = IvoryText
                        )
                        AdminStatusBadge("${filteredFeatures.size} / 92", AdminEmerald)
                    }
                    VesperTextField(
                        value = featureSearch,
                        onValueChange = { featureSearch = it },
                        label = "Search features (follower, ban, report, group, like...)",
                        placeholder = "Search...",
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = MutedSilver) },
                        modifier = Modifier.testTag("admin_matrix_search")
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categories.forEach { cat ->
                            FilterChip(
                                selected = categoryFilter == cat,
                                onClick = { categoryFilter = cat },
                                label = { Text(cat, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = YoutubeRed.copy(alpha = 0.2f),
                                    selectedLabelColor = YoutubeRed
                                )
                            )
                        }
                    }
                }
            }

            items(filteredFeatures, key = { "matrix_${it.number}" }) { spec ->
                AdminControlCatalogRow(spec = spec)
            }
        } else {
            // Sub-mode 1: Full Kill-Switches, Presets, Maintenance Notice, Announcements & Blocked Keywords
            item(key = "app_shutdown_card") {
                AdminSectionCard(
                    title = "Master App Kill-Switch (App Bondo)",
                    subtitle = "Lock the entire Vesper user app with a live maintenance message",
                    accent = RubyError
                ) {
                    AdminToggleRow(
                        title = "Shutdown Entire App",
                        subtitle = "Blocks all non-admin users on a Maintenance Screen",
                        checked = config.isAppShutdown,
                        icon = Icons.Filled.PowerSettingsNew,
                        accent = RubyError,
                        testTag = "admin_switch_app_shutdown",
                        onCheckedChange = { onToggleFlag("isAppShutdown", it, "Master App Shutdown") }
                    )
                    VesperTextField(value = shutdownTitleDraft, onValueChange = { shutdownTitleDraft = it }, label = "Maintenance Title")
                    VesperTextField(value = shutdownMsgDraft, onValueChange = { shutdownMsgDraft = it }, label = "Maintenance Message", singleLine = false, maxLines = 3)
                    VesperTextField(value = etaDraft, onValueChange = { etaDraft = it }, label = "Estimated Return (ETA)")
                    Button(
                        onClick = {
                            onUpdateConfig(
                                mapOf(
                                    "shutdownTitle" to shutdownTitleDraft.trim(),
                                    "shutdownMessage" to shutdownMsgDraft.trim(),
                                    "maintenanceEta" to etaDraft.trim()
                                ),
                                "Saved maintenance screen message"
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RubyError),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("admin_save_maintenance_button")
                    ) {
                        Text("Save Lock Message", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AdminQuickPillButton("Preset: Lockdown", RubyError, { onApplyPreset("LOCKDOWN") })
                        AdminQuickPillButton("Preset: Read-Only", AdminAmber, { onApplyPreset("READ_ONLY") })
                        AdminQuickPillButton("Preset: Restore Normal", AdminEmerald, { onApplyPreset("NORMAL") })
                    }
                }
            }

            item(key = "app_announcement_card") {
                AdminSectionCard(
                    title = "Global Top Announcement Banner",
                    subtitle = "Broadcast a live notice across every screen in Vesper",
                    accent = AdminBlue
                ) {
                    AdminToggleRow(
                        title = "Show Announcement Banner",
                        subtitle = "Visible across Home, Lounge & Profile",
                        checked = config.announcementEnabled,
                        icon = Icons.Filled.Campaign,
                        accent = AdminBlue,
                        testTag = "admin_switch_announcement",
                        onCheckedChange = { onToggleFlag("announcementEnabled", it, "Global Announcement") }
                    )
                    VesperTextField(
                        value = announcementDraft,
                        onValueChange = { announcementDraft = it },
                        label = "Announcement Text",
                        singleLine = false,
                        maxLines = 3
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("info" to AdminBlue, "warning" to AdminAmber, "alert" to RubyError).forEach { (type, col) ->
                            FilterChip(
                                selected = config.announcementType.equals(type, true),
                                onClick = { onUpdateConfig(mapOf("announcementType" to type), "Banner style: $type") },
                                label = { Text(type.uppercase(), style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = col.copy(alpha = 0.2f))
                            )
                        }
                    }
                    Button(
                        onClick = {
                            onUpdateConfig(
                                mapOf(
                                    "announcementText" to announcementDraft.trim(),
                                    "announcementEnabled" to announcementDraft.trim().isNotBlank()
                                ),
                                "Published global announcement"
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AdminBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("admin_publish_announcement_button")
                    ) {
                        Text("Publish Announcement Live", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }

            item(key = "app_feature_switches_card") {
                AdminSectionCard(
                    title = "16 Granular Feature Kill-Switches",
                    subtitle = "Block or restore any individual feature live across all user accounts",
                    accent = AdminAmber
                ) {
                    AdminToggleRow("Read-Only Mode", "Freeze all writes while keeping browsing active", config.readOnlyMode, Icons.Filled.Lock, AdminAmber, "admin_switch_readonly") {
                        onToggleFlag("readOnlyMode", it, "Read-Only Mode")
                    }
                    AdminToggleRow("Disable New Signups", "Block new user registrations", config.signupsDisabled, Icons.Filled.PersonAddDisabled, RubyError, "admin_switch_signups") {
                        onToggleFlag("signupsDisabled", it, "Signups Disabled")
                    }
                    AdminToggleRow("Disable All Uploads", "Prevent publishing videos, Shorts, or photos", config.uploadsDisabled, Icons.Filled.UploadFile, RubyError, "admin_switch_uploads") {
                        onToggleFlag("uploadsDisabled", it, "All Uploads Disabled")
                    }
                    AdminToggleRow("Disable Shorts Uploads", "Block vertical Shorts creation", config.shortsDisabled, Icons.Filled.SlowMotionVideo, AdminAmber) {
                        onToggleFlag("shortsDisabled", it, "Shorts Disabled")
                    }
                    AdminToggleRow("Disable Photo/Banner Posts", "Block image posts on community feeds", config.photoPostsDisabled, Icons.Filled.ImageNotSupported, AdminAmber) {
                        onToggleFlag("photoPostsDisabled", it, "Photo Posts Disabled")
                    }
                    AdminToggleRow("Disable Comments Globally", "Block comments and replies across all posts", config.commentsDisabled, Icons.Filled.CommentsDisabled, AdminAmber, "admin_switch_comments") {
                        onToggleFlag("commentsDisabled", it, "Comments Disabled")
                    }
                    AdminToggleRow("Disable Likes & Dislikes", "Pause thumbs-up & thumbs-down reactions", config.likesDisabled, Icons.Filled.HeartBroken, AdminAmber) {
                        onToggleFlag("likesDisabled", it, "Reactions Disabled")
                    }
                    AdminToggleRow("Disable Follow / Subscribe", "Prevent subscribing or unsubscribing", config.followActionsDisabled, Icons.Filled.PersonOff, AdminAmber) {
                        onToggleFlag("followActionsDisabled", it, "Follow Actions Disabled")
                    }
                    AdminToggleRow("Disable Group Voice & Video Calls", "Block joining live lounge calls", config.groupCallsDisabled, Icons.Filled.PhoneDisabled, RubyError, "admin_switch_calls") {
                        onToggleFlag("groupCallsDisabled", it, "Group Calls Disabled")
                    }
                    AdminToggleRow("Disable Creating New Groups", "Block creating new community rooms", config.groupCreationDisabled, Icons.Filled.CreateNewFolder, AdminAmber) {
                        onToggleFlag("groupCreationDisabled", it, "Group Creation Disabled")
                    }
                    AdminToggleRow("Disable Group Voice Notes", "Disable mic voice messages in group chat", config.voiceNotesDisabled, Icons.Filled.MicOff, AdminAmber) {
                        onToggleFlag("voiceNotesDisabled", it, "Voice Notes Disabled")
                    }
                    AdminToggleRow("Disable Global Search", "Restrict search queries across the app", config.searchDisabled, Icons.Filled.SearchOff, AdminAmber) {
                        onToggleFlag("searchDisabled", it, "Search Disabled")
                    }
                    AdminToggleRow("Disable Content Reporting", "Pause user safety reports", config.reportsDisabled, Icons.Filled.ReportOff, AdminAmber) {
                        onToggleFlag("reportsDisabled", it, "Reports Disabled")
                    }
                    AdminToggleRow("Disable Profile Editing", "Prevent changing names, handles, bios & avatars", config.profileEditsDisabled, Icons.Filled.EditOff, AdminAmber) {
                        onToggleFlag("profileEditsDisabled", it, "Profile Edits Disabled")
                    }
                    AdminToggleRow("Disable Feed Auto-Play", "Stop auto-playing feed videos on scroll", config.autoPlayFeedDisabled, Icons.Filled.PauseCircle, AdminBlue) {
                        onToggleFlag("autoPlayFeedDisabled", it, "Auto-Play Disabled")
                    }
                    AdminToggleRow("Strict 20+ Age Gate", "Require 20+ age certification at signup", config.strictAgeGate20Plus, Icons.Filled.Shield, AdminBlue) {
                        onToggleFlag("strictAgeGate20Plus", it, "Strict 20+ Age Gate")
                    }
                }
            }

            item(key = "app_policy_keywords_card") {
                AdminSectionCard(
                    title = "Spam Keywords Filter & Upload Policy",
                    subtitle = "Blocked words across uploads, comments & chats • Max title: ${config.maxUploadTitleLength} chars",
                    accent = AdminViolet
                ) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(40, 80, 120, 200).forEach { limit ->
                            FilterChip(
                                selected = config.maxUploadTitleLength == limit,
                                onClick = { onUpdateConfig(mapOf("maxUploadTitleLength" to limit), "Max title length: $limit chars") },
                                label = { Text("Max Title $limit") }
                            )
                        }
                        FilterChip(
                            selected = config.defaultPostVisibility.equals("Private", true),
                            onClick = {
                                val next = if (config.defaultPostVisibility.equals("Private", true)) "Public" else "Private"
                                onUpdateConfig(mapOf("defaultPostVisibility" to next), "Default upload visibility: $next")
                            },
                            label = { Text("Default: ${config.defaultPostVisibility}") }
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(modifier = Modifier.weight(1f)) {
                            VesperTextField(
                                value = keywordDraft,
                                onValueChange = { keywordDraft = it },
                                label = "Add blocked keyword / spam word"
                            )
                        }
                        Button(
                            onClick = {
                                if (keywordDraft.isNotBlank()) {
                                    onAddBlockedKeyword(keywordDraft)
                                    keywordDraft = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AdminViolet),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("Block", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (config.blockedKeywords.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            config.blockedKeywords.forEach { kw ->
                                Surface(
                                    color = RubyError.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(0.8.dp, RubyError.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { onRemoveBlockedKeyword(kw) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(kw, style = MaterialTheme.typography.labelSmall, color = RubyError)
                                        Icon(Icons.Filled.Close, contentDescription = "Remove $kw", tint = RubyError, modifier = Modifier.size(14.dp))
                                    }
                                }
                            }
                        }
                        OutlinedButton(
                            onClick = onClearBlockedKeywords,
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("Clear All Keywords", color = AdminAmber)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SubModePill(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (selected) accent.copy(alpha = 0.18f) else Color.Transparent,
        shape = RoundedCornerShape(10.dp),
        border = if (selected) BorderStroke(0.9.dp, accent.copy(alpha = 0.55f)) else null,
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (selected) accent else MutedSilver,
                maxLines = 1
            )
        }
    }
}
