package com.example.studio

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.studioDraftDataStore by preferencesDataStore(name = "vesper_studio_drafts")

data class LocalDraftSnapshot(
    val json: String,
    val savedAtMillis: Long
)

class StudioDraftStore(private val context: Context) {

    private val keyDraftJson = stringPreferencesKey("draft_json")
    private val keyDraftSavedAt = longPreferencesKey("draft_saved_at")

    val draftFlow: Flow<LocalDraftSnapshot?> = context.studioDraftDataStore.data.map { prefs ->
        val json = prefs[keyDraftJson] ?: return@map null
        if (json.isBlank()) return@map null
        LocalDraftSnapshot(
            json = json,
            savedAtMillis = prefs[keyDraftSavedAt] ?: 0L
        )
    }

    suspend fun saveDraft(json: String) {
        val now = System.currentTimeMillis()
        context.studioDraftDataStore.edit { prefs ->
            prefs[keyDraftJson] = json
            prefs[keyDraftSavedAt] = now
        }
    }

    suspend fun clearDraft() {
        context.studioDraftDataStore.edit { prefs ->
            prefs.remove(keyDraftJson)
            prefs.remove(keyDraftSavedAt)
        }
    }
}
