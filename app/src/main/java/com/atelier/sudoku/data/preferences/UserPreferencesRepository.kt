package com.atelier.sudoku.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.userPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "kanso_user_preferences"
)

class UserPreferencesRepository(
    private val dataStore: DataStore<Preferences>
) {
    constructor(context: Context) : this(context.applicationContext.userPreferencesDataStore)

    private object Keys {
        val THEME = stringPreferencesKey("editorial_theme")
        val DARK_CONFIG = stringPreferencesKey("dark_config")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val SHOW_TIMER = booleanPreferencesKey("show_timer")
        val MISTAKE_LIMIT_ENABLED = booleanPreferencesKey("mistake_limit_enabled")
        val AUTO_PRUNE_NOTES = booleanPreferencesKey("auto_prune_notes")
        val HIGHLIGHT_SELECTED = booleanPreferencesKey("highlight_selected")
        val HIGHLIGHT_PEER_ZONES = booleanPreferencesKey("highlight_peer_zones")
        val HIGHLIGHT_MATCHING_DIGITS = booleanPreferencesKey("highlight_matching_digits")
        val HIGHLIGHT_CONFLICTS = booleanPreferencesKey("highlight_conflicts")
        val DIM_COMPLETED_DIGITS = booleanPreferencesKey("dim_completed_digits")
    }

    val preferencesFlow: Flow<UserPreferences> = dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { prefs ->
            val theme = prefs[Keys.THEME]
                ?.let { runCatching { EditorialTheme.valueOf(it) }.getOrNull() }
                ?: EditorialTheme.WARM_PAPER
            val darkConfig = prefs[Keys.DARK_CONFIG]
                ?.let { runCatching { ThemeDarkConfig.valueOf(it) }.getOrNull() }
                ?: ThemeDarkConfig.FOLLOW_SYSTEM

            UserPreferences(
                theme = theme,
                darkConfig = darkConfig,
                soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
                hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
                showTimer = prefs[Keys.SHOW_TIMER] ?: true,
                mistakeLimitEnabled = prefs[Keys.MISTAKE_LIMIT_ENABLED] ?: false,
                autoPruneNotes = prefs[Keys.AUTO_PRUNE_NOTES] ?: true,
                highlightSelected = prefs[Keys.HIGHLIGHT_SELECTED] ?: true,
                highlightPeerZones = prefs[Keys.HIGHLIGHT_PEER_ZONES] ?: true,
                highlightMatchingDigits = prefs[Keys.HIGHLIGHT_MATCHING_DIGITS] ?: true,
                highlightConflicts = prefs[Keys.HIGHLIGHT_CONFLICTS] ?: true,
                dimCompletedDigits = prefs[Keys.DIM_COMPLETED_DIGITS] ?: true
            )
        }

    suspend fun setTheme(theme: EditorialTheme) {
        dataStore.edit { it[Keys.THEME] = theme.name }
    }

    suspend fun setDarkConfig(config: ThemeDarkConfig) {
        dataStore.edit { it[Keys.DARK_CONFIG] = config.name }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun setShowTimer(show: Boolean) {
        dataStore.edit { it[Keys.SHOW_TIMER] = show }
    }

    suspend fun setMistakeLimitEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.MISTAKE_LIMIT_ENABLED] = enabled }
    }

    suspend fun setAutoPruneNotes(enabled: Boolean) {
        dataStore.edit { it[Keys.AUTO_PRUNE_NOTES] = enabled }
    }

    suspend fun setHighlightSelected(enabled: Boolean) {
        dataStore.edit { it[Keys.HIGHLIGHT_SELECTED] = enabled }
    }

    suspend fun setHighlightPeerZones(enabled: Boolean) {
        dataStore.edit { it[Keys.HIGHLIGHT_PEER_ZONES] = enabled }
    }

    suspend fun setHighlightMatchingDigits(enabled: Boolean) {
        dataStore.edit { it[Keys.HIGHLIGHT_MATCHING_DIGITS] = enabled }
    }

    suspend fun setHighlightConflicts(enabled: Boolean) {
        dataStore.edit { it[Keys.HIGHLIGHT_CONFLICTS] = enabled }
    }

    suspend fun setDimCompletedDigits(enabled: Boolean) {
        dataStore.edit { it[Keys.DIM_COMPLETED_DIGITS] = enabled }
    }
}
