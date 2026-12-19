package com.example.ui.admin

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Password
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.GroupMessage
import com.example.data.GroupRoom
import com.example.data.UiState
import com.example.data.rememberResolvedMediaModel
import com.example.ui.components.VesperAvatar
import com.example.ui.components.VesperTextField
import com.example.ui.components.formatRelativeAge
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RubyError

@Composable
fun AdminGroupModeratorDialog(
    room: GroupRoom,
    messagesState: UiState<List<GroupMessage>>,
    activeCallCount: Int,
    onSendAdminNotice: (String) -> Unit,
    onDeleteMessage: (String) -> Unit,
    onEndCall: () -> Unit,
    onUpdatePassword: (String?) -> Unit,
    onClearChat: () -> Unit,
    onDeleteRoom: () -> Unit,
    onDismiss: () -> Unit
) {
    var draftNotice by remember { mutableStateOf("") }
    var showPasswordDialog by remember { mutableStateOf(false) }
    var passwordDraft by remember { mutableStateOf("") }
    var confirmClear by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    val messages = (messagesState as? UiState.Success)?.data.orEmpty()
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.scrollToItem(messages.lastIndex)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BackHandler(onBack = onDismiss)

        Surface(
            color = ObsidianVoid,
            modifier = Modifier
                .fillMaxSize()
                .testTag("admin_group_moderator_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .imePadding()
            ) {
                // Header
                Surface(color = ObsidianSurface, shadowElevation = 3.dp) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier.testTag("admin_group_back_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = IvoryText)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = room.name,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = IvoryText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    AdminStatusBadge(
                                        text = if (room.isPasswordProtected) "BYPASS • NO PW" else "ADMIN VIEW",
                                        color = AdminEmerald
                                    )
                                }
                                Text(
                                    text = "Host: @${room.creatorUsername} • ${messages.size} messages" +
                                        if (activeCallCount > 0) " • $activeCallCount in call" else "",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedSilver,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // Quick moderation toolbar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (activeCallCount > 0) {
                                AdminQuickPillButton(
                                    label = "End Call ($activeCallCount)",
                                    color = RubyError,
                                    onClick = onEndCall
                                )
                            } else {
                                AdminQuickPillButton("End Call", RubyError, onEndCall)
                            }
                            if (room.isPasswordProtected) {
                                AdminQuickPillButton("Remove PW", AdminEmerald, { onUpdatePassword(null) })
                            }
                            AdminQuickPillButton("Change PW", AdminBlue, {
                                passwordDraft = ""
                                showPasswordDialog = true
                            })
                            AdminQuickPillButton("Clear Chat", AdminAmber, { confirmClear = true })
                            AdminQuickPillButton("Delete Room", RubyError, { confirmDelete = true })
                        }
                        HorizontalDivider(color = GlassBorderSubtle)
                    }
                }

                // Messages stream
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    when (messagesState) {
                        is UiState.Loading -> {
                            CircularProgressIndicator(
                                color = AdminEmerald,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                        is UiState.Error -> {
                            Text(
                                text = messagesState.message,
                                color = RubyError,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(24.dp)
                            )
                        }
                        is UiState.Success -> {
                            if (messages.isEmpty()) {
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Shield,
                                        contentDescription = null,
                                        tint = AdminEmerald,
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Text(
                                        text = "No messages in this room yet",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = IvoryText
                                    )
                                    Text(
                                        text = "You entered without password as Administrator. New messages will stream here live.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MutedSilver
                                    )
                                }
                            } else {
                                LazyColumn(
                                    state = listState,
                                    contentPadding = PaddingValues(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    items(messages, key = { "admin_gmsg_${it.id}" }) { msg ->
                                        AdminGroupMessageCard(
                                            msg = msg,
                                            onDelete = { onDeleteMessage(msg.id) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Official Admin Notice Composer
                Surface(color = ObsidianSurface, shadowElevation = 4.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            VesperTextField(
                                value = draftNotice,
                                onValueChange = { draftNotice = it },
                                label = "Send official Admin message...",
                                singleLine = true,
                                modifier = Modifier.testTag("admin_group_notice_input")
                            )
                        }
                        Surface(
                            color = AdminEmerald,
                            shape = CircleShape,
                            modifier = Modifier.size(48.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    val text = draftNotice.trim()
                                    if (text.isNotBlank()) {
                                        onSendAdminNotice(text)
                                        draftNotice = ""
                                    }
                                },
                                modifier = Modifier.testTag("admin_group_send_notice_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "Send Admin Notice",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPasswordDialog) {
        AlertDialog(
            onDismissRequest = { showPasswordDialog = false },
            containerColor = ObsidianSurface,
            title = { Text("Change Password for ${room.name}", color = IvoryText, fontWeight = FontWeight.Bold) },
            text = {
                VesperTextField(
                    value = passwordDraft,
                    onValueChange = { passwordDraft = it },
                    label = "New password (leave blank to unlock)"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdatePassword(passwordDraft.ifBlank { null })
                        showPasswordDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AdminBlue)
                ) { Text("Apply", color = Color.White, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showPasswordDialog = false }) { Text("Cancel", color = MutedSilver) }
            }
        )
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            containerColor = ObsidianSurface,
            title = { Text("Clear Entire Chat?", color = AdminAmber, fontWeight = FontWeight.Bold) },
            text = { Text("All messages in \"${room.name}\" will be permanently deleted.", color = IvoryText) },
            confirmButton = {
                Button(
                    onClick = {
                        confirmClear = false
                        onClearChat()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AdminAmber)
                ) { Text("Clear All", color = Color.Black, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) { Text("Cancel", color = MutedSilver) }
            }
        )
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            containerColor = ObsidianSurface,
            title = { Text("Delete Group Room?", color = RubyError, fontWeight = FontWeight.Bold) },
            text = { Text("Permanently remove \"${room.name}\" and all messages.", color = IvoryText) },
            confirmButton = {
                Button(
                    onClick = {
                        confirmDelete = false
                        onDeleteRoom()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RubyError)
                ) { Text("Delete Room", color = Color.White, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("Cancel", color = MutedSilver) }
            }
        )
    }
}

@Composable
private fun AdminGroupMessageCard(
    msg: GroupMessage,
    onDelete: () -> Unit
) {
    val isAdminMsg = msg.senderSticker.contains("ADMIN", ignoreCase = true)
    val mediaRef = msg.thumbnailUrl.ifBlank { msg.mediaUrl }
    val mediaModel = rememberResolvedMediaModel(mediaRef, defaultExt = "jpg")

    Surface(
        color = if (isAdminMsg) AdminEmerald.copy(alpha = 0.12f) else ObsidianSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = 0.8.dp,
            color = if (isAdminMsg) AdminEmerald.copy(alpha = 0.55f) else GlassBorder
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            VesperAvatar(
                avatarUrl = msg.senderAvatarUrl,
                fallbackName = msg.senderName.ifBlank { msg.senderUsername },
                size = 36.dp
            )
            Spacer(Modifier.width(10.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = msg.senderName.ifBlank { msg.senderUsername.ifBlank { "Member" } },
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = if (isAdminMsg) AdminEmerald else IvoryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (msg.senderSticker.isNotBlank()) {
                        AdminStatusBadge(msg.senderSticker, if (isAdminMsg) AdminEmerald else AdminViolet)
                    }
                    msg.createdAt?.toDate()?.time?.let { ms ->
                        Text(
                            text = formatRelativeAge(ms),
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedSilver
                        )
                    }
                }
                if (msg.text.isNotBlank()) {
                    Text(
                        text = msg.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = IvoryText
                    )
                }
                if (msg.audioUrl.isNotBlank()) {
                    Surface(
                        color = ObsidianElevated,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.Mic, contentDescription = null, tint = AdminBlue, modifier = Modifier.size(16.dp))
                            Text(
                                text = "Voice note (${msg.audioDurationSec}s)",
                                style = MaterialTheme.typography.labelSmall,
                                color = IvoryText
                            )
                        }
                    }
                }
                if (mediaModel != null) {
                    AsyncImage(
                        model = mediaModel,
                        contentDescription = "Group attachment",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth(0.75f)
                            .aspectRatio(16f / 10f)
                            .clip(RoundedCornerShape(10.dp))
                    )
                }
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("admin_delete_msg_${msg.id}")
            ) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Delete message",
                    tint = RubyError.copy(alpha = 0.85f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
