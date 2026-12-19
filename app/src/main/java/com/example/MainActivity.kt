package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.FirebaseBootstrap
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.VesperRepository
import com.example.data.VesperSettingsStore
import com.example.ui.admin.AdminContentTab
import com.example.ui.admin.AdminGroupModeratorDialog
import com.example.ui.admin.AdminGroupsAndSystemTab
import com.example.ui.admin.AdminHomeDashboardScreen
import com.example.ui.admin.AdminReportsTab
import com.example.ui.admin.AdminStatusBadge
import com.example.ui.admin.AdminUsersTab
import com.example.ui.adminapp.AdminAccessDeniedScreen
import com.example.ui.adminapp.AdminAppViewModel
import com.example.ui.adminapp.AdminAuthScreen
import com.example.ui.theme.AdminAmberColor
import com.example.ui.theme.AdminBg
import com.example.ui.theme.AdminCrimson
import com.example.ui.theme.AdminEmeraldColor
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RubyError
import com.example.ui.theme.VesperTheme
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseBootstrap.ensureInitialized(this)
        val darkBar = android.graphics.Color.rgb(8, 11, 18)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(darkBar),
            navigationBarStyle = SystemBarStyle.dark(darkBar)
        )
        setContent {
            VesperAdminRoot()
        }
    }
}

private fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        trySend(firebaseAuth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

private data class AdminNavDest(
    val index: Int,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

private val ADMIN_DESTINATIONS = listOf(
    AdminNavDest(0, R.string.nav_dashboard, Icons.Filled.Dashboard, Icons.Outlined.Dashboard, "nav_home"),
    AdminNavDest(1, R.string.nav_users, Icons.Filled.Group, Icons.Outlined.Group, "nav_users"),
    AdminNavDest(2, R.string.nav_content, Icons.Filled.Movie, Icons.Outlined.Movie, "nav_content"),
    AdminNavDest(3, R.string.nav_reports, Icons.Filled.Flag, Icons.Outlined.Flag, "nav_reports"),
    AdminNavDest(4, R.string.nav_groups, Icons.Filled.Forum, Icons.Outlined.Forum, "nav_groups")
)

@Composable
private fun VesperAdminRoot() {
    val scope = rememberCoroutineScope()
    val auth = remember { FirebaseBootstrap.auth }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

    VesperTheme(darkTheme = true) {
        val user = currentUser
        if (user == null) {
            AdminAuthScreen(authScope = scope)
        } else {
            key(user.uid) {
                val vm: AdminAppViewModel = viewModel(
                    key = "admin_${user.uid}",
                    factory = viewModelFactory {
                        initializer {
                            val app = checkNotNull(this[APPLICATION_KEY])
                            AdminAppViewModel(
                                repository = VesperRepository(),
                                settingsStore = VesperSettingsStore(app),
                                currentUserId = user.uid,
                                currentUserEmail = user.email.orEmpty()
                            )
                        }
                    }
                )
                val adminVerified by vm.adminVerified.collectAsStateWithLifecycle()
                val isAdmin by vm.isCurrentUserAdmin.collectAsStateWithLifecycle()

                val performSignOut: () -> Unit = {
                    scope.launch {
                        withContext(NonCancellable) {
                            FirebaseBootstrap.auth.signOut()
                        }
                    }
                }

                when {
                    adminVerified == null && !isAdmin -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(AdminBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CircularProgressIndicator(color = AdminCrimson)
                                Text(
                                    text = "Verifying administrator privileges...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedSilver
                                )
                            }
                        }
                    }
                    !isAdmin -> {
                        AdminAccessDeniedScreen(
                            email = user.email.orEmpty(),
                            uid = user.uid,
                            onRetryVerify = vm::verifyAdminAccess,
                            onSignOut = performSignOut
                        )
                    }
                    else -> {
                        AdminCommandCenterShell(
                            viewModel = vm,
                            onSignOut = performSignOut
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminCommandCenterShell(
    viewModel: AdminAppViewModel,
    onSignOut: () -> Unit
) {
    val appConfig by viewModel.appAdminConfig.collectAsStateWithLifecycle()
    val usersState by viewModel.usersState.collectAsStateWithLifecycle()
    val postsState by viewModel.postsState.collectAsStateWithLifecycle()
    val reportsState by viewModel.reportsState.collectAsStateWithLifecycle()
    val groupsState by viewModel.groupsState.collectAsStateWithLifecycle()
    val voiceRoomCounts by viewModel.voiceRoomCounts.collectAsStateWithLifecycle()
    val actionMessage by viewModel.actionMessage.collectAsStateWithLifecycle()
    val isWipingData by viewModel.isWipingData.collectAsStateWithLifecycle()
    val isSyncing by viewModel.isSyncing.collectAsStateWithLifecycle()
    val inspectingGroup by viewModel.inspectingGroup.collectAsStateWithLifecycle()
    val inspectingGroupMessages by viewModel.inspectingGroupMessages.collectAsStateWithLifecycle()

    val users = (usersState as? UiState.Success)?.data.orEmpty()
    val posts = (postsState as? UiState.Success)?.data.orEmpty()
    val reports = (reportsState as? UiState.Success)?.data.orEmpty()
    val groups = (groupsState as? UiState.Success)?.data.orEmpty()
    val pendingReports = remember(reports) { reports.count { it.status.equals("pending", true) } }

    var selectedTab by remember { mutableIntStateOf(0) }
    var inspectAuthorFromReport by remember { mutableStateOf<UserProfile?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(actionMessage) {
        val msg = actionMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearActionMessage()
        }
    }

    BackHandler(enabled = inspectingGroup == null && selectedTab != 0) {
        selectedTab = 0
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
    ) {
        val isExpanded = maxWidth >= 840.dp

        Scaffold(
            containerColor = ObsidianVoid,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                AdminTopAppBar(
                    isAppShutdown = appConfig.isAppShutdown,
                    isReadOnly = appConfig.readOnlyMode,
                    isSyncing = isSyncing,
                    summaryText = "${users.size} users • ${posts.size} posts • $pendingReports reports • ${groups.size} groups",
                    onSyncClick = viewModel::forceSyncEverything,
                    onSignOutClick = onSignOut
                )
            },
            bottomBar = {
                if (!isExpanded) {
                    NavigationBar(
                        containerColor = ObsidianSurface,
                        contentColor = IvoryText,
                        tonalElevation = 2.dp,
                        modifier = Modifier.navigationBarsPadding()
                    ) {
                        ADMIN_DESTINATIONS.forEach { dest ->
                            val selected = selectedTab == dest.index
                            NavigationBarItem(
                                selected = selected,
                                onClick = { selectedTab = dest.index },
                                icon = {
                                    AdminNavIcon(
                                        dest = dest,
                                        selected = selected,
                                        pendingReports = pendingReports
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = AdminCrimson,
                                    selectedTextColor = IvoryText,
                                    indicatorColor = AdminCrimson.copy(alpha = 0.16f),
                                    unselectedIconColor = MutedSilver,
                                    unselectedTextColor = MutedSilver
                                ),
                                modifier = Modifier.testTag(dest.tag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isExpanded) {
                    NavigationRail(
                        containerColor = ObsidianSurface,
                        contentColor = IvoryText,
                        modifier = Modifier
                            .fillMaxHeight()
                            .navigationBarsPadding()
                    ) {
                        Spacer(Modifier.size(12.dp))
                        ADMIN_DESTINATIONS.forEach { dest ->
                            val selected = selectedTab == dest.index
                            NavigationRailItem(
                                selected = selected,
                                onClick = { selectedTab = dest.index },
                                icon = {
                                    AdminNavIcon(
                                        dest = dest,
                                        selected = selected,
                                        pendingReports = pendingReports
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = AdminCrimson,
                                    selectedTextColor = IvoryText,
                                    indicatorColor = AdminCrimson.copy(alpha = 0.16f),
                                    unselectedIconColor = MutedSilver,
                                    unselectedTextColor = MutedSilver
                                ),
                                modifier = Modifier.testTag("rail_${dest.tag}")
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    when (selectedTab) {
                        0 -> AdminHomeDashboardScreen(
                            config = appConfig,
                            users = users,
                            posts = posts,
                            reports = reports,
                            groups = groups,
                            onNavigateBottomTab = { selectedTab = it },
                            onSelectUserForInspect = { u ->
                                inspectAuthorFromReport = u
                                selectedTab = 1
                            },
                            onToggleFlag = viewModel::toggleConfigFlag,
                            onUpdateConfig = viewModel::updateConfig,
                            onApplyPreset = viewModel::applySystemPreset,
                            onAddBlockedKeyword = viewModel::addBlockedKeyword,
                            onRemoveBlockedKeyword = viewModel::removeBlockedKeyword,
                            onClearBlockedKeywords = viewModel::clearBlockedKeywords,
                            onBulkUsers = viewModel::bulkUsersAction,
                            onBulkPosts = viewModel::bulkPostsAction,
                            onClearResolvedReports = viewModel::clearResolvedReports,
                            onRecalculateStats = viewModel::recalculateAllCreatorStats,
                            onForceSync = viewModel::forceSyncEverything
                        )

                        1 -> AdminUsersTab(
                            users = users,
                            appConfig = appConfig,
                            currentUserId = viewModel.currentUserId,
                            initialSelectedUser = inspectAuthorFromReport,
                            onClearInitialSelectedUser = { inspectAuthorFromReport = null },
                            onAdjustFollowers = viewModel::adjustUserFollowers,
                            onAdjustUserStats = viewModel::adjustUserStats,
                            onUpdateUserModeration = viewModel::updateUserModeration,
                            onToggleCoAdmin = viewModel::toggleCoAdmin,
                            onWipeUserPosts = viewModel::wipeUserPosts,
                            onBulkUsersAction = viewModel::bulkUsersAction
                        )

                        2 -> AdminContentTab(
                            posts = posts,
                            appConfig = appConfig,
                            onAdjustLikes = viewModel::adjustPostLikes,
                            onAdjustDislikes = viewModel::adjustPostDislikes,
                            onAdjustViews = viewModel::adjustPostViews,
                            onAdjustComments = viewModel::adjustPostCommentsCount,
                            onUpdatePostModeration = viewModel::updatePostModeration,
                            onTogglePinnedPost = viewModel::togglePinnedPost,
                            onDeletePost = viewModel::deletePost,
                            onBulkPostsAction = viewModel::bulkPostsAction
                        )

                        3 -> AdminReportsTab(
                            reports = reports,
                            onResolveReport = viewModel::resolveReport,
                            onDeleteReport = viewModel::deleteReport,
                            onClearResolvedReports = viewModel::clearResolvedReports,
                            onDeleteReportedPost = viewModel::deletePost,
                            onBanReportedUser = { uid, username, reason ->
                                viewModel.updateUserModeration(
                                    uid,
                                    mapOf(
                                        "isBanned" to true,
                                        "banReason" to reason,
                                        "bannedAtMillis" to System.currentTimeMillis()
                                    ),
                                    "Banned @$username"
                                )
                            },
                            onInspectAuthor = { uid ->
                                inspectAuthorFromReport = users.firstOrNull { it.resolvedUid == uid }
                                selectedTab = 1
                            },
                            onAddBlockedKeyword = viewModel::addBlockedKeyword
                        )

                        4 -> AdminGroupsAndSystemTab(
                            groups = groups,
                            users = users,
                            posts = posts,
                            reports = reports,
                            appConfig = appConfig,
                            isWipingData = isWipingData,
                            onEndGroupCall = viewModel::endGroupVoiceCall,
                            onUpdateGroupPassword = viewModel::updateGroupPassword,
                            onClearGroupChat = viewModel::clearGroupChat,
                            onDeleteGroup = viewModel::deleteGroup,
                            onOpenGroupAsAdmin = viewModel::openGroupWithoutPassword,
                            voiceCounts = voiceRoomCounts,
                            onRecalculateCreatorStats = viewModel::recalculateAllCreatorStats,
                            onForceSyncAll = viewModel::forceSyncEverything,
                            onWipeAllUsersVideos = viewModel::wipeAllUsersVideos
                        )
                    }
                }
            }
        }
    }

    // Full-screen passwordless Group Moderator & Spy Room
    val activeRoom = inspectingGroup
    if (activeRoom != null) {
        AdminGroupModeratorDialog(
            room = activeRoom,
            messagesState = inspectingGroupMessages,
            activeCallCount = voiceRoomCounts[activeRoom.id] ?: 0,
            onSendAdminNotice = { text -> viewModel.sendAdminGroupNotice(activeRoom.id, text) },
            onDeleteMessage = { msgId -> viewModel.deleteGroupMessage(activeRoom.id, msgId) },
            onEndCall = { viewModel.endGroupVoiceCall(activeRoom.id) },
            onUpdatePassword = { pw -> viewModel.updateGroupPassword(activeRoom.id, pw) },
            onClearChat = { viewModel.clearGroupChat(activeRoom.id) },
            onDeleteRoom = { viewModel.deleteGroup(activeRoom.id) },
            onDismiss = viewModel::closeInspectingGroup
        )
    }
}

@Composable
private fun AdminNavIcon(
    dest: AdminNavDest,
    selected: Boolean,
    pendingReports: Int
) {
    val iconVector = if (selected) dest.selectedIcon else dest.unselectedIcon
    val label = stringResource(dest.labelRes)
    if (dest.index == 3 && pendingReports > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = AdminCrimson,
                    contentColor = Color.White
                ) {
                    Text(
                        text = if (pendingReports > 99) "99+" else pendingReports.toString(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        ) {
            Icon(imageVector = iconVector, contentDescription = label)
        }
    } else {
        Icon(imageVector = iconVector, contentDescription = label)
    }
}

@Composable
private fun AdminTopAppBar(
    isAppShutdown: Boolean,
    isReadOnly: Boolean,
    isSyncing: Boolean,
    summaryText: String,
    onSyncClick: () -> Unit,
    onSignOutClick: () -> Unit
) {
    Surface(
        color = ObsidianSurface,
        shadowElevation = 3.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = ObsidianElevated,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(0.8.dp, GlassBorder),
                    modifier = Modifier.size(40.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_admin_launcher_fg),
                        contentDescription = "Vesper Admin",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(12.dp))
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = IvoryText,
                            maxLines = 1
                        )
                        when {
                            isAppShutdown -> AdminStatusBadge("LOCKED", RubyError)
                            isReadOnly -> AdminStatusBadge("READ-ONLY", AdminAmberColor)
                            else -> AdminStatusBadge("LIVE", AdminEmeraldColor)
                        }
                    }
                    Text(
                        text = summaryText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSilver,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onSyncClick,
                    modifier = Modifier.testTag("admin_topbar_sync_button")
                ) {
                    if (isSyncing) {
                        CircularProgressIndicator(
                            color = AdminEmeraldColor,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "Force sync cloud",
                            tint = IvoryText
                        )
                    }
                }
                IconButton(
                    onClick = onSignOutClick,
                    modifier = Modifier.testTag("admin_topbar_signout_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Logout,
                        contentDescription = "Sign Out",
                        tint = MutedSilver
                    )
                }
            }
            HorizontalDivider(color = GlassBorderSubtle)
        }
    }
}
