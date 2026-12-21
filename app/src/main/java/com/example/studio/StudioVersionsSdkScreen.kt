package com.example.studio

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.IntegrationInstructions
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AdminAmberColor
import com.example.ui.theme.AdminCrimson
import com.example.ui.theme.AdminEmeraldColor
import com.example.ui.theme.EditorBackground
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.IvoryText
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.StudioCyan

@Composable
fun StudioVersionsSdkScreen(
    liveVersionId: String?,
    versionHistory: List<LiveUiVersionRecord>,
    isPublishing: Boolean,
    onLoadVersion: (LiveUiVersionRecord) -> Unit,
    onRollbackVersion: (LiveUiVersionRecord) -> Unit,
    onDeleteVersion: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    var showSdkTab by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Section Toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ObsidianSurface)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                color = if (!showSdkTab) StudioCyan.copy(alpha = 0.16f) else ObsidianElevated,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(0.9.dp, if (!showSdkTab) StudioCyan else GlassBorder),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clickable { showSdkTab = false }
                    .testTag("tab_versions_list")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.History,
                        contentDescription = null,
                        tint = if (!showSdkTab) StudioCyan else MutedSilver,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "ভার্সন ও রোলব্যাক (${versionHistory.size})",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (!showSdkTab) StudioCyan else MutedSilver
                    )
                }
            }

            Surface(
                color = if (showSdkTab) StudioCyan.copy(alpha = 0.16f) else ObsidianElevated,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(0.9.dp, if (showSdkTab) StudioCyan else GlassBorder),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clickable { showSdkTab = true }
                    .testTag("tab_sdk_guide")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.IntegrationInstructions,
                        contentDescription = null,
                        tint = if (showSdkTab) StudioCyan else MutedSilver,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "অ্যাপ কানেক্ট SDK",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (showSdkTab) StudioCyan else MutedSilver
                    )
                }
            }
        }

        if (!showSdkTab) {
            VersionHistoryList(
                liveVersionId = liveVersionId,
                versionHistory = versionHistory,
                isPublishing = isPublishing,
                onLoadVersion = onLoadVersion,
                onRollbackVersion = onRollbackVersion,
                onDeleteVersion = onDeleteVersion
            )
        } else {
            SdkIntegrationGuide(onShowMessage = onShowMessage)
        }
    }
}

