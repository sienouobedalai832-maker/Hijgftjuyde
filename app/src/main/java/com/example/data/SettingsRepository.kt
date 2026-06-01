package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "trade_settings")

class SettingsRepository(private val context: Context) {

    companion object {
        val DARK_MODE_KEY = booleanPreferencesKey("dark_mode")
        val THEME_COLOR_INDEX_KEY = intPreferencesKey("theme_color_index")
    }

    val isDarkModeFlow: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[DARK_MODE_KEY] ?: true // Default to true (Dark Mode)
        }

    val themeColorIndexFlow: Flow<Int> = context.dataStore.data
        .map { preferences ->
            preferences[THEME_COLOR_INDEX_KEY] ?: 0 // Default to 0
        }

    suspend fun setDarkMode(isDarkMode: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[DARK_MODE_KEY] = isDarkMode
        }
    }

    suspend fun setThemeColorIndex(index: Int) {
        context.dataStore.edit { preferences ->
            preferences[THEME_COLOR_INDEX_KEY] = index
        }
    }
}
