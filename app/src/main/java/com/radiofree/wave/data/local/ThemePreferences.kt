package com.radiofree.wave.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.radiofree.wave.domain.model.AppTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.themeDataStore: DataStore<Preferences> by preferencesDataStore(name = "shortwave_prefs")

/**
 * Gerencia a persistência da preferência de tema claro/escuro (padrão DARK).
 */
class ThemePreferences(
    private val dataStore: DataStore<Preferences>,
) {
    val themeFlow: Flow<AppTheme> = dataStore.data.map { prefs ->
        when (prefs[KEY_THEME]) {
            AppTheme.LIGHT.name -> AppTheme.LIGHT
            else -> AppTheme.DARK
        }
    }

    suspend fun setTheme(theme: AppTheme) {
        dataStore.edit { prefs ->
            prefs[KEY_THEME] = theme.name
        }
    }

    suspend fun toggleTheme() {
        dataStore.edit { prefs ->
            val current = when (prefs[KEY_THEME]) {
                AppTheme.LIGHT.name -> AppTheme.LIGHT
                else -> AppTheme.DARK
            }
            prefs[KEY_THEME] = if (current == AppTheme.DARK) AppTheme.LIGHT.name else AppTheme.DARK.name
        }
    }

    companion object {
        private val KEY_THEME = stringPreferencesKey("shortwave_theme")

        fun create(context: Context): ThemePreferences =
            ThemePreferences(context.applicationContext.themeDataStore)
    }
}
