package com.example.core

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import com.example.model.AppSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.vavasiyaDataStore by preferencesDataStore(name = "vavasiya_settings")

/**
 * Local DataStore repository for user preferences (language, speech rate, dark/light theme, auto-speak).
 */
class SettingsRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language_code")
        val SPEECH_RATE = floatPreferencesKey("speech_rate")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val AUTO_SPEAK = booleanPreferencesKey("auto_speak_replies")
    }

    val settingsFlow: Flow<AppSettings> = context.vavasiyaDataStore.data.map { prefs ->
        val langCode = prefs[Keys.LANGUAGE] ?: AppLanguage.ENGLISH.code
        AppSettings(
            language = AppLanguage.entries.firstOrNull { it.code == langCode } ?: AppLanguage.ENGLISH,
            speechRate = (prefs[Keys.SPEECH_RATE] ?: 1.0f).coerceIn(0.6f, 1.6f),
            darkMode = prefs[Keys.DARK_MODE] ?: true,
            autoSpeakReplies = prefs[Keys.AUTO_SPEAK] ?: true,
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.vavasiyaDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setSpeechRate(rate: Float) {
        context.vavasiyaDataStore.edit { it[Keys.SPEECH_RATE] = rate.coerceIn(0.6f, 1.6f) }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.vavasiyaDataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setAutoSpeak(enabled: Boolean) {
        context.vavasiyaDataStore.edit { it[Keys.AUTO_SPEAK] = enabled }
    }
}
