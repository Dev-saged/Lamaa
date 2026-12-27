package com.lamma.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.lamma.app.domain.commentary.CommentaryIntensity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "lamma_settings")

enum class ThemePreset(val isDark: Boolean) {
    ROYAL_IVORY(false),      // Model 1: Royal Ivory Deck (Light - Default)
    PEARL_CRIMSON(false),    // Model 2: Pearl & Crimson Luxury (Light)
    WARM_DIWAN(false),       // Model 3: Warm Diwan Linen & Emerald Trim (Light)
    NIGHT_FELT(true)         // Optional Dark Night Table
}

const val DEFAULT_ROUND_MINUTES = 3

data class UserSettings(
    val languageCode: String = "ar",
    val themePreset: ThemePreset = ThemePreset.ROYAL_IVORY,
    val sfxEnabled: Boolean = true,
    val commentaryEnabled: Boolean = true,
    val volume: Float = 0.90f,
    val commentaryIntensity: CommentaryIntensity = CommentaryIntensity.BALANCED,
    val idleBanterEnabled: Boolean = true,
    val boldTalkEnabled: Boolean = false,
    val roundLimitMinutes: Int = DEFAULT_ROUND_MINUTES,
    val keepScreenOn: Boolean = true
) {
    val spokenIntensity: CommentaryIntensity
        get() = if (boldTalkEnabled) CommentaryIntensity.NO_LIMITS else commentaryIntensity
}

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language_code")
        val THEME = stringPreferencesKey("theme_preset")
        val SFX_ENABLED = booleanPreferencesKey("sfx_enabled")
        val COMMENTARY_ENABLED = booleanPreferencesKey("commentary_enabled")
        val VOLUME = floatPreferencesKey("volume")
        val INTENSITY = stringPreferencesKey("commentary_intensity")
        val IDLE_BANTER = booleanPreferencesKey("idle_banter_enabled")
        val BOLD_TALK = booleanPreferencesKey("bold_talk_enabled")
        val ROUND_LIMIT = intPreferencesKey("round_limit_minutes")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            languageCode = prefs[Keys.LANGUAGE] ?: "ar",
            themePreset = runCatching {
                ThemePreset.valueOf(prefs[Keys.THEME] ?: ThemePreset.ROYAL_IVORY.name)
            }.getOrDefault(ThemePreset.ROYAL_IVORY),
            sfxEnabled = prefs[Keys.SFX_ENABLED] ?: true,
            commentaryEnabled = prefs[Keys.COMMENTARY_ENABLED] ?: true,
            volume = prefs[Keys.VOLUME] ?: 0.90f,
            commentaryIntensity = runCatching {
                CommentaryIntensity.valueOf(prefs[Keys.INTENSITY] ?: CommentaryIntensity.BALANCED.name)
            }.getOrDefault(CommentaryIntensity.BALANCED),
            idleBanterEnabled = prefs[Keys.IDLE_BANTER] ?: true,
            boldTalkEnabled = prefs[Keys.BOLD_TALK] ?: false,
            roundLimitMinutes = prefs[Keys.ROUND_LIMIT] ?: DEFAULT_ROUND_MINUTES,
            keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: true
        )
    }

    suspend fun setLanguage(code: String) {
        context.dataStore.edit { it[Keys.LANGUAGE] = code }
    }

    suspend fun setThemePreset(preset: ThemePreset) {
        context.dataStore.edit { it[Keys.THEME] = preset.name }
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

    suspend fun setBoldTalkEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.BOLD_TALK] = enabled }
    }

    suspend fun setRoundLimitMinutes(minutes: Int) {
        context.dataStore.edit { it[Keys.ROUND_LIMIT] = minutes }
    }

    suspend fun setKeepScreenOn(enabled: Boolean) {
        context.dataStore.edit { it[Keys.KEEP_SCREEN_ON] = enabled }
    }

    suspend fun setIdleBanterEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.IDLE_BANTER] = enabled }
    }
}
