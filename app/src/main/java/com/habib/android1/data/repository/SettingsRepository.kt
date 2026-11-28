package com.habib.android1.data.repository

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

val Context.dataStore by preferencesDataStore(name = "ccna_settings")

@Singleton
class SettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    object PreferencesKeys {
        val EXAM_VERSION = stringPreferencesKey("exam_version")
        val EXAM_DATE = stringPreferencesKey("exam_date")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val AI_BASE_URL = stringPreferencesKey("ai_base_url")
        val AI_MODEL = stringPreferencesKey("ai_model")
        val AI_API_KEY = stringPreferencesKey("ai_api_key")
        val NOTIFICATION_TIME = stringPreferencesKey("notification_time")
    }

    val examVersion: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[PreferencesKeys.EXAM_VERSION] ?: "v2.0"
    }

    val examDate: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[PreferencesKeys.EXAM_DATE]
    }

    val darkTheme: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[PreferencesKeys.DARK_THEME] ?: true
    }

    val aiBaseUrl: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[PreferencesKeys.AI_BASE_URL] ?: "http://10.0.2.2:11434/v1"
    }

    val aiModel: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[PreferencesKeys.AI_MODEL] ?: "llama3"
    }

    val aiApiKey: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[PreferencesKeys.AI_API_KEY] ?: ""
    }

    suspend fun setExamVersion(version: String) {
        context.dataStore.edit { prefs ->
            prefs[PreferencesKeys.EXAM_VERSION] = version
        }
    }

    suspend fun setExamDate(date: String) {
        context.dataStore.edit { prefs ->
            prefs[PreferencesKeys.EXAM_DATE] = date
        }
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[PreferencesKeys.DARK_THEME] = enabled
        }
    }

    suspend fun setAiSettings(baseUrl: String, model: String, apiKey: String) {
        context.dataStore.edit { prefs ->
            prefs[PreferencesKeys.AI_BASE_URL] = baseUrl
            prefs[PreferencesKeys.AI_MODEL] = model
            prefs[PreferencesKeys.AI_API_KEY] = apiKey
        }
    }
}
