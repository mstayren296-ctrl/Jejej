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
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.PhoneAndroid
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.studio.EditorSubMode
import com.example.studio.StudioCodeEditorScreen
import com.example.studio.StudioDashboardScreen
import com.example.studio.StudioDraftStore
import com.example.studio.StudioLivePreviewScreen
import com.example.studio.StudioPublishDialog
import com.example.studio.StudioRepository
import com.example.studio.StudioVersionsSdkScreen
import com.example.studio.StudioViewModel
import com.example.studio.StudioAuthScreen
import com.example.ui.theme.AdminAmberColor
import com.example.ui.theme.AdminEmeraldColor
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.IvoryText
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.StudioCyan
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
            VesperStudioRoot()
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

private data class StudioNavDest(
    val index: Int,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

private val STUDIO_DESTINATIONS = listOf(
    StudioNavDest(0, "হোম", Icons.Filled.Dashboard, Icons.Outlined.Dashboard, "nav_studio_home"),
    StudioNavDest(1, "কোড", Icons.Filled.Code, Icons.Outlined.Code, "nav_studio_code"),
    StudioNavDest(2, "প্রিভিউ", Icons.Filled.PhoneAndroid, Icons.Outlined.PhoneAndroid, "nav_studio_preview"),
    StudioNavDest(3, "ভার্সন", Icons.Filled.History, Icons.Outlined.History, "nav_studio_versions")
)

@Composable
private fun VesperStudioRoot() {
    val scope = rememberCoroutineScope()
    val auth = remember { FirebaseBootstrap.auth }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

    VesperTheme(darkTheme = true) {
        val user = currentUser
        if (user == null) {
            StudioAuthScreen(authScope = scope)
        } else {
            key(user.uid) {
                val vm: StudioViewModel = viewModel(
                    key = "vesper_studio_${user.uid}",
                    factory = viewModelFactory {
                        initializer {
                            val app = checkNotNull(this[APPLICATION_KEY])
                            StudioViewModel(
                                repository = StudioRepository(),
                                draftStore = StudioDraftStore(app)
                            )
                        }
                    }
                )

                StudioMainShell(
                    viewModel = vm,
                    userEmail = user.email.orEmpty(),
                    onSignOut = {
                        scope.launch {
                            withContext(NonCancellable) {
                                FirebaseBootstrap.auth.signOut()
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun StudioMainShell(
    viewModel: StudioViewModel,
    userEmail: String,
    onSignOut: () -> Unit
) {
    val cloudState by viewModel.cloudLiveUi.collectAsStateWithLifecycle()
    val versionHistory by viewModel.versionHistory.collectAsStateWithLifecycle()
    val appConfig by viewModel.appConfig.collectAsStateWithLifecycle()
    val editorJson by viewModel.editorJson.collectAsStateWithLifecycle()
    val parseResult by viewModel.parseResult.collectAsStateWithLifecycle()
    val lastValidSchema by viewModel.lastValidSchema.collectAsStateWithLifecycle()
    val hasUnsavedDraft by viewModel.hasUnsavedDraft.collectAsStateWithLifecycle()
    val isPublishing by viewModel.isPublishing.collectAsStateWithLifecycle()
    val isSyncingConfig by viewModel.isSyncingConfig.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val canUndo by viewModel.canUndo.collectAsStateWithLifecycle()
    val canRedo by viewModel.canRedo.collectAsStateWithLifecycle()

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var editorSubMode by rememberSaveable { mutableStateOf(EditorSubMode.CODE) }
    var showPublishDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusBanner) {
        val msg = statusBanner
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusBanner()
        }
    }

    BackHandler(enabled = selectedTab != 0) {
        selectedTab = 0
    }

    val isConnected = cloudState.rtdbConnected || cloudState.firestoreConnected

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
                StudioTopBar(
                    isConnected = isConnected,
                    hasUnsavedDraft = hasUnsavedDraft,
                    userEmail = userEmail,
                    onSignOut = onSignOut
                )
            },
            bottomBar = {
                if (!isExpanded) {
                    NavigationBar(
                        containerColor = ObsidianSurface,
                        tonalElevation = 0.dp
                    ) {
                        STUDIO_DESTINATIONS.forEach { dest ->
                            val selected = selectedTab == dest.index
                            NavigationBarItem(
                                selected = selected,
                                onClick = { selectedTab = dest.index },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = StudioCyan,
                                    selectedTextColor = StudioCyan,
                                    indicatorColor = StudioCyan.copy(alpha = 0.14f),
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
                        Spacer(Modifier.height(12.dp))
                        STUDIO_DESTINATIONS.forEach { dest ->
                            val selected = selectedTab == dest.index
                            NavigationRailItem(
                                selected = selected,
                                onClick = { selectedTab = dest.index },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = StudioCyan,
                                    selectedTextColor = StudioCyan,
                                    indicatorColor = StudioCyan.copy(alpha = 0.14f),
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
                        0 -> StudioDashboardScreen(
                            cloudState = cloudState,
                            appConfig = appConfig,
                            activeSchema = lastValidSchema,
                            versionHistory = versionHistory,
                            hasUnsavedDraft = hasUnsavedDraft,
                            isSyncingConfig = isSyncingConfig,
                            onOpenCodeEditor = {
                                editorSubMode = EditorSubMode.CODE
                                selectedTab = 1
                            },
                            onOpenBrandingEditor = {
                                editorSubMode = EditorSubMode.VISUAL
                                selectedTab = 1
                            },
                            onOpenPreview = { selectedTab = 2 },
                            onOpenVersions = { selectedTab = 3 },
                            onLoadTemplate = { tpl ->
                                viewModel.loadTemplate(tpl)
                                editorSubMode = EditorSubMode.CODE
                                selectedTab = 1
                            },
                            onToggleForceUpdate = viewModel::toggleForceUpdateLive,
                            onToggleMaintenance = viewModel::pushQuickMaintenanceToggle,
                            onOpenConfigTab = {
                                editorSubMode = EditorSubMode.CONFIG
                                selectedTab = 1
                            },
                            onPublishClick = { showPublishDialog = true }
                        )

                        1 -> if (isExpanded) {
                            // Tablet / Foldable Side-by-Side Split: Code Editor + Live Preview!
                            Row(modifier = Modifier.fillMaxSize()) {
                                Box(modifier = Modifier.weight(1.1f).fillMaxHeight()) {
                                    StudioCodeEditorScreen(
                                        editorJson = editorJson,
                                        parseResult = parseResult,
                                        schema = lastValidSchema,
                                        subMode = editorSubMode,
                                        canUndo = canUndo,
                                        canRedo = canRedo,
                                        isPublishing = isPublishing,
                                        isSyncingConfig = isSyncingConfig,
                                        onSelectSubMode = { editorSubMode = it },
                                        onJsonChange = viewModel::updateEditorJson,
                                        onUndo = viewModel::undo,
                                        onRedo = viewModel::redo,
                                        onFormatCode = viewModel::formatCode,
                                        onInsertSnippet = viewModel::insertSnippet,
                                        onSaveDraft = viewModel::saveDraftLocally,
                                        onLoadLive = viewModel::loadFromCloudLive,
                                        onUpdateSchema = viewModel::updateSchemaViaBuilder,
                                        onPushFlagsDirect = { flags -> viewModel.pushFlagsDirect(flags) },
                                        onSyncFlagsFromLive = viewModel::syncConfigFromLiveToEditor,
                                        onOpenPreview = { selectedTab = 2 },
                                        onPublishClick = { showPublishDialog = true },
                                        onShowMessage = viewModel::showStatusMessage
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .fillMaxHeight()
                                        .background(GlassBorder)
                                )
                                Box(modifier = Modifier.weight(0.9f).fillMaxHeight()) {
                                    StudioLivePreviewScreen(
                                        schema = lastValidSchema,
                                        parseResult = parseResult,
                                        isPublishing = isPublishing,
                                        onEditCode = { editorSubMode = EditorSubMode.CODE },
                                        onPublishClick = { showPublishDialog = true }
                                    )
                                }
                            }
                        } else {
                            StudioCodeEditorScreen(
                                editorJson = editorJson,
                                parseResult = parseResult,
                                schema = lastValidSchema,
                                subMode = editorSubMode,
                                canUndo = canUndo,
                                canRedo = canRedo,
                                isPublishing = isPublishing,
                                isSyncingConfig = isSyncingConfig,
                                onSelectSubMode = { editorSubMode = it },
                                onJsonChange = viewModel::updateEditorJson,
                                onUndo = viewModel::undo,
                                onRedo = viewModel::redo,
                                onFormatCode = viewModel::formatCode,
                                onInsertSnippet = viewModel::insertSnippet,
                                onSaveDraft = viewModel::saveDraftLocally,
                                onLoadLive = viewModel::loadFromCloudLive,
                                onUpdateSchema = viewModel::updateSchemaViaBuilder,
                                onPushFlagsDirect = { flags -> viewModel.pushFlagsDirect(flags) },
                                onSyncFlagsFromLive = viewModel::syncConfigFromLiveToEditor,
                                onOpenPreview = { selectedTab = 2 },
                                onPublishClick = { showPublishDialog = true },
                                onShowMessage = viewModel::showStatusMessage
                            )
                        }

                        2 -> StudioLivePreviewScreen(
                            schema = lastValidSchema,
                            parseResult = parseResult,
                            isPublishing = isPublishing,
                            onEditCode = {
                                editorSubMode = EditorSubMode.CODE
                                selectedTab = 1
                            },
                            onPublishClick = { showPublishDialog = true }
                        )

                        3 -> StudioVersionsSdkScreen(
                            liveVersionId = cloudState.versionRecord?.id,
                            versionHistory = versionHistory,
                            isPublishing = isPublishing,
                            onLoadVersion = { rec ->
                                viewModel.loadVersionIntoEditor(rec)
                                editorSubMode = EditorSubMode.CODE
                                selectedTab = 1
                            },
                            onRollbackVersion = viewModel::rollbackTo,
                            onDeleteVersion = viewModel::deleteVersion,
                            onShowMessage = viewModel::showStatusMessage
                        )
                    }
                }
            }
        }
    }

    if (showPublishDialog) {
        StudioPublishDialog(
            schema = lastValidSchema,
            liveVersion = cloudState.versionRecord?.version,
            isPublishing = isPublishing,
            onDismiss = { showPublishDialog = false },
            onConfirmPublish = { note, syncCfg, bumpVer ->
                showPublishDialog = false
                viewModel.publishNow(
                    releaseNote = note,
                    syncAppConfig = syncCfg,
                    bumpVersion = bumpVer
                )
            }
        )
    }
}

@Composable
private fun StudioTopBar(
    isConnected: Boolean,
    hasUnsavedDraft: Boolean,
    userEmail: String,
    onSignOut: () -> Unit
) {
    Surface(
        color = ObsidianSurface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.vesper_studio_icon),
                    contentDescription = "Vesper Studio লোগো",
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(9.dp))
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = IvoryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (isConnected) AdminEmeraldColor else AdminAmberColor)
                        )
                        if (hasUnsavedDraft) {
                            Surface(
                                color = AdminAmberColor.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(4.dp),
                                border = BorderStroke(0.6.dp, AdminAmberColor.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = "UNSAVED",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMonoFamily,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = AdminAmberColor,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = userEmail.ifBlank { "লাইভ আপডেট স্টুডিও" },
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = MutedSilver,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onSignOut,
                    modifier = Modifier.testTag("studio_sign_out_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Logout,
                        contentDescription = "লগআউট",
                        tint = MutedSilver,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            HorizontalDivider(color = GlassBorder, thickness = 0.8.dp)
        }
    }
}
