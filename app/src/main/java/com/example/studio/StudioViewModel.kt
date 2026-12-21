package com.example.studio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppAdminConfig
import com.example.data.friendlyNetworkMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StudioViewModel(
    private val repository: StudioRepository,
    private val draftStore: StudioDraftStore
) : ViewModel() {

    val cloudLiveUi: StateFlow<CloudLiveUiState> = repository.observeLiveUi()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), CloudLiveUiState())

    val versionHistory: StateFlow<List<LiveUiVersionRecord>> = repository.observeVersionHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptyList())

    val appConfig: StateFlow<AppAdminConfig> = repository.observeAppConfig()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), AppAdminConfig())

    private val _editorJson = MutableStateFlow(StudioTemplates.defaultJson)
    val editorJson: StateFlow<String> = _editorJson.asStateFlow()

    private val _parseResult = MutableStateFlow<LiveUiParseResult>(
        StudioJsonCodec.parse(StudioTemplates.defaultJson)
    )
    val parseResult: StateFlow<LiveUiParseResult> = _parseResult.asStateFlow()

    private val _lastValidSchema = MutableStateFlow(StudioTemplates.defaultSchema)
    val lastValidSchema: StateFlow<LiveUiSchema> = _lastValidSchema.asStateFlow()

    private val _hasUnsavedDraft = MutableStateFlow(false)
    val hasUnsavedDraft: StateFlow<Boolean> = _hasUnsavedDraft.asStateFlow()

    private val _isPublishing = MutableStateFlow(false)
    val isPublishing: StateFlow<Boolean> = _isPublishing.asStateFlow()

    private val _isSyncingConfig = MutableStateFlow(false)
    val isSyncingConfig: StateFlow<Boolean> = _isSyncingConfig.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val undoStack = ArrayDeque<String>()
    private val redoStack = ArrayDeque<String>()

    private val _canUndo = MutableStateFlow(false)
    val canUndo: StateFlow<Boolean> = _canUndo.asStateFlow()

    private val _canRedo = MutableStateFlow(false)
    val canRedo: StateFlow<Boolean> = _canRedo.asStateFlow()

    private var didHydrateInitial = false

    init {
        viewModelScope.launch {
            val savedDraft = draftStore.draftFlow.firstOrNull()
            if (savedDraft != null && savedDraft.json.isNotBlank()) {
                applyJsonInternal(savedDraft.json, recordUndo = false, markDirty = true)
                didHydrateInitial = true
            } else {
                val cloudRec = repository.observeLiveUi().firstOrNull()?.versionRecord
                if (cloudRec != null && cloudRec.schemaJson.isNotBlank()) {
                    applyJsonInternal(cloudRec.schemaJson, recordUndo = false, markDirty = false)
                }
                didHydrateInitial = true
            }
        }
    }

    fun updateEditorJson(newText: String) {
        if (newText == _editorJson.value) return
        applyJsonInternal(newText, recordUndo = true, markDirty = true)
    }

    private fun applyJsonInternal(newText: String, recordUndo: Boolean, markDirty: Boolean) {
        if (recordUndo && _editorJson.value != newText) {
            undoStack.addLast(_editorJson.value)
            if (undoStack.size > 40) undoStack.removeFirst()
            redoStack.clear()
            updateUndoRedoFlags()
        }
        _editorJson.value = newText
        val parsed = StudioJsonCodec.parse(newText)
        _parseResult.value = parsed
        if (parsed is LiveUiParseResult.Valid) {
            _lastValidSchema.value = parsed.schema
        }
        if (didHydrateInitial) {
            _hasUnsavedDraft.value = markDirty
        }
    }

    private fun updateUndoRedoFlags() {
        _canUndo.value = undoStack.isNotEmpty()
        _canRedo.value = redoStack.isNotEmpty()
    }

    fun undo() {
        if (undoStack.isEmpty()) return
        val prev = undoStack.removeLast()
        redoStack.addLast(_editorJson.value)
        updateUndoRedoFlags()
        applyJsonInternal(prev, recordUndo = false, markDirty = true)
    }

    fun redo() {
        if (redoStack.isEmpty()) return
        val next = redoStack.removeLast()
        undoStack.addLast(_editorJson.value)
        updateUndoRedoFlags()
        applyJsonInternal(next, recordUndo = false, markDirty = true)
    }

    fun formatCode() {
        StudioJsonCodec.formatJson(_editorJson.value)
            .onSuccess { formatted ->
                applyJsonInternal(formatted, recordUndo = true, markDirty = true)
                _statusBanner.value = "কোড সুন্দরভাবে ফরম্যাট করা হয়েছে।"
            }
            .onFailure {
                _statusBanner.value = "ফরম্যাট করার আগে JSON ভুল ঠিক করুন।"
            }
    }

    fun insertSnippet(blockType: String) {
        val snippet = StudioJsonCodec.snippetForType(blockType)
        StudioJsonCodec.insertBlockIntoJson(_editorJson.value, snippet)
            .onSuccess { updated ->
                applyJsonInternal(updated, recordUndo = true, markDirty = true)
                _statusBanner.value = "'$blockType' ব্লক কোডে যোগ হয়েছে!"
            }
            .onFailure {
                _statusBanner.value = "ব্লক যোগ করতে আগে বর্তমান JSON সিনট্যাক্স ঠিক করুন।"
            }
    }

    fun loadTemplate(template: StudioTemplate) {
        val currentVer = cloudLiveUi.value.versionRecord?.version ?: _lastValidSchema.value.version
        val nextVer = bumpPatchVersion(currentVer)
        val nextCode = (cloudLiveUi.value.liveUpdate?.latestVersionCode ?: _lastValidSchema.value.update.latestVersionCode) + 1
        val schemaWithBumped = template.schema.copy(
            version = nextVer,
            update = template.schema.update.copy(
                latestVersionName = nextVer,
                latestVersionCode = nextCode,
                minRequiredVersionCode = if (template.schema.update.forceUpdate) nextCode else template.schema.update.minRequiredVersionCode
            )
        )
        applyJsonInternal(StudioJsonCodec.toPrettyJson(schemaWithBumped), recordUndo = true, markDirty = true)
        _statusBanner.value = "'${template.title}' লোড হয়েছে।"
    }

    fun loadVersionIntoEditor(record: LiveUiVersionRecord) {
        applyJsonInternal(record.schemaJson, recordUndo = true, markDirty = true)
        _statusBanner.value = "v${record.version} এডিটরে লোড হয়েছে।"
    }

    fun loadFromCloudLive() {
        val liveRec = cloudLiveUi.value.versionRecord
        if (liveRec == null) {
            _statusBanner.value = "ক্লাউডে এখনো কোনো পাবলিশ করা আপডেট নেই।"
            return
        }
        applyJsonInternal(liveRec.schemaJson, recordUndo = true, markDirty = false)
        _statusBanner.value = "বর্তমান লাইভ ভার্সন (v${liveRec.version}) লোড হয়েছে।"
    }

    fun updateSchemaViaBuilder(transform: (LiveUiSchema) -> LiveUiSchema) {
        val updated = transform(_lastValidSchema.value)
        applyJsonInternal(StudioJsonCodec.toPrettyJson(updated), recordUndo = true, markDirty = true)
    }

    fun saveDraftLocally() {
        viewModelScope.launch {
            draftStore.saveDraft(_editorJson.value)
            _statusBanner.value = "ড্রাফট ফোনে সেভ হয়েছে।"
        }
    }

    fun publishNow(releaseNote: String, syncAppConfig: Boolean, bumpVersion: Boolean) {
        val parsed = StudioJsonCodec.parse(_editorJson.value)
        if (parsed !is LiveUiParseResult.Valid) {
            _statusBanner.value = "পাবলিশের আগে JSON কোডের ভুল ঠিক করুন।"
            return
        }

        val finalSchema = if (bumpVersion) {
            val baseVer = cloudLiveUi.value.versionRecord?.version ?: parsed.schema.version
            val nextVer = bumpPatchVersion(baseVer)
            val nextCode = maxOf(
                parsed.schema.update.latestVersionCode,
                (cloudLiveUi.value.liveUpdate?.latestVersionCode ?: 1) + 1
            )
            parsed.schema.copy(
                version = nextVer,
                update = parsed.schema.update.copy(
                    latestVersionName = nextVer,
                    latestVersionCode = nextCode,
                    minRequiredVersionCode = if (parsed.schema.update.forceUpdate) nextCode else parsed.schema.update.minRequiredVersionCode
                )
            )
        } else {
            parsed.schema
        }
        val finalJson = StudioJsonCodec.toPrettyJson(finalSchema)

        _isPublishing.value = true
        viewModelScope.launch {
            repository.publishLiveUi(
                schemaJson = finalJson,
                schema = finalSchema,
                releaseNote = releaseNote,
                syncAppConfig = syncAppConfig,
                isRollback = false
            ).onSuccess { record ->
                applyJsonInternal(finalJson, recordUndo = false, markDirty = false)
                draftStore.clearDraft()
                _statusBanner.value = if (finalSchema.update.forceUpdate) {
                    "ফোর্স আপডেট লাইভ! ইউজার অ্যাপে v${record.version} আপডেট পপ-আপ এখন লকড।"
                } else {
                    "সফল! নতুন লোগো ও ডিজাইন (v${record.version}) সরাসরি লাইভ হয়েছে।"
                }
            }.onFailure { err ->
                _statusBanner.value = friendlyNetworkMessage(
                    err,
                    "আপডেট পাবলিশ করা যায়নি। ইন্টারনেট ও লগইন যাচাই করুন।"
                )
            }
            _isPublishing.value = false
        }
    }

    fun toggleForceUpdateLive(enable: Boolean) {
        val current = _lastValidSchema.value
        val nextUpdate = current.update.copy(
            forceUpdate = enable,
            showUpdateDialog = enable,
            minRequiredVersionCode = if (enable) current.update.latestVersionCode else 1,
            allowSkip = !enable
        )
        _isSyncingConfig.value = true
        viewModelScope.launch {
            repository.pushForceUpdateDirect(nextUpdate, current.branding, current.theme)
                .onSuccess {
                    updateSchemaViaBuilder { it.copy(update = nextUpdate) }
                    _hasUnsavedDraft.value = false
                    _statusBanner.value = if (enable) {
                        "ফোর্স আপডেট চালু! ইউজাররা আপডেট না করলে অ্যাপ চালাতে পারবে না।"
                    } else {
                        "ফোর্স আপডেট বন্ধ করা হয়েছে — ইউজাররা স্বাভাবিকভাবে অ্যাপ চালাতে পারবে।"
                    }
                }
                .onFailure { err ->
                    _statusBanner.value = friendlyNetworkMessage(err, "ফোর্স আপডেট স্ট্যাটাস বদলানো যায়নি।")
                }
            _isSyncingConfig.value = false
        }
    }

    fun rollbackTo(record: LiveUiVersionRecord) {
        val parsed = StudioJsonCodec.parse(record.schemaJson)
        if (parsed !is LiveUiParseResult.Valid) {
            _statusBanner.value = "এই ভার্সনের JSON ফরম্যাট পড়া যায়নি।"
            return
        }
        _isPublishing.value = true
        viewModelScope.launch {
            repository.publishLiveUi(
                schemaJson = record.schemaJson,
                schema = parsed.schema,
                releaseNote = "রোলব্যাক: v${record.version}",
                syncAppConfig = true,
                isRollback = true
            ).onSuccess {
                applyJsonInternal(record.schemaJson, recordUndo = true, markDirty = false)
                _statusBanner.value = "v${record.version} আবার লাইভ করা হয়েছে!"
            }.onFailure { err ->
                _statusBanner.value = friendlyNetworkMessage(err, "রোলব্যাক ব্যর্থ হয়েছে।")
            }
            _isPublishing.value = false
        }
    }

    fun deleteVersion(id: String) {
        viewModelScope.launch {
            repository.deleteVersionRecord(id)
                .onSuccess { _statusBanner.value = "ভার্সন হিস্ট্রি মুছে ফেলা হয়েছে।" }
                .onFailure { _statusBanner.value = "মুছে ফেলা যায়নি।" }
        }
    }

    fun pushQuickMaintenanceToggle(enable: Boolean) {
        val currentCfg = appConfig.value
        val updatedFlags = LiveAppFlags(
            isAppShutdown = enable,
            shutdownTitle = currentCfg.shutdownTitle.ifBlank { "অ্যাপ আপগ্রেড চলছে" },
            shutdownMessage = currentCfg.shutdownMessage.ifBlank { "শীঘ্রই ফিরে আসছি।" },
            maintenanceEta = currentCfg.maintenanceEta.ifBlank { "Back soon" },
            announcementEnabled = currentCfg.announcementEnabled,
            announcementText = currentCfg.announcementText,
            announcementType = currentCfg.announcementType,
            readOnlyMode = currentCfg.readOnlyMode,
            uploadsDisabled = currentCfg.uploadsDisabled,
            shortsDisabled = currentCfg.shortsDisabled,
            photoPostsDisabled = currentCfg.photoPostsDisabled,
            commentsDisabled = currentCfg.commentsDisabled,
            likesDisabled = currentCfg.likesDisabled,
            signupsDisabled = currentCfg.signupsDisabled,
            groupCallsDisabled = currentCfg.groupCallsDisabled,
            searchDisabled = currentCfg.searchDisabled
        )
        pushFlagsDirect(
            updatedFlags,
            if (enable) "ইউজার অ্যাপ রক্ষণাবেক্ষণ মোডে রাখা হয়েছে।" else "ইউজার অ্যাপ আবার সবার জন্য চালু করা হয়েছে!"
        )
    }

    fun pushFlagsDirect(flags: LiveAppFlags, successMessage: String = "অ্যাপ কনফিগ সরাসরি আপডেট হয়েছে!") {
        val s = _lastValidSchema.value
        _isSyncingConfig.value = true
        viewModelScope.launch {
            repository.pushAppConfigOnly(flags, s.update, s.branding, s.theme)
                .onSuccess {
                    updateSchemaViaBuilder { it.copy(flags = flags) }
                    _hasUnsavedDraft.value = false
                    _statusBanner.value = successMessage
                }
                .onFailure { err ->
                    _statusBanner.value = friendlyNetworkMessage(err, "কনফিগ আপডেট করা যায়নি।")
                }
            _isSyncingConfig.value = false
        }
    }

    fun syncConfigFromLiveToEditor() {
        val cfg = appConfig.value
        val liveUpdate = cloudLiveUi.value.liveUpdate
        val liveBranding = cloudLiveUi.value.liveBranding
        updateSchemaViaBuilder { schema ->
            schema.copy(
                branding = liveBranding ?: schema.branding,
                update = liveUpdate ?: schema.update,
                flags = LiveAppFlags(
                    isAppShutdown = cfg.isAppShutdown,
                    shutdownTitle = cfg.shutdownTitle,
                    shutdownMessage = cfg.shutdownMessage,
                    maintenanceEta = cfg.maintenanceEta,
                    announcementEnabled = cfg.announcementEnabled,
                    announcementText = cfg.announcementText,
                    announcementType = cfg.announcementType,
                    readOnlyMode = cfg.readOnlyMode,
                    uploadsDisabled = cfg.uploadsDisabled,
                    shortsDisabled = cfg.shortsDisabled,
                    photoPostsDisabled = cfg.photoPostsDisabled,
                    commentsDisabled = cfg.commentsDisabled,
                    likesDisabled = cfg.likesDisabled,
                    signupsDisabled = cfg.signupsDisabled,
                    groupCallsDisabled = cfg.groupCallsDisabled,
                    searchDisabled = cfg.searchDisabled
                )
            )
        }
        _statusBanner.value = "লাইভ আপডেট ও ব্র্যান্ডিং এডিটরে আনা হয়েছে।"
    }

    fun showStatusMessage(message: String) {
        _statusBanner.value = message
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }
}