@Composable
private fun VersionHistoryList(
    liveVersionId: String?,
    versionHistory: List<LiveUiVersionRecord>,
    isPublishing: Boolean,
    onLoadVersion: (LiveUiVersionRecord) -> Unit,
    onRollbackVersion: (LiveUiVersionRecord) -> Unit,
    onDeleteVersion: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (versionHistory.isEmpty()) {
            item {
                Surface(
                    color = ObsidianSurface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(0.9.dp, GlassBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.History,
                            contentDescription = null,
                            tint = MutedSilver,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "কোনো পাবলিশ করা ভার্সন নেই",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = IvoryText
                        )
                        Text(
                            text = "প্রথম ডিজাইন কোড লিখে লাইভ আপডেট করলেই এখানে ভার্সন হিস্ট্রি ও এক-ট্যাপ রোলব্যাক চালু হবে।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSilver
                        )
                    }
                }
            }
        } else {
            items(versionHistory, key = { it.id }) { rec ->
                val isCurrentLive = rec.id == liveVersionId
                val accent = parseHexColor(rec.primaryColor, StudioCyan)
                Surface(
                    color = ObsidianSurface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        if (isCurrentLive) 1.3.dp else 0.9.dp,
                        if (isCurrentLive) AdminEmeraldColor.copy(alpha = 0.7f) else GlassBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(accent.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "v${rec.version}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    ),
                                    color = accent,
                                    maxLines = 1
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = rec.releaseNote.ifBlank { "লাইভ আপডেট" },
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = IvoryText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (rec.forceUpdate) {
                                        Surface(
                                            color = AdminCrimson.copy(alpha = 0.18f),
                                            shape = RoundedCornerShape(5.dp)
                                        ) {
                                            Text(
                                                text = "FORCE UPDATE",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = JetBrainsMonoFamily,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = AdminCrimson,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                    if (isCurrentLive) {
                                        Surface(
                                            color = AdminEmeraldColor.copy(alpha = 0.18f),
                                            shape = RoundedCornerShape(5.dp)
                                        ) {
                                            Text(
                                                text = "LIVE",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = JetBrainsMonoFamily,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = AdminEmeraldColor,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                            )
                                        }
                                    } else if (rec.isRollback) {
                                        Surface(
                                            color = AdminAmberColor.copy(alpha = 0.18f),
                                            shape = RoundedCornerShape(5.dp)
                                        ) {
                                            Text(
                                                text = "ROLLBACK",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = JetBrainsMonoFamily,
                                                    fontSize = 9.sp
                                                ),
                                                color = AdminAmberColor,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = "${rec.appTitle} • code ${rec.latestVersionCode} • ${rec.blockCount} ব্লক • ${formatStudioTimestamp(rec.publishedAtMillis)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedSilver
                                )
                            }
                            if (!isCurrentLive) {
                                IconButton(onClick = { onDeleteVersion(rec.id) }) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = "মুছে ফেলুন",
                                        tint = AdminCrimson,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { onLoadVersion(rec) },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, GlassBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Code,
                                    contentDescription = null,
                                    tint = IvoryText,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("এডিটরে লোড", color = IvoryText)
                            }
                            if (!isCurrentLive) {
                                Button(
                                    enabled = !isPublishing,
                                    onClick = { onRollbackVersion(rec) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AdminAmberColor,
                                        contentColor = Color(0xFF1A1002)
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Restore,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text("রোলব্যাক", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SdkIntegrationGuide(onShowMessage: (String) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Surface(
                color = StudioCyan.copy(alpha = 0.10f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(0.9.dp, StudioCyan.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "আপনার ইউজার অ্যাপের সাথে যুক্ত করার নিয়ম",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = StudioCyan
                    )
                    Text(
                        text = "এই আপডেটার কনসোল সরাসরি আপনার existing Firebase প্রজেক্ট (social-b467d) এর system/appUpdate, system/liveUi এবং system/appConfig এ ডেটা আপডেট করে। নিচের ForceUpdateGate কোডটি User App-এ একবার বসালেই ফোর্স আপডেট অন করলে ইউজার অ্যাপের ভেতরে আপডেট পপ-আপ চলে আসবে — আপডেট না করলে চালাতে পারবে না।",
                        style = MaterialTheme.typography.bodySmall,
                        color = IvoryText
                    )
                }
            }
        }

        item {
            SdkCodeCard(
                title = "১. Firebase লাইভ সিঙ্ক পাথ",
                code = StudioSdkSnippets.appConfigSyncInfo,
                onCopy = { onShowMessage("সিঙ্ক পাথ কপি হয়েছে!") }
            )
        }

        item {
            SdkCodeCard(
                title = "২. ForceUpdateGate.kt — বাধ্যতামূলক আপডেট ও লোগো সিঙ্ক",
                code = StudioSdkSnippets.forceUpdateGateSnippet,
                onCopy = { onShowMessage("ForceUpdateGate কোড কপি হয়েছে!") }
            )
        }

        item {
            SdkCodeCard(
                title = "৩. লাইভ লোগো ও অ্যাপ নাম দেখানোর কোড",
                code = StudioSdkSnippets.logoSyncSnippet,
                onCopy = { onShowMessage("লোগো সিঙ্ক কোড কপি হয়েছে!") }
            )
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun SdkCodeCard(
    title: String,
    code: String,
    onCopy: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    Surface(
        color = ObsidianSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(0.9.dp, GlassBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = IvoryText,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(code))
                        onCopy()
                    }
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ContentCopy,
                        contentDescription = "কপি করুন",
                        tint = StudioCyan,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(EditorBackground)
                    .horizontalScroll(rememberScrollState())
                    .padding(12.dp)
            ) {
                Text(
                    text = code,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 11.5.sp,
                        lineHeight = 18.sp
                    ),
                    color = Color(0xFFE2E8F0)
                )
            }
        }
    }
}
