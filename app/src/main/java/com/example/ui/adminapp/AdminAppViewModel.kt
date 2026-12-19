package com.example.ui.adminapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppAdminConfig
import com.example.data.ContentReport
import com.example.data.GroupMessage
import com.example.data.GroupRoom
import com.example.data.OFFICIAL_ACCOUNT_EMAIL
import com.example.data.PostItem
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.VesperRepository
import com.example.data.VesperSettingsStore
import com.example.data.friendlyNetworkMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class AdminAppViewModel(
    private val repository: VesperRepository,
    private val settingsStore: VesperSettingsStore,
    val currentUserId: String,
    val currentUserEmail: String
) : ViewModel() {

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _isWipingData = MutableStateFlow(false)
    val isWipingData: StateFlow<Boolean> = _isWipingData.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _refreshTick = MutableStateFlow(0)

    private val _adminVerified = MutableStateFlow<Boolean?>(null)
    val adminVerified: StateFlow<Boolean?> = _adminVerified.asStateFlow()

    val appAdminConfig: StateFlow<AppAdminConfig> = _refreshTick
        .flatMapLatest { repository.observeAppAdminConfig() }
        .catch { err -> if (err is CancellationException) throw err }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppAdminConfig())

    val adminProfile: StateFlow<UserProfile?> = repository.observeUserProfile(currentUserId)
        .catch { err -> if (err is CancellationException) throw err; emit(null) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val isCurrentUserAdmin: StateFlow<Boolean> = combine(
        adminVerified,
        appAdminConfig
    ) { verified, cfg ->
        val emailOwner = currentUserEmail.trim().equals(OFFICIAL_ACCOUNT_EMAIL, ignoreCase = true)
        emailOwner || verified == true || cfg.adminUids.contains(currentUserId)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        currentUserEmail.trim().equals(OFFICIAL_ACCOUNT_EMAIL, ignoreCase = true)
    )

    val usersState: StateFlow<UiState<List<UserProfile>>> = _refreshTick
        .flatMapLatest {
            repository.observeAllCreators(limit = 250)
                .map<List<UserProfile>, UiState<List<UserProfile>>> { UiState.Success(it) }
                .catch { err ->
                    if (err is CancellationException) throw err
                    emit(UiState.Error(friendlyNetworkMessage(err, "Unable to load users.")))
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    val postsState: StateFlow<UiState<List<PostItem>>> = _refreshTick
        .flatMapLatest {
            repository.observeAllPostsForAdmin(limit = 250)
                .map<List<PostItem>, UiState<List<PostItem>>> { UiState.Success(it) }
                .catch { err ->
                    if (err is CancellationException) throw err
                    emit(UiState.Error(friendlyNetworkMessage(err, "Unable to load posts.")))
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    val reportsState: StateFlow<UiState<List<ContentReport>>> = _refreshTick
        .flatMapLatest {
            repository.observeAllReports()
                .map<List<ContentReport>, UiState<List<ContentReport>>> { UiState.Success(it) }
                .catch { err ->
                    if (err is CancellationException) throw err
                    emit(UiState.Error(friendlyNetworkMessage(err, "Unable to load reports.")))
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    val groupsState: StateFlow<UiState<List<GroupRoom>>> = _refreshTick
        .flatMapLatest {
            repository.observeGroups()
                .map<List<GroupRoom>, UiState<List<GroupRoom>>> { UiState.Success(it) }
                .catch { err ->
                    if (err is CancellationException) throw err
                    emit(UiState.Error(friendlyNetworkMessage(err, "Unable to load groups.")))
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    val voiceRoomCounts: StateFlow<Map<String, Int>> = _refreshTick
        .flatMapLatest { repository.observeVoiceRoomCounts() }
        .catch { err -> if (err is CancellationException) throw err; emit(emptyMap()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    // Passwordless Admin Group Inspector / Moderator state
    private val _inspectingGroup = MutableStateFlow<GroupRoom?>(null)
    val inspectingGroup: StateFlow<GroupRoom?> = _inspectingGroup.asStateFlow()

    val inspectingGroupMessages: StateFlow<UiState<List<GroupMessage>>> = _inspectingGroup
        .flatMapLatest { room ->
            if (room == null) {
                flowOf(UiState.Success(emptyList()))
            } else {
                repository.observeGroupMessages(room.id)
                    .map<List<GroupMessage>, UiState<List<GroupMessage>>> { UiState.Success(it) }
                    .catch { err ->
                        if (err is CancellationException) throw err
                        emit(UiState.Error(friendlyNetworkMessage(err, "Unable to load group chat.")))
                    }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Success(emptyList()))

    init {
        verifyAdminAccess()
    }

    fun verifyAdminAccess() {
        viewModelScope.launch {
            _adminVerified.value = repository.isCallerAdmin()
        }
    }

    fun clearActionMessage() {
        _actionMessage.value = null
    }

    fun openGroupWithoutPassword(room: GroupRoom) {
        _inspectingGroup.value = room
    }

    fun closeInspectingGroup() {
        _inspectingGroup.value = null
    }

    fun sendAdminGroupNotice(groupId: String, text: String) {
        val clean = text.trim()
        if (clean.isBlank()) return
        viewModelScope.launch {
            val profile = adminProfile.value ?: UserProfile(
                uid = currentUserId,
                fullName = "Vesper Admin",
                username = "admin",
                email = currentUserEmail,
                isVerified = true
            )
            val displayProfile = profile.copy(
                fullName = profile.fullName.ifBlank { "Vesper Admin" },
                username = profile.username.ifBlank { "admin" }
            )
            val res = repository.sendGroupMessage(
                groupId = groupId,
                user = displayProfile,
                text = clean,
                senderSticker = "🛡️ ADMIN"
            )
            _actionMessage.value = if (res.isSuccess) "Admin notice sent to group." else "Failed to send notice."
        }
    }

    fun deleteGroupMessage(groupId: String, messageId: String) {
        viewModelScope.launch {
            val res = repository.deleteGroupMessage(groupId, messageId)
            _actionMessage.value = if (res.isSuccess) "Message deleted." else "Could not delete message."
        }
    }

    // --- System Config & Kill-Switches ---

    fun updateConfig(patch: Map<String, Any?>, feedback: String = "Admin setting applied.") {
        viewModelScope.launch {
            val res = repository.updateAppAdminConfig(patch)
            _actionMessage.value = res.fold(
                onSuccess = { feedback },
                onFailure = { friendlyNetworkMessage(it, "Could not update admin setting.") }
            )
        }
    }

    fun toggleConfigFlag(key: String, newValue: Boolean, label: String) {
        updateConfig(
            mapOf(key to newValue),
            "$label: ${if (newValue) "ENABLED" else "DISABLED"}"
        )
    }

    fun applySystemPreset(preset: String) {
        val patch = when (preset.uppercase()) {
            "LOCKDOWN" -> mapOf(
                "isAppShutdown" to true,
                "readOnlyMode" to true,
                "uploadsDisabled" to true,
                "shortsDisabled" to true,
                "photoPostsDisabled" to true,
                "commentsDisabled" to true,
                "likesDisabled" to true,
                "signupsDisabled" to true,
                "groupCallsDisabled" to true,
                "groupCreationDisabled" to true,
                "voiceNotesDisabled" to true,
                "followActionsDisabled" to true
            )
            "READ_ONLY" -> mapOf(
                "isAppShutdown" to false,
                "readOnlyMode" to true,
                "uploadsDisabled" to true,
                "commentsDisabled" to true,
                "likesDisabled" to true,
                "followActionsDisabled" to true,
                "groupCreationDisabled" to true,
                "voiceNotesDisabled" to true
            )
            else -> mapOf(
                "isAppShutdown" to false,
                "readOnlyMode" to false,
                "uploadsDisabled" to false,
                "shortsDisabled" to false,
                "photoPostsDisabled" to false,
                "commentsDisabled" to false,
                "likesDisabled" to false,
                "signupsDisabled" to false,
                "groupCallsDisabled" to false,
                "groupCreationDisabled" to false,
                "voiceNotesDisabled" to false,
                "searchDisabled" to false,
                "reportsDisabled" to false,
                "profileEditsDisabled" to false,
                "followActionsDisabled" to false,
                "autoPlayFeedDisabled" to false
            )
        }
        val msg = when (preset.uppercase()) {
            "LOCKDOWN" -> "Emergency Lockdown ACTIVATED."
            "READ_ONLY" -> "Read-Only Freeze ACTIVATED."
            else -> "All services restored to NORMAL."
        }
        updateConfig(patch, msg)
    }

    fun addBlockedKeyword(keyword: String) {
        val clean = keyword.trim().lowercase()
        if (clean.isBlank()) return
        val current = appAdminConfig.value.blockedKeywords
        if (current.any { it.equals(clean, ignoreCase = true) }) {
            _actionMessage.value = "\"$clean\" is already blocked."
            return
        }
        updateConfig(mapOf("blockedKeywords" to (current + clean)), "Blocked keyword \"$clean\"")
    }

    fun removeBlockedKeyword(keyword: String) {
        val next = appAdminConfig.value.blockedKeywords.filterNot { it.equals(keyword, ignoreCase = true) }
        updateConfig(mapOf("blockedKeywords" to next), "Unblocked keyword \"$keyword\"")
    }

    fun clearBlockedKeywords() {
        updateConfig(mapOf("blockedKeywords" to emptyList<String>()), "Cleared all blocked keywords.")
    }

    // --- User & Follower Controls ---

    fun adjustUserFollowers(user: UserProfile, delta: Long? = null, exact: Long? = null) {
        val targetCount = (exact ?: (user.resolvedFollowersCount + (delta ?: 0L))).coerceAtLeast(0L)
        val patch = mapOf<String, Any?>(
            "followersCount" to targetCount,
            "followersOverride" to true
        )
        viewModelScope.launch {
            val res = repository.adminUpdateUserFields(user.resolvedUid, patch)
            _actionMessage.value = res.fold(
                onSuccess = { "@${user.username.ifBlank { "user" }} followers set to $targetCount" },
                onFailure = { friendlyNetworkMessage(it, "Could not update followers.") }
            )
        }
    }

    fun adjustUserStats(
        user: UserProfile,
        viewsDelta: Long,
        exactViews: Long?,
        likesDelta: Long,
        exactLikes: Long?,
        watchDelta: Long,
        resetAll: Boolean
    ) {
        val patch = if (resetAll) {
            mapOf<String, Any?>(
                "followersCount" to 0L,
                "followersOverride" to true,
                "totalViews" to 0L,
                "totalLikesReceived" to 0L,
                "watchTimeMinutes" to 0L
            )
        } else {
            val nextViews = (exactViews ?: (user.totalViews + viewsDelta)).coerceAtLeast(0L)
            val nextLikes = (exactLikes ?: (user.totalLikesReceived + likesDelta)).coerceAtLeast(0L)
            val nextWatch = (user.watchTimeMinutes + watchDelta).coerceAtLeast(0L)
            mapOf<String, Any?>(
                "totalViews" to nextViews,
                "totalLikesReceived" to nextLikes,
                "watchTimeMinutes" to nextWatch
            )
        }
        viewModelScope.launch {
            val res = repository.adminUpdateUserFields(user.resolvedUid, patch)
            _actionMessage.value = res.fold(
                onSuccess = { if (resetAll) "Reset all stats for @${user.username}" else "Updated stats for @${user.username}" },
                onFailure = { friendlyNetworkMessage(it, "Could not update user stats.") }
            )
        }
    }

    fun updateUserModeration(targetUid: String, fields: Map<String, Any?>, feedback: String) {
        viewModelScope.launch {
            val res = repository.adminUpdateUserFields(targetUid, fields)
            _actionMessage.value = res.fold(
                onSuccess = { feedback },
                onFailure = { friendlyNetworkMessage(it, "Could not update user.") }
            )
        }
    }

    fun toggleCoAdmin(user: UserProfile, makeAdmin: Boolean) {
        val current = appAdminConfig.value.adminUids
        val next = if (makeAdmin) {
            (current + user.resolvedUid).distinct()
        } else {
            current.filterNot { it == user.resolvedUid }
        }
        updateConfig(
            mapOf("adminUids" to next),
            if (makeAdmin) "Promoted @${user.username} to Co-Admin" else "Removed Co-Admin from @${user.username}"
        )
    }

    fun wipeUserPosts(targetUid: String, username: String) {
        viewModelScope.launch {
            val res = repository.adminDeleteAllPostsForUser(targetUid)
            _actionMessage.value = res.fold(
                onSuccess = { count -> "Deleted $count posts by @$username" },
                onFailure = { friendlyNetworkMessage(it, "Failed to wipe user posts.") }
            )
        }
    }

    fun bulkUsersAction(
        followersDelta: Long,
        viewsDelta: Long,
        likesDelta: Long,
        grantVerified: Boolean?,
        unbanAll: Boolean,
        label: String
    ) {
        val targetUsers = (usersState.value as? UiState.Success)?.data.orEmpty()
        if (targetUsers.isEmpty()) {
            _actionMessage.value = "No users loaded yet."
            return
        }
        viewModelScope.launch {
            val res = repository.adminBulkUpdateUsers(
                targetUsers = targetUsers,
                followersDelta = followersDelta,
                viewsDelta = viewsDelta,
                likesDelta = likesDelta,
                grantVerified = grantVerified,
                unbanAll = unbanAll
            )
            _actionMessage.value = res.fold(
                onSuccess = { count -> "Applied \"$label\" to $count accounts." },
                onFailure = { friendlyNetworkMessage(it, "Bulk action failed.") }
            )
        }
    }

    // --- Content / Likes / Dislikes / Views Controls ---

    fun adjustPostLikes(post: PostItem, delta: Long?, exact: Long?) {
        val next = (exact ?: (post.likesCount + (delta ?: 0L))).coerceAtLeast(0L)
        updatePostModeration(
            post.resolvedPostId,
            mapOf("likesCount" to next, "likesOverride" to true),
            "Likes set to $next"
        )
    }

    fun adjustPostDislikes(post: PostItem, delta: Long?, exact: Long?) {
        val next = (exact ?: (post.dislikesCount + (delta ?: 0L))).coerceAtLeast(0L)
        updatePostModeration(
            post.resolvedPostId,
            mapOf("dislikesCount" to next, "dislikesOverride" to true),
            "Dislikes set to $next"
        )
    }

    fun adjustPostViews(post: PostItem, delta: Long?, exact: Long?) {
        val next = (exact ?: (post.viewsCount + (delta ?: 0L))).coerceAtLeast(0L)
        updatePostModeration(
            post.resolvedPostId,
            mapOf("viewsCount" to next),
            "Views set to $next"
        )
    }

    fun adjustPostCommentsCount(post: PostItem, delta: Long?, exact: Long?) {
        val next = (exact ?: (post.commentsCount + (delta ?: 0L))).coerceAtLeast(0L)
        updatePostModeration(
            post.resolvedPostId,
            mapOf("commentsCount" to next),
            "Comments counter set to $next"
        )
    }

    fun updatePostModeration(postId: String, fields: Map<String, Any?>, feedback: String) {
        viewModelScope.launch {
            val res = repository.adminUpdatePostFields(postId, fields)
            _actionMessage.value = res.fold(
                onSuccess = { feedback },
                onFailure = { friendlyNetworkMessage(it, "Could not update post.") }
            )
        }
    }

    fun togglePinnedPost(post: PostItem) {
        val currentlyPinned = post.isPinned || appAdminConfig.value.pinnedPostId == post.resolvedPostId
        val nextPinned = !currentlyPinned
        viewModelScope.launch {
            repository.adminUpdatePostFields(post.resolvedPostId, mapOf("isPinned" to nextPinned))
            repository.updateAppAdminConfig(
                mapOf("pinnedPostId" to if (nextPinned) post.resolvedPostId else "")
            )
            _actionMessage.value = if (nextPinned) "Pinned post to top of Home Feed." else "Unpinned post."
        }
    }

    fun deletePost(postId: String) {
        viewModelScope.launch {
            val res = repository.deletePost(postId)
            _actionMessage.value = res.fold(
                onSuccess = { "Post deleted permanently." },
                onFailure = { friendlyNetworkMessage(it, "Could not delete post.") }
            )
        }
    }

    fun bulkPostsAction(
        targetPosts: List<PostItem>,
        visibility: String?,
        likesDelta: Long,
        viewsDelta: Long,
        label: String
    ) {
        if (targetPosts.isEmpty()) {
            _actionMessage.value = "No matching posts."
            return
        }
        viewModelScope.launch {
            val res = repository.adminBulkUpdatePosts(
                posts = targetPosts,
                visibility = visibility,
                likesDelta = likesDelta,
                viewsDelta = viewsDelta
            )
            _actionMessage.value = res.fold(
                onSuccess = { count -> "Applied \"$label\" to $count posts." },
                onFailure = { friendlyNetworkMessage(it, "Bulk post update failed.") }
            )
        }
    }

    // --- Reports ---

    fun resolveReport(reportId: String, status: String) {
        viewModelScope.launch {
            val res = repository.updateReportStatus(reportId, status)
            _actionMessage.value = res.fold(
                onSuccess = { "Report marked as ${status.uppercase()}" },
                onFailure = { friendlyNetworkMessage(it, "Could not update report.") }
            )
        }
    }

    fun deleteReport(reportId: String) {
        viewModelScope.launch {
            val res = repository.deleteReport(reportId)
            _actionMessage.value = res.fold(
                onSuccess = { "Report deleted." },
                onFailure = { friendlyNetworkMessage(it, "Could not delete report.") }
            )
        }
    }

    fun clearResolvedReports() {
        viewModelScope.launch {
            val res = repository.clearResolvedReports()
            _actionMessage.value = res.fold(
                onSuccess = { count -> "Cleared $count resolved/dismissed reports." },
                onFailure = { friendlyNetworkMessage(it, "Could not clear reports.") }
            )
        }
    }

    // --- Groups & System ---

    fun endGroupVoiceCall(groupId: String) {
        viewModelScope.launch {
            val res = repository.adminEndGroupVoiceCall(groupId)
            _actionMessage.value = res.fold(
                onSuccess = { "Active group call ended." },
                onFailure = { friendlyNetworkMessage(it, "No active call or failed to end.") }
            )
        }
    }

    fun updateGroupPassword(groupId: String, newPassword: String?) {
        viewModelScope.launch {
            val res = repository.updateGroupPassword(groupId, newPassword)
            _actionMessage.value = res.fold(
                onSuccess = {
                    val msg = if (newPassword.isNullOrBlank()) "Group password removed (unlocked)." else "Group password updated."
                    _inspectingGroup.value = _inspectingGroup.value?.let { cur ->
                        if (cur.id == groupId) {
                            cur.copy(hasPassword = !newPassword.isNullOrBlank())
                        } else cur
                    }
                    msg
                },
                onFailure = { friendlyNetworkMessage(it, "Could not update group password.") }
            )
        }
    }

    fun clearGroupChat(groupId: String) {
        viewModelScope.launch {
            val res = repository.adminClearGroupChat(groupId)
            _actionMessage.value = res.fold(
                onSuccess = { "Group chat history cleared." },
                onFailure = { friendlyNetworkMessage(it, "Could not clear group chat.") }
            )
        }
    }

    fun deleteGroup(groupId: String) {
        viewModelScope.launch {
            val res = repository.deleteGroup(groupId)
            if (res.isSuccess && _inspectingGroup.value?.id == groupId) {
                _inspectingGroup.value = null
            }
            _actionMessage.value = res.fold(
                onSuccess = { "Group room deleted permanently." },
                onFailure = { friendlyNetworkMessage(it, "Could not delete group room.") }
            )
        }
    }

    fun recalculateAllCreatorStats() {
        val users = (usersState.value as? UiState.Success)?.data.orEmpty()
        val posts = (postsState.value as? UiState.Success)?.data.orEmpty()
        viewModelScope.launch {
            val res = repository.adminRecalculateCreatorStats(users, posts)
            _actionMessage.value = res.fold(
                onSuccess = { count -> "Synced creator stats for $count accounts." },
                onFailure = { friendlyNetworkMessage(it, "Stat sync failed.") }
            )
        }
    }

    fun forceSyncEverything() {
        _isSyncing.value = true
        _refreshTick.value += 1
        verifyAdminAccess()
        viewModelScope.launch {
            kotlinx.coroutines.delay(600L)
            _isSyncing.value = false
            _actionMessage.value = "All cloud streams synced."
        }
    }

    fun wipeAllUsersVideos() {
        if (_isWipingData.value) return
        _isWipingData.value = true
        viewModelScope.launch {
            val res = repository.wipeAllUsersVideosAndData()
            _isWipingData.value = false
            _actionMessage.value = res.fold(
                onSuccess = { "Global wipe completed." },
                onFailure = { friendlyNetworkMessage(it, "Global wipe failed.") }
            )
        }
    }
}
