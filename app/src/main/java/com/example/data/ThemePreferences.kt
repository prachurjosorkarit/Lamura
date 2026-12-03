package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class ThemeMode {
    DARK,
    LIGHT,
    SYSTEM,
}

private val Context.lumoraPrefs: DataStore<Preferences> by preferencesDataStore(name = "lumora_preferences")

class ThemePreferences(private val context: Context) {
    private val themeModeKey = stringPreferencesKey("theme_mode")
    private val knownAccountsKey = stringPreferencesKey("known_accounts")
    private val cloudSqlApiUrlKey = stringPreferencesKey("cloud_sql_api_url")

    val themeMode: Flow<ThemeMode> = context.lumoraPrefs.data.map { prefs ->
        val raw = prefs[themeModeKey] ?: ThemeMode.DARK.name
        ThemeMode.entries.firstOrNull { it.name == raw } ?: ThemeMode.DARK
    }

    val knownAccounts: Flow<List<String>> = context.lumoraPrefs.data.map { prefs ->
        val raw = prefs[knownAccountsKey].orEmpty()
        if (raw.isBlank()) emptyList() else raw.split("|").filter { it.isNotBlank() }
    }

    val cloudSqlApiUrl: Flow<String> = context.lumoraPrefs.data.map { prefs ->
        prefs[cloudSqlApiUrlKey].orEmpty()
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.lumoraPrefs.edit { prefs ->
            prefs[themeModeKey] = mode.name
        }
    }

    suspend fun setCloudSqlApiUrl(url: String) {
        context.lumoraPrefs.edit { prefs ->
            prefs[cloudSqlApiUrlKey] = url.trim()
        }
    }

    suspend fun recordAccount(label: String) {
        if (label.isBlank()) return
        context.lumoraPrefs.edit { prefs ->
            val current = prefs[knownAccountsKey].orEmpty()
                .split("|")
                .filter { it.isNotBlank() }
                .toMutableList()
            if (!current.contains(label)) {
                current.add(0, label)
            }
            prefs[knownAccountsKey] = current.take(5).joinToString("|")
        }
    }
}
