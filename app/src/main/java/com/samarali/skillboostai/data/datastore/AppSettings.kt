package com.samarali.skillboostai.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.samarali.skillboostai.ui.theme.AppTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "app_settings")

object PreferencesKeys {
    val THEME = stringPreferencesKey("theme")
    val AI_ENABLED = booleanPreferencesKey("ai_enabled")
    val MODEL_PATH = stringPreferencesKey("model_path")
    val DEFAULT_MODE = stringPreferencesKey("default_mode")
}

class AppSettings(private val context: Context) {

    val theme: Flow<AppTheme> = context.dataStore.data.map { prefs ->
        when (prefs[PreferencesKeys.THEME]) {
            "LIGHT" -> AppTheme.LIGHT
            "DARK" -> AppTheme.DARK
            else -> AppTheme.SYSTEM
        }
    }

    val aiEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[PreferencesKeys.AI_ENABLED] ?: false
    }

    val modelPath: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[PreferencesKeys.MODEL_PATH] ?: ""
    }

    val defaultModeIsAi: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[PreferencesKeys.DEFAULT_MODE] == "AI"
    }

    suspend fun setTheme(theme: AppTheme) {
        context.dataStore.edit { it[PreferencesKeys.THEME] = theme.name }
    }

    suspend fun setAiEnabled(enabled: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.AI_ENABLED] = enabled }
    }

    suspend fun setModelPath(path: String) {
        context.dataStore.edit { it[PreferencesKeys.MODEL_PATH] = path }
    }

    suspend fun setDefaultModeIsAi(isAi: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.DEFAULT_MODE] = if (isAi) "AI" else "TEMPLATES" }
    }
}
