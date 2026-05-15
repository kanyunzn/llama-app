package com.kanyun.llama.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "llama_settings")

class AppSettings(private val context: Context) {
    companion object {
        val SERVER_URL = stringPreferencesKey("server_url")
        val LAST_MODEL = stringPreferencesKey("last_model")
    }

    val serverUrl: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[SERVER_URL] ?: ""
    }

    val lastModel: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[LAST_MODEL] ?: ""
    }

    suspend fun saveServerUrl(url: String) {
        context.dataStore.edit { prefs ->
            prefs[SERVER_URL] = url.trimEnd('/')
        }
    }

    suspend fun saveLastModel(model: String) {
        context.dataStore.edit { prefs ->
            prefs[LAST_MODEL] = model
        }
    }
}
