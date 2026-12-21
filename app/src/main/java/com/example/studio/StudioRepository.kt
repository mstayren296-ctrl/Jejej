package com.example.studio

import com.example.data.AppAdminConfig
import com.example.data.FirebaseBootstrap
import com.example.data.FirestoreMappers
import com.example.data.OperationType
import com.example.data.handleFirestoreError
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

data class CloudLiveUiState(
    val versionRecord: LiveUiVersionRecord? = null,
    val liveUpdate: LiveForceUpdateConfig? = null,
    val liveBranding: LiveBrandingConfig? = null,
    val rtdbConnected: Boolean = false,
    val firestoreConnected: Boolean = false
)

class StudioRepository(
    private val db: FirebaseFirestore = FirebaseBootstrap.db,
    private val rtdb: FirebaseDatabase = FirebaseBootstrap.rtdb,
    private val auth: FirebaseAuth = FirebaseBootstrap.auth
) {

    private fun requireActorEmail(): String =
        auth.currentUser?.email?.takeIf { it.isNotBlank() }
            ?: auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: error("লাইভ আপডেট পাঠাতে প্রথমে লগইন করুন।")

    private fun DataSnapshot.toStringAnyMap(): Map<String, Any?>? {
        val raw = value as? Map<*, *> ?: return null
        val out = HashMap<String, Any?>(raw.size)
        raw.forEach { (k, v) ->
            val key = k?.toString() ?: return@forEach
            out[key] = v
        }
        return out
    }

    private fun mapToVersionRecord(id: String, map: Map<String, Any?>): LiveUiVersionRecord? {
        val schemaJson = (map["schemaJson"] as? String).orEmpty()
        if (schemaJson.isBlank()) return null
        val publishedAt = (map["publishedAtMillis"] as? Number)?.toLong() ?: 0L
        return LiveUiVersionRecord(
            id = (map["id"] as? String)?.ifBlank { id } ?: id,
            version = (map["version"] as? String).orEmpty().ifBlank { "2.0.0" },
            screen = (map["screen"] as? String).orEmpty().ifBlank { "global_update" },
            releaseNote = (map["releaseNote"] as? String).orEmpty(),
            schemaJson = schemaJson,
            publishedBy = (map["publishedBy"] as? String).orEmpty(),
            publishedAtMillis = publishedAt,
            blockCount = (map["blockCount"] as? Number)?.toInt() ?: 0,
            primaryColor = (map["primaryColor"] as? String).orEmpty().ifBlank { "#06B6D4" },
            appTitle = (map["appTitle"] as? String).orEmpty().ifBlank { "Vesper" },
            logoUrl = (map["logoUrl"] as? String).orEmpty(),
            forceUpdate = (map["forceUpdate"] as? Boolean) ?: false,
            latestVersionCode = (map["latestVersionCode"] as? Number)?.toInt() ?: 1,
            isRollback = (map["isRollback"] as? Boolean) ?: false
        )
    }

    private fun mapToUpdatePair(map: Map<String, Any?>): Pair<LiveForceUpdateConfig, LiveBrandingConfig> {
        val update = LiveForceUpdateConfig(
            forceUpdate = (map["forceUpdate"] as? Boolean) ?: false,
            showUpdateDialog = (map["showUpdateDialog"] as? Boolean) ?: false,
            latestVersionName = (map["latestVersionName"] as? String).orEmpty().ifBlank { "2.0.0" },
            latestVersionCode = (map["latestVersionCode"] as? Number)?.toInt() ?: 2,
            minRequiredVersionCode = (map["minRequiredVersionCode"] as? Number)?.toInt() ?: 2,
            updateTitle = (map["updateTitle"] as? String).orEmpty().ifBlank { "নতুন আপডেট চলে এসেছে!" },
            updateMessage = (map["updateMessage"] as? String).orEmpty(),
            updateButtonText = (map["updateButtonText"] as? String).orEmpty().ifBlank { "এখনই আপডেট করুন" },
            updateUrl = (map["updateUrl"] as? String).orEmpty(),
            changelog = (map["changelog"] as? String).orEmpty(),
            allowSkip = (map["allowSkip"] as? Boolean) ?: false
        )
        val branding = LiveBrandingConfig(
            appName = (map["appName"] as? String).orEmpty().ifBlank { "Vesper" },
            tagline = (map["tagline"] as? String).orEmpty(),
            logoUrl = (map["logoUrl"] as? String).orEmpty(),
            splashLogoUrl = (map["splashLogoUrl"] as? String).orEmpty(),
            badgeText = (map["badgeText"] as? String).orEmpty().ifBlank { "LIVE" },
            supportUrl = (map["supportUrl"] as? String).orEmpty()
        )
        return update to branding
    }

    fun observeLiveUi(): Flow<CloudLiveUiState> {
        val rtdbUiFlow = callbackFlow {
            val ref = rtdb.getReference(PATH_LIVE_UI)
            val listener = object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val rec = snapshot.toStringAnyMap()?.let { mapToVersionRecord("liveUi", it) }
                    trySend(Pair(true, rec))
                }

                override fun onCancelled(error: DatabaseError) {
                    trySend(Pair(false, null))
                }
            }
            ref.addValueEventListener(listener)
            awaitClose { ref.removeEventListener(listener) }
        }

        val fsUiFlow = db.collection("system").document("liveUi")
            .snapshots()
            .map { doc ->
                val rec = if (doc.exists()) mapToVersionRecord(doc.id, doc.data ?: emptyMap()) else null
                Pair(true, rec)
            }
            .catch { err ->
                if (err is CancellationException) throw err
                emit(Pair(false, null))
            }

        val rtdbUpdateFlow = callbackFlow {
            val ref = rtdb.getReference(PATH_APP_UPDATE)
            val listener = object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    trySend(snapshot.toStringAnyMap()?.let { mapToUpdatePair(it) })
                }

                override fun onCancelled(error: DatabaseError) {
                    trySend(null)
                }
            }
            ref.addValueEventListener(listener)
            awaitClose { ref.removeEventListener(listener) }
        }

        return combine(rtdbUiFlow, fsUiFlow, rtdbUpdateFlow) { (rtdbOk, rtdbRec), (fsOk, fsRec), livePair ->
            val latest = when {
                rtdbRec != null && fsRec != null ->
                    if (fsRec.publishedAtMillis >= rtdbRec.publishedAtMillis) fsRec else rtdbRec
                rtdbRec != null -> rtdbRec
                else -> fsRec
            }
            CloudLiveUiState(
                versionRecord = latest,
                liveUpdate = livePair?.first,
                liveBranding = livePair?.second,
                rtdbConnected = rtdbOk,
                firestoreConnected = fsOk
            )
        }
    }

    fun observeVersionHistory(): Flow<List<LiveUiVersionRecord>> {
        val rtdbFlow = callbackFlow {
            val ref = rtdb.getReference(PATH_LIVE_UI_VERSIONS)
            val listener = object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val items = snapshot.children.mapNotNull { child ->
                        val key = child.key ?: return@mapNotNull null
                        child.toStringAnyMap()?.let { mapToVersionRecord(key, it) }
                    }
                    trySend(items)
                }

                override fun onCancelled(error: DatabaseError) {
                    trySend(emptyList())
                }
            }
            ref.addValueEventListener(listener)
            awaitClose { ref.removeEventListener(listener) }
        }

        val fsFlow = db.collection("system").document("liveUi")
            .collection("versions")
            .orderBy("publishedAtMillis", Query.Direction.DESCENDING)
            .limit(40)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    mapToVersionRecord(doc.id, doc.data ?: emptyMap())
                }
            }
            .catch { err ->
                if (err is CancellationException) throw err
                emit(emptyList())
            }

        return combine(rtdbFlow, fsFlow) { rtdbItems, fsItems ->
            (rtdbItems + fsItems)
                .distinctBy { it.id }
                .sortedByDescending { it.publishedAtMillis }
        }
    }

    fun observeAppConfig(): Flow<AppAdminConfig> {
        val rtdbFlow = callbackFlow {
            val ref = rtdb.getReference(PATH_APP_CONFIG)
            val listener = object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val map = snapshot.toStringAnyMap()
                    trySend(if (map != null) FirestoreMappers.mapToAppAdminConfig(map) else AppAdminConfig())
                }

                override fun onCancelled(error: DatabaseError) {
                    trySend(AppAdminConfig())
                }
            }
            ref.addValueEventListener(listener)
            awaitClose { ref.removeEventListener(listener) }
        }

        val fsFlow = db.collection("system").document("appConfig")
            .snapshots()
            .map { doc ->
                if (doc.exists()) FirestoreMappers.mapToAppAdminConfig(doc.data ?: emptyMap()) else AppAdminConfig()
            }
            .catch { err ->
                if (err is CancellationException) throw err
                emit(AppAdminConfig())
            }

        return combine(rtdbFlow, fsFlow) { rCfg, fCfg ->
            if (fCfg.updatedAtMillis > rCfg.updatedAtMillis) fCfg else rCfg
        }
    }

    suspend fun publishLiveUi(
        schemaJson: String,
        schema: LiveUiSchema,
        releaseNote: String,
        syncAppConfig: Boolean,
        isRollback: Boolean = false
    ): Result<LiveUiVersionRecord> = try {
        val actor = requireActorEmail()
        val now = System.currentTimeMillis()
        val versionId = "v_${now}_${UUID.randomUUID().toString().take(6)}"
        val record = LiveUiVersionRecord(
            id = versionId,
            version = schema.version,
            screen = schema.screen,
            releaseNote = releaseNote.trim().ifBlank {
                schema.note.ifBlank {
                    when {
                        isRollback -> "পূর্ববর্তী ভার্সন রোলব্যাক"
                        schema.update.forceUpdate -> "বাধ্যতামূলক ফোর্স আপডেট (v${schema.update.latestVersionName})"
                        else -> "লাইভ লোগো ও ইন্টারফেস আপডেট"
                    }
                }
            },
            schemaJson = schemaJson,
            publishedBy = actor,
            publishedAtMillis = now,
            blockCount = schema.blocks.size,
            primaryColor = schema.theme.primaryColor,
            appTitle = schema.branding.appName.ifBlank { schema.topBar.title },
            logoUrl = schema.branding.logoUrl,
            forceUpdate = schema.update.forceUpdate,
            latestVersionCode = schema.update.latestVersionCode,
            isRollback = isRollback
        )

        val payload = hashMapOf<String, Any>(
            "id" to record.id,
            "version" to record.version,
            "screen" to record.screen,
            "releaseNote" to record.releaseNote,
            "schemaJson" to record.schemaJson,
            "publishedBy" to record.publishedBy,
            "publishedAtMillis" to record.publishedAtMillis,
            "blockCount" to record.blockCount,
            "primaryColor" to record.primaryColor,
            "appTitle" to record.appTitle,
            "logoUrl" to record.logoUrl,
            "forceUpdate" to record.forceUpdate,
            "latestVersionCode" to record.latestVersionCode,
            "isRollback" to record.isRollback
        )

        val appUpdateMap = StudioJsonCodec.updateToRtdbMap(
            update = schema.update,
            branding = schema.branding,
            theme = schema.theme,
            updatedBy = actor
        )

        val (rtdbRes, fsRes) = coroutineScope {
            val rDef = async {
                runCatching {
                    rtdb.getReference(PATH_LIVE_UI).setValue(payload).await()
                    rtdb.getReference(PATH_LIVE_UI_VERSIONS).child(record.id).setValue(payload).await()
                    rtdb.getReference(PATH_APP_UPDATE).setValue(appUpdateMap).await()
                    if (syncAppConfig) {
                        val cfgMap = StudioJsonCodec.flagsToAppConfigMap(
                            flags = schema.flags,
                            update = schema.update,
                            branding = schema.branding,
                            theme = schema.theme,
                            updatedBy = actor
                        )
                        rtdb.getReference(PATH_APP_CONFIG).updateChildren(cfgMap).await()
                    }
                }
            }
            val fDef = async {
                runCatching {
                    db.collection("system").document("liveUi").set(payload, SetOptions.merge()).await()
                    db.collection("system").document("liveUi")
                        .collection("versions").document(record.id).set(payload).await()
                    db.collection("system").document("appUpdate").set(appUpdateMap, SetOptions.merge()).await()
                    if (syncAppConfig) {
                        val cfgMap = StudioJsonCodec.flagsToAppConfigMap(
                            flags = schema.flags,
                            update = schema.update,
                            branding = schema.branding,
                            theme = schema.theme,
                            updatedBy = actor
                        )
                        db.collection("system").document("appConfig").set(cfgMap, SetOptions.merge()).await()
                    }
                }
            }
            rDef.await() to fDef.await()
        }

        if (rtdbRes.isFailure && fsRes.isFailure) {
            val err = rtdbRes.exceptionOrNull() ?: fsRes.exceptionOrNull()!!
            handleFirestoreError(err, OperationType.WRITE, PATH_LIVE_UI)
            throw err
        }

        Result.success(record)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, PATH_LIVE_UI)
        Result.failure(e)
    }

    suspend fun pushForceUpdateDirect(
        update: LiveForceUpdateConfig,
        branding: LiveBrandingConfig,
        theme: LiveThemeTokens
    ): Result<Unit> = try {
        val actor = requireActorEmail()
        val map = StudioJsonCodec.updateToRtdbMap(update, branding, theme, actor)
        val (rtdbRes, fsRes) = coroutineScope {
            val rDef = async {
                runCatching {
                    rtdb.getReference(PATH_APP_UPDATE).setValue(map).await()
                    rtdb.getReference(PATH_APP_CONFIG).updateChildren(
                        mapOf(
                            "forceUpdate" to update.forceUpdate,
                            "latestVersionName" to update.latestVersionName,
                            "latestVersionCode" to update.latestVersionCode,
                            "minRequiredVersionCode" to update.minRequiredVersionCode,
                            "updateTitle" to update.updateTitle,
                            "updateMessage" to update.updateMessage,
                            "updateUrl" to update.updateUrl,
                            "appName" to branding.appName,
                            "logoUrl" to branding.logoUrl,
                            "updatedAtMillis" to System.currentTimeMillis(),
                            "updatedBy" to actor
                        )
                    ).await()
                }
            }
            val fDef = async {
                runCatching {
                    db.collection("system").document("appUpdate").set(map, SetOptions.merge()).await()
                    db.collection("system").document("appConfig").set(
                        mapOf(
                            "forceUpdate" to update.forceUpdate,
                            "latestVersionName" to update.latestVersionName,
                            "latestVersionCode" to update.latestVersionCode,
                            "minRequiredVersionCode" to update.minRequiredVersionCode,
                            "updateTitle" to update.updateTitle,
                            "updateMessage" to update.updateMessage,
                            "updateUrl" to update.updateUrl,
                            "appName" to branding.appName,
                            "logoUrl" to branding.logoUrl,
                            "updatedAtMillis" to System.currentTimeMillis(),
                            "updatedBy" to actor
                        ),
                        SetOptions.merge()
                    ).await()
                }
            }
            rDef.await() to fDef.await()
        }
        if (rtdbRes.isFailure && fsRes.isFailure) {
            throw (rtdbRes.exceptionOrNull() ?: fsRes.exceptionOrNull()!!)
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, PATH_APP_UPDATE)
        Result.failure(e)
    }

    suspend fun pushAppConfigOnly(
        flags: LiveAppFlags,
        update: LiveForceUpdateConfig,
        branding: LiveBrandingConfig,
        theme: LiveThemeTokens
    ): Result<Unit> = try {
        val actor = requireActorEmail()
        val cfgMap = StudioJsonCodec.flagsToAppConfigMap(flags, update, branding, theme, actor)
        val (rtdbRes, fsRes) = coroutineScope {
            val rDef = async {
                runCatching {
                    rtdb.getReference(PATH_APP_CONFIG).updateChildren(cfgMap).await()
                }
            }
            val fDef = async {
                runCatching {
                    db.collection("system").document("appConfig").set(cfgMap, SetOptions.merge()).await()
                }
            }
            rDef.await() to fDef.await()
        }
        if (rtdbRes.isFailure && fsRes.isFailure) {
            throw (rtdbRes.exceptionOrNull() ?: fsRes.exceptionOrNull()!!)
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, PATH_APP_CONFIG)
        Result.failure(e)
    }

    suspend fun deleteVersionRecord(id: String): Result<Unit> = try {
        requireActorEmail()
        runCatching { rtdb.getReference(PATH_LIVE_UI_VERSIONS).child(id).removeValue().await() }
        runCatching {
            db.collection("system").document("liveUi").collection("versions").document(id).delete().await()
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    companion object {
        const val PATH_APP_UPDATE = "system/appUpdate"
        const val PATH_LIVE_UI = "system/liveUi"
        const val PATH_LIVE_UI_VERSIONS = "system/liveUiVersions"
        const val PATH_APP_CONFIG = "system/appConfig"
    }
}
