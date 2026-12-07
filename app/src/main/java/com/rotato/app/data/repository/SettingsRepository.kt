package com.rotato.app.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.rotato.app.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.rotatoSettingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "rotato_settings"
)

/**
 * Per-device settings persisted locally in Jetpack DataStore.
 * Theme preferences are intentionally local and not synced to Firestore.
 */
class SettingsRepository(private val context: Context) {

    private val themeModeKey = stringPreferencesKey("theme_mode")

    val themeMode: Flow<ThemeMode> = context.rotatoSettingsDataStore.data.map { prefs ->
        ThemeMode.fromString(prefs[themeModeKey])
    }

    suspend fun getThemeModeOnce(): ThemeMode = themeMode.first()

    suspend fun setThemeMode(mode: ThemeMode) {
        context.rotatoSettingsDataStore.edit { prefs ->
            prefs[themeModeKey] = mode.name
        }
    }
}
