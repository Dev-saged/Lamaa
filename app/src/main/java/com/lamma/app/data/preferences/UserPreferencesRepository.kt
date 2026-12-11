package com.lamma.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.lamma.app.domain.commentary.CommentaryIntensity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "lamma_settings")

enum class ThemeMode { SYSTEM, LIGHT, DARK }

data class UserSettings(
    val languageCode: String = "ar",
    val themeMode: ThemeMode = ThemeMode.DARK,
    val sfxEnabled: Boolean = true,
    val commentaryEnabled: Boolean = true,
    val volume: Float = 0.85f,
    val commentaryIntensity: CommentaryIntensity = CommentaryIntensity.BALANCED
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language_code")
        val THEME = stringPreferencesKey("theme_mode")
        val SFX_ENABLED = booleanPreferencesKey("sfx_enabled")
        val COMMENTARY_ENABLED = booleanPreferencesKey("commentary_enabled")
        val VOLUME = floatPreferencesKey("volume")
        val INTENSITY = stringPreferencesKey("commentary_intensity")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            languageCode = prefs[Keys.LANGUAGE] ?: "ar",
            themeMode = runCatching { ThemeMode.valueOf(prefs[Keys.THEME] ?: ThemeMode.DARK.name) }
                .getOrDefault(ThemeMode.DARK),
            sfxEnabled = prefs[Keys.SFX_ENABLED] ?: true,
            commentaryEnabled = prefs[Keys.COMMENTARY_ENABLED] ?: true,
            volume = prefs[Keys.VOLUME] ?: 0.85f,
            commentaryIntensity = runCatching {
                CommentaryIntensity.valueOf(prefs[Keys.INTENSITY] ?: CommentaryIntensity.BALANCED.name)
            }.getOrDefault(CommentaryIntensity.BALANCED)
        )
    }

    suspend fun setLanguage(code: String) {
        context.dataStore.edit { it[Keys.LANGUAGE] = code }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME] = mode.name }
    }

    suspend fun setSfxEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SFX_ENABLED] = enabled }
    }

    suspend fun setCommentaryEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.COMMENTARY_ENABLED] = enabled }
    }

    suspend fun setVolume(volume: Float) {
        context.dataStore.edit { it[Keys.VOLUME] = volume.coerceIn(0f, 1f) }
    }

    suspend fun setIntensity(intensity: CommentaryIntensity) {
        context.dataStore.edit { it[Keys.INTENSITY] = intensity.name }
    }
}
