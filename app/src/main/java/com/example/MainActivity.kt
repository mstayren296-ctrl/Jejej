package com.example

import android.os.Build
import android.os.Bundle
import android.view.Display
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.MovieCreation
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SmartDisplay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import coil.compose.AsyncImage
import com.example.audio.GroupVoiceEngine
import com.example.data.FirebaseBootstrap
import com.example.data.PostItem
import com.example.data.SoundSpec
import com.example.data.TelegramMediaCache
import com.example.data.TelegramStorageService
import com.example.data.UiState
import com.example.data.VesperRepository
import com.example.data.VesperSettingsStore
import com.example.data.rememberResolvedMediaModel
import com.example.media.VideoCompressionEngine
import com.example.ui.UploadTargetType
import com.example.ui.VesperViewModel
import com.example.ui.auth.AuthScreen
import com.example.ui.components.ActivePlayerCoordinator
import com.example.ui.components.BlockTarget
import com.example.ui.components.BlockUserConfirmDialog
import com.example.ui.components.ReportContentDialog
import com.example.ui.components.ReportTarget
import com.example.ui.components.VesperBrandLogoMark
import com.example.ui.feed.CommentsBottomSheet
import com.example.ui.feed.FeedScreen
import com.example.ui.lounge.GroupLoungeScreen
import com.example.ui.permissions.PermissionsHubSheet
import com.example.ui.permissions.hasPendingRuntimePermissions
import com.example.ui.profile.ProfileScreen
import com.example.ui.reels.ReelsScreen
import com.example.ui.search.CreatorChannelDialog
import com.example.ui.search.SearchScreen
import com.example.ui.sound.SoundDetailScreen
import com.example.ui.theme.AdminAmberColor
import com.example.ui.theme.AdminCobaltColor
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RubyError
import com.example.ui.theme.VesperTheme
import com.example.ui.theme.YoutubeRed
import com.example.ui.upload.UploadStudioModal
import com.example.ui.watch.WatchVideoScreen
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
        enableHighRefreshRate()
        val darkBar = android.graphics.Color.rgb(8, 11, 18)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(darkBar),
            navigationBarStyle = SystemBarStyle.dark(darkBar)
        )
        setContent {
            VesperUserAppRoot()
        }
    }

    private fun enableHighRefreshRate() {
        runCatching {
            val activeDisplay: Display? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                display
            } else {
                @Suppress("DEPRECATION")
                (getSystemService(WINDOW_SERVICE) as? WindowManager)?.defaultDisplay
            }
            val currentMode = activeDisplay?.mode ?: return
            val bestMode = activeDisplay.supportedModes
                .filter {
                    it.physicalWidth == currentMode.physicalWidth &&
                        it.physicalHeight == currentMode.physicalHeight
                }
                .maxByOrNull { it.refreshRate }
                ?: activeDisplay.supportedModes.maxByOrNull { it.refreshRate }
                ?: return
            window.attributes = window.attributes.apply {
                preferredDisplayModeId = bestMode.modeId
                preferredRefreshRate = bestMode.refreshRate
            }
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

private data class UserNavDest(
    val index: Int,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String,
    val isCreateAction: Boolean = false
)

private val USER_DESTINATIONS = listOf(
    UserNavDest(0, "Home", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    UserNavDest(1, "Shorts", Icons.Filled.Movie, Icons.Outlined.Movie, "nav_shorts"),
    UserNavDest(2, "Create", Icons.Filled.Add, Icons.Filled.Add, "nav_create", isCreateAction = true),
    UserNavDest(3, "Lounge", Icons.Filled.Forum, Icons.Outlined.Forum, "nav_lounge"),
    UserNavDest(4, "Profile", Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
)

@Composable
private fun VesperUserAppRoot() {
    val scope = rememberCoroutineScope()
    val auth = remember { FirebaseBootstrap.auth }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

    val user = currentUser
    if (user == null) {
        VesperTheme(darkTheme = true) {
            AuthScreen(authScope = scope)
        }
    } else {
        key(user.uid) {
            val vm: VesperViewModel = viewModel(
                key = "vesper_user_${user.uid}",
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        VesperViewModel(
                            repository = VesperRepository(),
                            telegramStorage = TelegramStorageService(app),
                            compressor = VideoCompressionEngine(app),
                            settingsStore = VesperSettingsStore(app),
                            voiceEngine = GroupVoiceEngine(app),
                            mediaCache = TelegramMediaCache.getInstance(app),
                            currentUserId = user.uid
                        )
                    }
                }
            )

            val isDarkMode by vm.isDarkMode.collectAsStateWithLifecycle()
            val userProfile by vm.userProfile.collectAsStateWithLifecycle()
            val appConfig by vm.appAdminConfig.collectAsStateWithLifecycle()

            val performSignOut: () -> Unit = {
                ActivePlayerCoordinator.stopAllExcept()
                vm.leaveVoiceRoom()
                scope.launch {
                    withContext(NonCancellable) {
                        FirebaseBootstrap.auth.signOut()
                    }
                }
            }

            VesperTheme(darkTheme = isDarkMode) {
                when {
                    userProfile?.isBanned == true -> {
                        UserAccountRestrictedScreen(
                            reason = userProfile?.banReason.orEmpty(),
                            onSignOut = performSignOut
                        )
                    }
                    appConfig.isAppShutdown -> {
                        UserMaintenanceScreen(
                            onRefresh = vm::refreshFeed,
                            onSignOut = performSignOut
                        )
                    }
                    else -> {
                        VesperMainShell(
                            viewModel = vm,
                            onSignOut = performSignOut
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VesperMainShell(
    viewModel: VesperViewModel,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current

    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val allCreatorsState by viewModel.allCreatorsState.collectAsStateWithLifecycle()
    val appConfig by viewModel.appAdminConfig.collectAsStateWithLifecycle()
    val verifiedUserIds by viewModel.verifiedUserIds.collectAsStateWithLifecycle()
    val followingUserIds by viewModel.followingUserIds.collectAsStateWithLifecycle()
    val blockedUserIds by viewModel.blockedUserIds.collectAsStateWithLifecycle()

    val postsState by viewModel.postsState.collectAsStateWithLifecycle()
    val userPostsState by viewModel.userPostsState.collectAsStateWithLifecycle()
    val reelsState by viewModel.reelsState.collectAsStateWithLifecycle()
    val isRefreshingFeed by viewModel.isRefreshingFeed.collectAsStateWithLifecycle()
    val isLoadingMorePosts by viewModel.isLoadingMorePosts.collectAsStateWithLifecycle()
    val hasMorePosts by viewModel.hasMorePosts.collectAsStateWithLifecycle()
    val isOfflineMode by viewModel.isOfflineMode.collectAsStateWithLifecycle()
    val isMuted by viewModel.isMuted.collectAsStateWithLifecycle()

    val activeWatchPost by viewModel.activeWatchPost.collectAsStateWithLifecycle()
    val minimizedWatchPost by viewModel.minimizedWatchPost.collectAsStateWithLifecycle()
    val isWatchPlayerPaused by viewModel.isWatchPlayerPaused.collectAsStateWithLifecycle()
    val seekRequest by viewModel.seekRequest.collectAsStateWithLifecycle()
    val watchHistoryPostIds by viewModel.watchHistoryPostIds.collectAsStateWithLifecycle()
    val targetShortPostId by viewModel.targetShortPostId.collectAsStateWithLifecycle()

    val selectedCreatorChannel by viewModel.selectedCreatorChannel.collectAsStateWithLifecycle()
    val selectedCreatorPostsState by viewModel.selectedCreatorPostsState.collectAsStateWithLifecycle()
    val activeCommentPostId by viewModel.activeCommentPostId.collectAsStateWithLifecycle()
    val commentsState by viewModel.commentsState.collectAsStateWithLifecycle()
    val activeSoundSpec by viewModel.activeSoundSpec.collectAsStateWithLifecycle()
    val savedSoundIds by viewModel.savedSoundIds.collectAsStateWithLifecycle()

    val groupsState by viewModel.groupsState.collectAsStateWithLifecycle()
    val isRefreshingGroups by viewModel.isRefreshingGroups.collectAsStateWithLifecycle()
    val selectedGroup by viewModel.selectedGroup.collectAsStateWithLifecycle()
    val groupMessagesState by viewModel.groupMessagesState.collectAsStateWithLifecycle()
    val groupTypingUsers by viewModel.groupTypingUsers.collectAsStateWithLifecycle()
    val groupNameSticker by viewModel.groupNameSticker.collectAsStateWithLifecycle()
    val activeVoiceGroupId by viewModel.activeVoiceGroupId.collectAsStateWithLifecycle()
    val voiceParticipants by viewModel.voiceParticipants.collectAsStateWithLifecycle()
    val isVoiceMuted by viewModel.isVoiceMuted.collectAsStateWithLifecycle()
    val isVoiceCameraOn by viewModel.isVoiceCameraOn.collectAsStateWithLifecycle()
    val isSpeakerOn by viewModel.isSpeakerOn.collectAsStateWithLifecycle()
    val localSpeakingLevel by viewModel.localSpeakingLevel.collectAsStateWithLifecycle()
    val voiceError by viewModel.voiceError.collectAsStateWithLifecycle()
    val isRecordingVoiceNote by viewModel.isRecordingVoiceNote.collectAsStateWithLifecycle()

    val uploadStatus by viewModel.uploadStatus.collectAsStateWithLifecycle()
    val uploadRedirectRoute by viewModel.uploadRedirectRoute.collectAsStateWithLifecycle()
    val actionMessage by viewModel.actionMessage.collectAsStateWithLifecycle()
    val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
    val hasPromptedPermissions by viewModel.hasPromptedPermissions.collectAsStateWithLifecycle()

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showCreatePickerSheet by remember { mutableStateOf(false) }
    var uploadTargetType by remember { mutableStateOf<UploadTargetType?>(null) }
    var initialUploadSoundSpec by remember { mutableStateOf<SoundSpec?>(null) }
    var showSearchOverlay by remember { mutableStateOf(false) }
    var showPermissionsSheet by remember { mutableStateOf(false) }
    var pendingReportTarget by remember { mutableStateOf<ReportTarget?>(null) }
    var pendingBlockTarget by remember { mutableStateOf<BlockTarget?>(null) }
    var announcementDismissedText by remember { mutableStateOf("") }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(actionMessage) {
        val msg = actionMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearActionMessage()
        }
    }

    LaunchedEffect(uploadRedirectRoute) {
        val redirect = uploadRedirectRoute ?: return@LaunchedEffect
        val (route, _) = redirect
        selectedTab = if (route == "reels") 1 else 0
        uploadTargetType = null
        initialUploadSoundSpec = null
        viewModel.resetUploadStatus()
        viewModel.clearUploadRedirect()
    }

    LaunchedEffect(hasPromptedPermissions) {
        if (!hasPromptedPermissions && hasPendingRuntimePermissions(context)) {
            showPermissionsSheet = true
        }
    }

    val openUploadStudio: (UploadTargetType, SoundSpec?) -> Unit = { target, sound ->
        ActivePlayerCoordinator.stopAllExcept()
        initialUploadSoundSpec = sound
        uploadTargetType = target
    }

    val openPostSmart: (PostItem) -> Unit = { post ->
        if (post.isShortVideo) {
            viewModel.openShortPost(post)
            selectedTab = 1
        } else {
            viewModel.openWatchPost(post)
        }
    }

    val openReportForPost: (PostItem) -> Unit = { post ->
        pendingReportTarget = ReportTarget(
            targetType = if (post.isShortVideo) "short" else if (post.isBannerPost) "post" else "video",
            targetId = post.resolvedPostId,
            postId = post.resolvedPostId,
            targetAuthorId = post.resolvedAuthorId,
            targetAuthorUsername = post.username,
            targetTitle = post.title.ifBlank { post.caption }
        )
    }

    val openBlockForPost: (PostItem) -> Unit = { post ->
        pendingBlockTarget = BlockTarget(
            userId = post.resolvedAuthorId,
            username = post.username.ifBlank { post.userFullName }
        )
    }

    val allLoadedPosts = (postsState as? UiState.Success)?.data.orEmpty()
    val ownPosts = (userPostsState as? UiState.Success)?.data.orEmpty()
    val watchHistoryPosts = remember(watchHistoryPostIds, allLoadedPosts, ownPosts) {
        val byId = (allLoadedPosts + ownPosts).associateBy { it.resolvedPostId }
        watchHistoryPostIds.mapNotNull { byId[it] }
    }

    BackHandler(enabled = showSearchOverlay || activeSoundSpec != null || selectedTab != 0) {
        when {
            showSearchOverlay -> showSearchOverlay = false
            activeSoundSpec != null -> viewModel.closeSoundPage()
            selectedTab != 0 -> selectedTab = 0
        }
    }

    val isShortsActive = selectedTab == 1 &&
        activeWatchPost == null &&
        uploadTargetType == null &&
        !showSearchOverlay &&
        activeSoundSpec == null &&
        selectedCreatorChannel == null &&
        !showCreatePickerSheet &&
        !showPermissionsSheet

    val hideMainChrome = selectedTab == 1 || (selectedTab == 3 && selectedGroup != null)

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
                if (!hideMainChrome) {
                    VesperUserTopBar(
                        isOffline = isOfflineMode,
                        onOpenSearch = { showSearchOverlay = true },
                        onOpenCreate = { showCreatePickerSheet = true }
                    )
                }
            },
            bottomBar = {
                if (!isExpanded && !(selectedTab == 3 && selectedGroup != null)) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        val mini = minimizedWatchPost
                        if (mini != null && activeWatchPost == null) {
                            MiniWatchPlayerBar(
                                post = mini,
                                isPaused = isWatchPlayerPaused,
                                onExpand = { viewModel.openWatchPost(mini) },
                                onTogglePlayPause = viewModel::toggleWatchMiniPlayerPlayPause,
                                onClose = viewModel::closeWatchPost
                            )
                        }
                        VesperYouTubeBottomBar(
                            selectedTab = selectedTab,
                            onSelectTab = { index -> selectedTab = index },
                            onOpenCreate = { showCreatePickerSheet = true }
                        )
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isExpanded && !(selectedTab == 3 && selectedGroup != null)) {
                    NavigationRail(
                        containerColor = ObsidianSurface,
                        contentColor = IvoryText,
                        modifier = Modifier
                            .fillMaxHeight()
                            .navigationBarsPadding()
                    ) {
                        Spacer(Modifier.height(12.dp))
                        USER_DESTINATIONS.forEach { dest ->
                            val selected = !dest.isCreateAction && selectedTab == dest.index
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    if (dest.isCreateAction) {
                                        showCreatePickerSheet = true
                                    } else {
                                        selectedTab = dest.index
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = YoutubeRed,
                                    selectedTextColor = IvoryText,
                                    indicatorColor = YoutubeRed.copy(alpha = 0.14f),
                                    unselectedIconColor = MutedSilver,
                                    unselectedTextColor = MutedSilver
                                ),
                                modifier = Modifier.testTag("rail_${dest.tag}")
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    if (appConfig.announcementEnabled &&
                        appConfig.announcementText.isNotBlank() &&
                        appConfig.announcementText != announcementDismissedText &&
                        selectedTab != 1
                    ) {
                        UserAnnouncementBanner(
                            text = appConfig.announcementText,
                            type = appConfig.announcementType,
                            onDismiss = { announcementDismissedText = appConfig.announcementText }
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        when (selectedTab) {
                            0 -> FeedScreen(
                                currentUserId = viewModel.currentUserId,
                                postsState = postsState,
                                isRefreshing = isRefreshingFeed,
                                isLoadingMorePosts = isLoadingMorePosts,
                                hasMorePosts = hasMorePosts,
                                followingUserIds = followingUserIds,
                                verifiedUserIds = verifiedUserIds,
                                isMuted = isMuted,
                                onToggleMute = viewModel::toggleGlobalMute,
                                onLoadMorePosts = viewModel::loadMorePosts,
                                onRefreshFeed = viewModel::refreshFeed,
                                onPrebufferAround = viewModel::prebufferUpcomingVideos,
                                onViewQualified30s = viewModel::recordQualifiedView,
                                onToggleFollow = viewModel::toggleFollowUser,
                                onOpenUploadForPost = { showCreatePickerSheet = true },
                                onOpenWatchPost = openPostSmart,
                                onOpenShort = { short ->
                                    viewModel.openShortPost(short)
                                    selectedTab = 1
                                },
                                onOpenCreatorChannel = { post ->
                                    viewModel.openCreatorChannelById(
                                        creatorId = post.resolvedAuthorId,
                                        fallbackName = post.userFullName,
                                        fallbackUsername = post.username,
                                        fallbackAvatar = post.userAvatarUrl
                                    )
                                },
                                onLikePost = viewModel::toggleLike,
                                onDislikePost = viewModel::toggleDislike,
                                onOpenComments = { post -> viewModel.openCommentsForPost(post.resolvedPostId) },
                                onDeletePost = { post -> viewModel.deletePost(post.resolvedPostId) },
                                onDeleteAllMyPosts = viewModel::deleteAllMyPosts,
                                onReportPost = openReportForPost,
                                onBlockUser = openBlockForPost,
                                onToggleVisibility = { post ->
                                    val next = if (post.visibility.equals("Private", true)) "Public" else "Private"
                                    viewModel.updatePostVisibility(post.resolvedPostId, next)
                                }
                            )

                            1 -> ReelsScreen(
                                reelsState = reelsState,
                                currentUserId = viewModel.currentUserId,
                                isScreenActive = isShortsActive,
                                hasMorePosts = hasMorePosts,
                                targetShortPostId = targetShortPostId,
                                onTargetShortConsumed = viewModel::clearTargetShortPost,
                                followingUserIds = followingUserIds,
                                verifiedUserIds = verifiedUserIds,
                                isMuted = isMuted,
                                onToggleMute = viewModel::toggleGlobalMute,
                                onLoadMorePosts = viewModel::loadMorePosts,
                                onPrebufferAround = viewModel::prebufferUpcomingVideos,
                                onToggleFollow = viewModel::toggleFollowUser,
                                onOpenCreatorChannel = { reel ->
                                    viewModel.openCreatorChannelById(
                                        creatorId = reel.resolvedAuthorId,
                                        fallbackName = reel.userFullName,
                                        fallbackUsername = reel.username,
                                        fallbackAvatar = reel.userAvatarUrl
                                    )
                                },
                                onOpenSearch = { showSearchOverlay = true },
                                onWatchMinuteTick = viewModel::recordWatchMinutes,
                                onViewQualified30s = viewModel::recordQualifiedView,
                                onLikeReel = viewModel::toggleLike,
                                onDislikeReel = viewModel::toggleDislike,
                                onOpenComments = { reel -> viewModel.openCommentsForPost(reel.resolvedPostId) },
                                onDeleteReel = { reel -> viewModel.deletePost(reel.resolvedPostId) },
                                onDeleteAllMyPosts = viewModel::deleteAllMyPosts,
                                onReportReel = openReportForPost,
                                onBlockUser = openBlockForPost,
                                onOpenSound = viewModel::openSoundPage,
                                onUseSound = { reel ->
                                    val spec = SoundSpec(
                                        soundId = reel.resolvedSoundId,
                                        soundTitle = reel.resolvedSoundTitle,
                                        authorId = reel.resolvedSoundAuthorId,
                                        authorUsername = reel.resolvedSoundAuthorUsername,
                                        sourceMediaRef = reel.resolvedSoundSourceRef.ifBlank { reel.resolvedMediaRef },
                                        thumbRef = reel.resolvedSoundThumbRef
                                    )
                                    openUploadStudio(UploadTargetType.SHORT_VIDEO, spec)
                                },
                                onToggleVisibility = { reel ->
                                    val next = if (reel.visibility.equals("Private", true)) "Public" else "Private"
                                    viewModel.updatePostVisibility(reel.resolvedPostId, next)
                                },
                                onOpenUploadReel = { openUploadStudio(UploadTargetType.SHORT_VIDEO, null) }
                            )

                            3 -> GroupLoungeScreen(
                                currentUserId = viewModel.currentUserId,
                                currentUserDisplayName = userProfile?.fullName?.ifBlank { userProfile?.username }.orEmpty().ifBlank { "Member" },
                                groupsState = groupsState,
                                isRefreshingGroups = isRefreshingGroups,
                                selectedGroup = selectedGroup,
                                messagesState = groupMessagesState,
                                nameSticker = groupNameSticker,
                                typingUsers = groupTypingUsers,
                                activeVoiceGroupId = activeVoiceGroupId,
                                voiceParticipants = voiceParticipants,
                                isVoiceMuted = isVoiceMuted,
                                isVoiceCameraOn = isVoiceCameraOn,
                                isSpeakerOn = isSpeakerOn,
                                localSpeakingLevel = localSpeakingLevel,
                                voiceError = voiceError,
                                isRecordingVoiceNote = isRecordingVoiceNote,
                                onRefreshGroups = viewModel::refreshGroups,
                                onClearVoiceError = viewModel::clearVoiceError,
                                onOpenGroup = viewModel::openGroupRoom,
                                onCloseGroup = viewModel::closeGroupRoom,
                                onCreateGroup = viewModel::createGroup,
                                onUpdateGroupPassword = viewModel::updateGroupPassword,
                                onDeleteGroup = viewModel::deleteGroup,
                                onSendGroupText = viewModel::sendGroupText,
                                onDeleteGroupMessage = viewModel::deleteGroupMessage,
                                onSelectNameSticker = viewModel::setGroupNameSticker,
                                onSetTyping = viewModel::setGroupTyping,
                                onStartVoiceNote = viewModel::startVoiceNoteRecording,
                                onStopAndSendVoiceNote = viewModel::stopAndSendVoiceNote,
                                onCancelVoiceNote = viewModel::cancelVoiceNoteRecording,
                                onJoinVoiceRoom = viewModel::joinVoiceRoom,
                                onToggleVoiceMute = viewModel::toggleVoiceMute,
                                onToggleVoiceCamera = viewModel::toggleVoiceCamera,
                                onSetVoiceCameraEnabled = viewModel::setVoiceCameraEnabled,
                                onToggleVoiceSpeaker = viewModel::toggleVoiceSpeaker,
                                onLeaveVoiceRoom = viewModel::leaveVoiceRoom
                            )

                            4 -> ProfileScreen(
                                userProfile = userProfile,
                                userPosts = ownPosts,
                                watchHistoryPosts = watchHistoryPosts,
                                currentUserId = viewModel.currentUserId,
                                followingUserIds = followingUserIds,
                                isDarkMode = isDarkMode,
                                isRefreshing = isRefreshingFeed,
                                onToggleDarkMode = viewModel::setDarkMode,
                                onUpdateProfile = viewModel::updateProfile,
                                onToggleFollow = viewModel::toggleFollowUser,
                                onFetchUsers = viewModel::fetchUsersByIds,
                                onOpenCreator = viewModel::openCreatorChannel,
                                onRefreshProfile = viewModel::refreshProfileAndChannel,
                                onOpenPermissions = { showPermissionsSheet = true },
                                onOpenUpload = { showCreatePickerSheet = true },
                                onOpenCreatePost = { openUploadStudio(UploadTargetType.BANNER, null) },
                                onOpenWatchPost = openPostSmart,
                                onOpenShort = { short ->
                                    viewModel.openShortPost(short)
                                    selectedTab = 1
                                },
                                onLikePost = { post -> viewModel.toggleLike(post) },
                                onDislikePost = viewModel::toggleDislike,
                                onOpenComments = { post -> viewModel.openCommentsForPost(post.resolvedPostId) },
                                onDeletePost = viewModel::deletePost,
                                onDeleteAllMyPosts = viewModel::deleteAllMyPosts,
                                onToggleVisibility = { post ->
                                    val next = if (post.visibility.equals("Private", true)) "Public" else "Private"
                                    viewModel.updatePostVisibility(post.resolvedPostId, next)
                                },
                                blockedUserIds = blockedUserIds,
                                onUnblockUser = viewModel::unblockUser,
                                onSignOut = onSignOut
                            )
                        }

                        if (isExpanded && minimizedWatchPost != null && activeWatchPost == null) {
                            val mini = minimizedWatchPost!!
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(16.dp)
                                    .width(380.dp)
                            ) {
                                MiniWatchPlayerBar(
                                    post = mini,
                                    isPaused = isWatchPlayerPaused,
                                    onExpand = { viewModel.openWatchPost(mini) },
                                    onTogglePlayPause = viewModel::toggleWatchMiniPlayerPlayPause,
                                    onClose = viewModel::closeWatchPost
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Full-screen Watch Video Screen
    val watchPost = activeWatchPost
    if (watchPost != null) {
        val related = remember(watchPost.resolvedPostId, allLoadedPosts) {
            allLoadedPosts.filter {
                it.resolvedPostId != watchPost.resolvedPostId && (it.isLongVideo || it.isShortVideo)
            }.take(16)
        }
        val activeSeekMs = seekRequest?.takeIf { it.first == watchPost.resolvedPostId }?.second
        WatchVideoScreen(
            post = watchPost,
            relatedPosts = related,
            commentsState = commentsState,
            currentUserId = viewModel.currentUserId,
            followingUserIds = followingUserIds,
            verifiedUserIds = verifiedUserIds,
            isMuted = isMuted,
            onToggleMute = viewModel::toggleGlobalMute,
            externalPaused = isWatchPlayerPaused,
            onPausedChanged = viewModel::setWatchPlayerPaused,
            seekToRequestMs = activeSeekMs,
            onSeekConsumed = viewModel::clearSeekRequest,
            onToggleLike = { p -> viewModel.toggleLike(p) },
            onToggleDislike = viewModel::toggleDislike,
            onToggleFollow = viewModel::toggleFollowUser,
            onOpenCreatorChannel = { p ->
                viewModel.openCreatorChannelById(
                    creatorId = p.resolvedAuthorId,
                    fallbackName = p.userFullName,
                    fallbackUsername = p.username,
                    fallbackAvatar = p.userAvatarUrl
                )
            },
            onOpenCommentsSheet = { viewModel.openCommentsForPost(watchPost.resolvedPostId) },
            onSelectRelatedVideo = openPostSmart,
            onWatchMinuteTick = { mins -> viewModel.recordWatchMinutes(watchPost, mins) },
            onViewQualified30s = { viewModel.recordQualifiedView(watchPost) },
            onDeletePost = { p -> viewModel.deletePost(p.resolvedPostId) },
            onDeleteAllMyPosts = viewModel::deleteAllMyPosts,
            onReportPost = openReportForPost,
            onBlockUser = openBlockForPost,
            onUseSound = { p ->
                val spec = SoundSpec(
                    soundId = p.resolvedSoundId,
                    soundTitle = p.resolvedSoundTitle,
                    authorId = p.resolvedSoundAuthorId,
                    authorUsername = p.resolvedSoundAuthorUsername,
                    sourceMediaRef = p.resolvedSoundSourceRef.ifBlank { p.resolvedMediaRef },
                    thumbRef = p.resolvedSoundThumbRef
                )
                openUploadStudio(UploadTargetType.SHORT_VIDEO, spec)
            },
            onToggleVisibility = { p ->
                val next = if (p.visibility.equals("Private", true)) "Public" else "Private"
                viewModel.updatePostVisibility(p.resolvedPostId, next)
            },
            onSearchHashtag = { showSearchOverlay = true },
            onMinimize = viewModel::minimizeWatchPost,
            onClose = viewModel::closeWatchPost
        )
    }

    // Search Overlay
    if (showSearchOverlay) {
        SearchScreen(
            postsState = postsState,
            creatorsState = allCreatorsState,
            currentUserId = viewModel.currentUserId,
            followingUserIds = followingUserIds,
            blockedUserIds = blockedUserIds,
            onToggleFollow = viewModel::toggleFollowUser,
            onSelectVideo = { post ->
                showSearchOverlay = false
                openPostSmart(post)
            },
            onSelectCreator = { creator ->
                showSearchOverlay = false
                viewModel.openCreatorChannel(creator)
            },
            onClose = { showSearchOverlay = false }
        )
    }

    // Creator Channel Modal
    val creator = selectedCreatorChannel
    if (creator != null) {
        CreatorChannelDialog(
            creator = creator,
            postsState = selectedCreatorPostsState,
            currentUserId = viewModel.currentUserId,
            followingUserIds = followingUserIds,
            onToggleFollow = viewModel::toggleFollowUser,
            onSelectVideo = { post ->
                viewModel.closeCreatorChannel()
                openPostSmart(post)
            },
            onSelectCreator = viewModel::openCreatorChannel,
            onFetchUsers = viewModel::fetchUsersByIds,
            onRefreshChannel = viewModel::refreshProfileAndChannel,
            onLikePost = { p -> viewModel.toggleLike(p) },
            onDislikePost = viewModel::toggleDislike,
            onOpenComments = { p -> viewModel.openCommentsForPost(p.resolvedPostId) },
            onReportPost = openReportForPost,
            onBlockCreator = { c ->
                pendingBlockTarget = BlockTarget(
                    userId = c.resolvedUid,
                    username = c.username.ifBlank { c.fullName }
                )
            },
            onOpenSearch = {
                viewModel.closeCreatorChannel()
                showSearchOverlay = true
            },
            onDismiss = viewModel::closeCreatorChannel
        )
    }

    // Sound Detail Screen
    val sound = activeSoundSpec
    if (sound != null) {
        SoundDetailScreen(
            soundSpec = sound,
            allPosts = allLoadedPosts,
            isSaved = savedSoundIds.contains(sound.soundId),
            onToggleSave = { viewModel.toggleSaveSound(sound.soundId) },
            onUseThisSound = { chosen ->
                viewModel.closeSoundPage()
                openUploadStudio(UploadTargetType.SHORT_VIDEO, chosen)
            },
            onOpenPost = { p ->
                viewModel.closeSoundPage()
                openPostSmart(p)
            },
            onBack = viewModel::closeSoundPage
        )
    }

    // Create Format Picker Bottom Sheet
    if (showCreatePickerSheet) {
        ModalBottomSheet(
            onDismissRequest = { showCreatePickerSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = ObsidianSurface,
            contentColor = IvoryText
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Create on Vesper",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = IvoryText
                )
                CreateFormatRow(
                    title = "Create a Short",
                    subtitle = "9:16 vertical clip (under 60s)",
                    icon = Icons.Outlined.MovieCreation,
                    accent = YoutubeRed,
                    tag = "create_short_option",
                    onClick = {
                        showCreatePickerSheet = false
                        openUploadStudio(UploadTargetType.SHORT_VIDEO, null)
                    }
                )
                CreateFormatRow(
                    title = "Upload a Video",
                    subtitle = "YouTube-style long video (minimum 1 minute)",
                    icon = Icons.Outlined.SmartDisplay,
                    accent = AdminCobaltColor,
                    tag = "create_long_video_option",
                    onClick = {
                        showCreatePickerSheet = false
                        openUploadStudio(UploadTargetType.LONG_VIDEO, null)
                    }
                )
                CreateFormatRow(
                    title = "Create a Post",
                    subtitle = "Photo, GIF, or community update",
                    icon = Icons.Outlined.AddPhotoAlternate,
                    accent = IvoryText,
                    tag = "create_banner_option",
                    onClick = {
                        showCreatePickerSheet = false
                        openUploadStudio(UploadTargetType.BANNER, null)
                    }
                )
                Spacer(Modifier.height(8.dp))
            }
        }
    }

    // Upload Studio Full-Screen Modal
    val studioTarget = uploadTargetType
    if (studioTarget != null) {
        UploadStudioModal(
            initialTargetType = studioTarget,
            uploadStatus = uploadStatus,
            userProfile = userProfile,
            initialSoundSpec = initialUploadSoundSpec,
            blockedKeywords = appConfig.blockedKeywords,
            onInspectVideo = viewModel::inspectSelectedVideo,
            onDismiss = {
                uploadTargetType = null
                initialUploadSoundSpec = null
                viewModel.resetUploadStatus()
            },
            onResetStatus = viewModel::resetUploadStatus,
            onPublish = viewModel::uploadAndPublish
        )
    }

    // Comments Bottom Sheet
    val commentPostId = activeCommentPostId
    if (commentPostId != null) {
        val commentTargetPost = remember(commentPostId, activeWatchPost, allLoadedPosts, ownPosts) {
            activeWatchPost?.takeIf { it.resolvedPostId == commentPostId }
                ?: allLoadedPosts.firstOrNull { it.resolvedPostId == commentPostId }
                ?: ownPosts.firstOrNull { it.resolvedPostId == commentPostId }
        }
        CommentsBottomSheet(
            commentsState = commentsState,
            currentUserId = viewModel.currentUserId,
            postAuthorId = commentTargetPost?.resolvedAuthorId.orEmpty(),
            totalCommentsCountHint = commentTargetPost?.commentsCount ?: 0L,
            onDeleteComment = { comment -> viewModel.deleteComment(commentPostId, comment) },
            onReportComment = { comment ->
                pendingReportTarget = ReportTarget(
                    targetType = "comment",
                    targetId = comment.id,
                    postId = commentPostId,
                    targetAuthorId = comment.userId,
                    targetAuthorUsername = comment.username,
                    targetTitle = comment.text
                )
            },
            onBlockUser = { comment ->
                pendingBlockTarget = BlockTarget(
                    userId = comment.userId,
                    username = comment.username.ifBlank { "user" }
                )
            },
            onSeekTimestamp = if (activeWatchPost?.resolvedPostId == commentPostId) {
                { ms -> viewModel.requestSeekTo(commentPostId, ms) }
            } else {
                null
            },
            onDismiss = viewModel::closeComments,
            onSendComment = { text, mediaUri, mediaTypeHint, parentId, replyToUser, onResult ->
                viewModel.sendComment(
                    postId = commentPostId,
                    text = text,
                    mediaUri = mediaUri,
                    mediaTypeHint = mediaTypeHint,
                    parentCommentId = parentId,
                    replyToUsername = replyToUser,
                    onResult = onResult
                )
            }
        )
    }

    // Report Dialog
    val reportTarget = pendingReportTarget
    if (reportTarget != null) {
        ReportContentDialog(
            target = reportTarget,
            onSubmit = { reason, details ->
                pendingReportTarget = null
                viewModel.submitContentReport(
                    targetType = reportTarget.targetType,
                    targetId = reportTarget.targetId,
                    postId = reportTarget.postId,
                    targetAuthorId = reportTarget.targetAuthorId,
                    targetAuthorUsername = reportTarget.targetAuthorUsername,
                    targetTitle = reportTarget.targetTitle,
                    reason = reason,
                    details = details
                )
            },
            onDismiss = { pendingReportTarget = null }
        )
    }

    // Block User Confirm Dialog
    val blockTarget = pendingBlockTarget
    if (blockTarget != null) {
        BlockUserConfirmDialog(
            username = blockTarget.username,
            onConfirm = {
                pendingBlockTarget = null
                viewModel.blockUser(blockTarget.userId, blockTarget.username)
            },
            onDismiss = { pendingBlockTarget = null }
        )
    }

    // Permissions Hub Bottom Sheet
    if (showPermissionsSheet) {
        PermissionsHubSheet(
            isFirstLaunchPrompt = !hasPromptedPermissions,
            onDismiss = {
                showPermissionsSheet = false
                if (!hasPromptedPermissions) {
                    viewModel.markPermissionsPrompted()
                }
            }
        )
    }
}

@Composable
private fun VesperYouTubeBottomBar(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    onOpenCreate: () -> Unit
) {
    Surface(
        color = ObsidianSurface,
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            HorizontalDivider(color = GlassBorderSubtle, thickness = 0.6.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                USER_DESTINATIONS.forEach { dest ->
                    val selected = !dest.isCreateAction && selectedTab == dest.index
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable {
                                if (dest.isCreateAction) {
                                    onOpenCreate()
                                } else {
                                    onSelectTab(dest.index)
                                }
                            }
                            .testTag(dest.tag)
                    ) {
                        if (dest.isCreateAction) {
                            Surface(
                                color = YoutubeRed,
                                shape = CircleShape,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Add,
                                        contentDescription = dest.label,
                                        tint = Color.White,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                            }
                        } else {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = dest.label,
                                    tint = if (selected) YoutubeRed else MutedSilver,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = dest.label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (selected) IvoryText else MutedSilver,
                                    maxLines = 1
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
private fun VesperUserTopBar(
    isOffline: Boolean,
    onOpenSearch: () -> Unit,
    onOpenCreate: () -> Unit
) {
    Surface(
        color = ObsidianSurface,
        shadowElevation = 1.dp,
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
                    .height(48.dp)
                    .padding(start = 12.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                VesperBrandLogoMark(modifier = Modifier.size(26.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = IvoryText,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
                if (isOffline) {
                    Surface(
                        color = AdminAmberColor.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(0.8.dp, AdminAmberColor.copy(alpha = 0.45f)),
                        modifier = Modifier.padding(end = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CloudOff,
                                contentDescription = "Offline",
                                tint = AdminAmberColor,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "Offline",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = AdminAmberColor
                            )
                        }
                    }
                }
                IconButton(
                    onClick = onOpenCreate,
                    modifier = Modifier.testTag("topbar_create_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Create",
                        tint = IvoryText,
                        modifier = Modifier.size(22.dp)
                    )
                }
                IconButton(
                    onClick = onOpenSearch,
                    modifier = Modifier.testTag("topbar_search_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = "Search",
                        tint = IvoryText,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            HorizontalDivider(color = GlassBorderSubtle, thickness = 0.6.dp)
        }
    }
}

@Composable
private fun UserAnnouncementBanner(
    text: String,
    type: String,
    onDismiss: () -> Unit
) {
    val accent = when (type.lowercase()) {
        "alert" -> RubyError
        "warning" -> AdminAmberColor
        else -> AdminCobaltColor
    }
    Surface(
        color = accent.copy(alpha = 0.14f),
        border = BorderStroke(0.8.dp, accent.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = IvoryText,
                modifier = Modifier.weight(1f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Dismiss announcement",
                    tint = MutedSilver,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun MiniWatchPlayerBar(
    post: PostItem,
    isPaused: Boolean,
    onExpand: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onClose: () -> Unit
) {
    val thumbRef = post.resolvedThumbRef.ifBlank { post.resolvedMediaRef }
    val thumbModel = rememberResolvedMediaModel(thumbRef, defaultExt = "jpg")
    Surface(
        color = ObsidianElevated,
        border = BorderStroke(0.8.dp, GlassBorder),
        shadowElevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onExpand)
            .testTag("mini_watch_player_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .height(46.dp)
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(ObsidianVoid)
            ) {
                if (thumbModel != null) {
                    AsyncImage(
                        model = thumbModel,
                        contentDescription = post.title.ifBlank { "Video" },
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = post.title.ifBlank { post.caption.ifBlank { "Playing video" } },
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = IvoryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "@${post.username.ifBlank { "creator" }}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedSilver,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onTogglePlayPause,
                modifier = Modifier.testTag("mini_player_toggle_play")
            ) {
                Icon(
                    imageVector = if (isPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                    contentDescription = if (isPaused) "Play" else "Pause",
                    tint = IvoryText
                )
            }
            IconButton(
                onClick = onClose,
                modifier = Modifier.testTag("mini_player_close")
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Close mini player",
                    tint = MutedSilver
                )
            }
        }
    }
}

@Composable
private fun CreateFormatRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        color = ObsidianElevated,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(0.8.dp, GlassBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                color = accent.copy(alpha = 0.16f),
                shape = CircleShape,
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = IvoryText
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSilver
                )
            }
        }
    }
}

@Composable
private fun UserAccountRestrictedScreen(
    reason: String,
    onSignOut: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = ObsidianSurface,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, RubyError.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Block,
                    contentDescription = "Suspended",
                    tint = RubyError,
                    modifier = Modifier.size(44.dp)
                )
                Text(
                    text = "Account Suspended",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = IvoryText
                )
                Text(
                    text = reason.ifBlank { "Your account has been restricted for violating community guidelines." },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSilver,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = onSignOut,
                    colors = ButtonDefaults.buttonColors(containerColor = RubyError, contentColor = Color.White),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Sign Out", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun UserMaintenanceScreen(
    onRefresh: () -> Unit,
    onSignOut: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = ObsidianSurface,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, GlassBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = "Maintenance",
                    tint = AdminAmberColor,
                    modifier = Modifier.size(44.dp)
                )
                Text(
                    text = "Vesper is Under Maintenance",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = IvoryText,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "We're updating the platform right now. Please check back in a few minutes.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSilver,
                    textAlign = TextAlign.Center
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onRefresh,
                        colors = ButtonDefaults.buttonColors(containerColor = YoutubeRed, contentColor = Color.White),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text("Retry", fontWeight = FontWeight.SemiBold)
                    }
                    OutlinedButton(
                        onClick = onSignOut,
                        border = BorderStroke(1.dp, GlassBorder),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text("Sign Out", color = IvoryText)
                    }
                }
            }
        }
    }
}
