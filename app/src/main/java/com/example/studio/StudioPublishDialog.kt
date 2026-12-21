package com.example.studio

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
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
fun StudioPublishDialog(
    schema: LiveUiSchema,
    liveVersion: String?,
    isPublishing: Boolean,
    onDismiss: () -> Unit,
    onConfirmPublish: (releaseNote: String, syncAppConfig: Boolean, bumpVersion: Boolean) -> Unit
) {
    var note by remember { mutableStateOf(schema.note.ifBlank { "নতুন লাইভ ইন্টারফেস আপডেট" }) }
    var syncAppConfig by remember { mutableStateOf(true) }
    var bumpVersion by remember { mutableStateOf(true) }
    val nextVersion = if (bumpVersion) {
        bumpPatchVersion(liveVersion ?: schema.version)
    } else schema.version

    val isForceUpdate = schema.update.forceUpdate
    val accentColor = if (isForceUpdate) AdminCrimson else StudioCyan
    val nextCode = if (bumpVersion) {
        maxOf(schema.update.latestVersionCode + 1, 2)
    } else {
        schema.update.latestVersionCode
    }

    AlertDialog(
        onDismissRequest = { if (!isPublishing) onDismiss() },
        containerColor = ObsidianSurface,
        titleContentColor = IvoryText,
        textContentColor = IvoryText,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (isForceUpdate) Icons.Outlined.Lock else Icons.Outlined.CloudUpload,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isForceUpdate) "ফোর্স আপডেট পাবলিশ করুন" else "সরাসরি লাইভ পাবলিশ করুন",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (isForceUpdate) {
                    Surface(
                        color = AdminCrimson.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(0.9.dp, AdminCrimson.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Lock,
                                contentDescription = null,
                                tint = AdminCrimson,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "ফোর্স আপডেট চালু আছে — পাবলিশ করলেই ইউজার অ্যাপে আপডেট না করা পর্যন্ত চালানো যাবে না।",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = IvoryText
                            )
                        }
                    }
                }

                Surface(
                    color = ObsidianElevated,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(0.8.dp, GlassBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "নতুন ভার্সন ও কোড",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSilver
                            )
                            Text(
                                text = "v$nextVersion (code $nextCode)",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (isForceUpdate) AdminCrimson else AdminEmeraldColor
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "অ্যাপ ও কম্পোনেন্ট",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSilver
                            )
                            Text(
                                text = "${schema.branding.appName} • ${schema.blocks.size} ব্লক",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = IvoryText
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("রিলিজ নোট (কী পরিবর্তন করলেন)") },
                    placeholder = { Text("যেমন: হোম ব্যানার ও কালার থিম আপডেট") },
                    singleLine = false,
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = StudioCyan,
                        unfocusedBorderColor = GlassBorder,
                        focusedTextColor = IvoryText,
                        unfocusedTextColor = IvoryText,
                        focusedLabelColor = StudioCyan,
                        unfocusedLabelColor = MutedSilver
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("publish_note_input")
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = syncAppConfig,
                        onCheckedChange = { syncAppConfig = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = StudioCyan,
                            checkmarkColor = Color(0xFF041318)
                        )
                    )
                    Text(
                        text = "ইউজার অ্যাপের appConfig ও সাথে সাথে সিঙ্ক করুন",
                        style = MaterialTheme.typography.bodySmall,
                        color = IvoryText
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = bumpVersion,
                        onCheckedChange = { bumpVersion = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = AdminEmeraldColor,
                            checkmarkColor = Color(0xFF022014)
                        )
                    )
                    Text(
                        text = "ভার্সন নম্বর অটো-আপডেট করুন (v$nextVersion)",
                        style = MaterialTheme.typography.bodySmall,
                        color = IvoryText
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isPublishing,
                onClick = { onConfirmPublish(note, syncAppConfig, bumpVersion) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor,
                    contentColor = if (isForceUpdate) Color.White else Color(0xFF041318)
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("confirm_publish_button")
            ) {
                if (isPublishing) {
                    CircularProgressIndicator(
                        color = if (isForceUpdate) Color.White else Color(0xFF041318),
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("পাবলিশ হচ্ছে...", fontWeight = FontWeight.Bold)
                } else {
                    Text(
                        text = if (isForceUpdate) "ফোর্স আপডেটসহ লাইভ করুন" else "এখনই লাইভ করুন",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        dismissButton = {
            TextButton(
                enabled = !isPublishing,
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("বাতিল", color = MutedSilver)
            }
        }
    )
}
