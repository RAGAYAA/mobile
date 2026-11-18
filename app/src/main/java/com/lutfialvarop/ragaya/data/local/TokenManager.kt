package com.lutfialvarop.ragaya.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "ragaya_prefs")

class TokenManager(private val context: Context) {
    companion object {
        private val KEY_ACCESS_TOKEN = stringPreferencesKey("access_token")
        private val KEY_HAS_REF_IMAGE = booleanPreferencesKey("has_reference_image")
    }

    val accessTokenFlow: Flow<String?> = context.dataStore.data.map { it[KEY_ACCESS_TOKEN] }
    val hasReferenceImageFlow: Flow<Boolean> = context.dataStore.data.map { it[KEY_HAS_REF_IMAGE] ?: false }

    suspend fun saveSession(token: String, hasReferenceImage: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_ACCESS_TOKEN] = token
            prefs[KEY_HAS_REF_IMAGE] = hasReferenceImage
        }
    }

    suspend fun setHasReferenceImage(hasImage: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_HAS_REF_IMAGE] = hasImage
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { it.clear() }
    }
}