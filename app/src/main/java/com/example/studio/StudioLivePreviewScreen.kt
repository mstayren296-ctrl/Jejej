package com.example.studio

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AdminCrimson
import com.example.ui.theme.AdminEmeraldColor
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.IvoryText
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.StudioCyan

@Composable
fun StudioLivePreviewScreen(
    schema: LiveUiSchema,
    parseResult: LiveUiParseResult,
    isPublishing: Boolean,
    onEditCode: () -> Unit,
    onPublishClick: () -> Unit
) {
    // Default directly to the Blocking Force Update Popup Preview so user sees it instantly!
    var showUpdatePopup by remember { mutableStateOf(true) }
    var lastTappedAction by remember { mutableStateOf<String?>(null) }
    val isValid = parseResult is LiveUiParseResult.Valid

    Column(modifier = Modifier.fillMaxSize()) {
        // Preview Mode Switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ObsidianSurface)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                color = if (showUpdatePopup) AdminCrimson.copy(alpha = 0.16f) else ObsidianElevated,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(0.9.dp, if (showUpdatePopup) AdminCrimson else GlassBorder),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clickable { showUpdatePopup = true }
                    .testTag("preview_force_popup_btn")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = null,
                        tint = if (showUpdatePopup) AdminCrimson else MutedSilver,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "আপডেট পপ-আপ প্রিভিউ",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (showUpdatePopup) AdminCrimson else MutedSilver
                    )
                }
            }

            Surface(
                color = if (!showUpdatePopup) StudioCyan.copy(alpha = 0.16f) else ObsidianElevated,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(0.9.dp, if (!showUpdatePopup) StudioCyan else GlassBorder),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clickable { showUpdatePopup = false }
                    .testTag("preview_home_ui_btn")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PhoneAndroid,
                        contentDescription = null,
                        tint = if (!showUpdatePopup) StudioCyan else MutedSilver,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "অ্যাপ ও লোগো প্রিভিউ",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (!showUpdatePopup) StudioCyan else MutedSilver
                    )
                }
            }
        }
        HorizontalDivider(color = GlassBorder, thickness = 0.8.dp)

        if (!isValid) {
            Surface(color = AdminCrimson.copy(alpha = 0.14f), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Outlined.ErrorOutline, contentDescription = null, tint = AdminCrimson, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "কোডে JSON ভুল আছে — সর্বশেষ সঠিক প্রিভিউ দেখানো হচ্ছে।",
                        style = MaterialTheme.typography.bodySmall,
                        color = AdminCrimson
                    )
                }
            }
        }

        // Phone Simulator Frame
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 16.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Surface(
                color = Color(0xFF04060A),
                shape = RoundedCornerShape(30.dp),
                border = BorderStroke(2.5.dp, Color(0xFF334155)),
                shadowElevation = 14.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 390.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(6.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(22.dp)
                            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                            .background(Color(0xFF0A0F1A)),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(modifier = Modifier.width(56.dp).height(6.dp).clip(RoundedCornerShape(999.dp)).background(Color(0xFF1E293B)))
                            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF334155)))
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                    ) {
                        if (showUpdatePopup) {
                            ForceUpdateGatePreview(
                                schema = schema,
                                onUpdateTap = { url -> lastTappedAction = url }
                            )
                        } else {
                            LiveUiCanvas(
                                schema = schema,
                                onAction = { route -> lastTappedAction = route }
                            )
                        }
                    }
                }
            }
        }

        if (lastTappedAction != null) {
            Surface(color = ObsidianElevated, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Outlined.TouchApp, contentDescription = null, tint = AdminEmeraldColor, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "ট্যাপ লিংক: $lastTappedAction",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                        color = AdminEmeraldColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Surface(color = ObsidianSurface, modifier = Modifier.fillMaxWidth()) {
            Column {
                HorizontalDivider(color = GlassBorder, thickness = 0.8.dp)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onEditCode,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, GlassBorder),
                        modifier = Modifier.heightIn(min = 48.dp).testTag("preview_edit_code_btn")
                    ) {
                        Icon(imageVector = Icons.Outlined.Code, contentDescription = null, tint = IvoryText, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("কোড এডিট", color = IvoryText)
                    }
                    Button(
                        enabled = isValid && !isPublishing,
                        onClick = onPublishClick,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (schema.update.forceUpdate) AdminCrimson else StudioCyan,
                            contentColor = if (schema.update.forceUpdate) Color.White else Color(0xFF041318),
                            disabledContainerColor = ObsidianElevated,
                            disabledContentColor = MutedSilver
                        ),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("preview_publish_btn")
                    ) {
                        Icon(imageVector = Icons.Outlined.RocketLaunch, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = when {
                                isPublishing -> "পুশ হচ্ছে..."
                                schema.update.forceUpdate -> "ফোর্স আপডেট পুশ করুন"
                                else -> "এখনই লাইভ পাবলিশ"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
