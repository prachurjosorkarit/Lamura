package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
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
    private val onboardedUidsKey = stringPreferencesKey("onboarded_uids")
    private val videoQualityKey = stringPreferencesKey("video_quality")
    private val loginHistoryKey = stringPreferencesKey("login_history")
    private val autoCheckUpdatesKey = booleanPreferencesKey("auto_check_updates")
    private val backgroundAlertsEnabledKey = booleanPreferencesKey("background_alerts_enabled")
    private val autoScrollVideosKey = booleanPreferencesKey("auto_scroll_videos")

    val themeMode: Flow<ThemeMode> = context.lumoraPrefs.data.map { prefs ->
        val raw = prefs[themeModeKey] ?: ThemeMode.DARK.name
        ThemeMode.entries.firstOrNull { it.name == raw } ?: ThemeMode.DARK
    }

    val knownAccounts: Flow<List<String>> = context.lumoraPrefs.data.map { prefs ->
        val raw = prefs[knownAccountsKey].orEmpty()
        if (raw.isBlank()) emptyList() else raw.split("|").filter { it.isNotBlank() }
    }

    val onboardedUids: Flow<Set<String>> = context.lumoraPrefs.data.map { prefs ->
        val raw = prefs[onboardedUidsKey].orEmpty()
        if (raw.isBlank()) emptySet() else raw.split("|").filter { it.isNotBlank() }.toSet()
    }

    val cloudSqlApiUrl: Flow<String> = context.lumoraPrefs.data.map { prefs ->
        prefs[cloudSqlApiUrlKey].orEmpty()
    }

    val videoQuality: Flow<String> = context.lumoraPrefs.data.map { prefs ->
        prefs[videoQualityKey]?.ifBlank { "Auto" } ?: "Auto"
    }

    val loginHistory: Flow<List<String>> = context.lumoraPrefs.data.map { prefs ->
        val raw = prefs[loginHistoryKey].orEmpty()
        if (raw.isBlank()) emptyList() else raw.split("|").filter { it.isNotBlank() }
    }

    val autoCheckUpdates: Flow<Boolean> = context.lumoraPrefs.data.map { prefs ->
        prefs[autoCheckUpdatesKey] ?: true
    }

    val backgroundAlertsEnabled: Flow<Boolean> = context.lumoraPrefs.data.map { prefs ->
        prefs[backgroundAlertsEnabledKey] ?: true
    }

    val autoScrollVideos: Flow<Boolean> = context.lumoraPrefs.data.map { prefs ->
        prefs[autoScrollVideosKey] ?: false
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.lumoraPrefs.edit { prefs ->
            prefs[themeModeKey] = mode.name
        }
    }

    suspend fun setVideoQuality(quality: String) {
        context.lumoraPrefs.edit { prefs ->
            prefs[videoQualityKey] = quality.trim().ifBlank { "Auto" }
        }
    }

    suspend fun setAutoCheckUpdates(enabled: Boolean) {
        context.lumoraPrefs.edit { prefs ->
            prefs[autoCheckUpdatesKey] = enabled
        }
    }

    suspend fun setBackgroundAlertsEnabled(enabled: Boolean) {
        context.lumoraPrefs.edit { prefs ->
            prefs[backgroundAlertsEnabledKey] = enabled
        }
    }

    suspend fun setAutoScrollVideos(enabled: Boolean) {
        context.lumoraPrefs.edit { prefs ->
            prefs[autoScrollVideosKey] = enabled
        }
    }

    suspend fun recordLoginSession(entry: String) {
        if (entry.isBlank()) return
        context.lumoraPrefs.edit { prefs ->
            val current = prefs[loginHistoryKey].orEmpty()
                .split("|")
                .filter { it.isNotBlank() }
                .toMutableList()
            current.add(0, entry.trim().take(120))
            prefs[loginHistoryKey] = current.distinct().take(15).joinToString("|")
        }
    }

    suspend fun setCloudSqlApiUrl(url: String) {
        context.lumoraPrefs.edit { prefs ->
            prefs[cloudSqlApiUrlKey] = url.trim()
        }
    }

    suspend fun markOnboarded(uid: String) {
        if (uid.isBlank()) return
        context.lumoraPrefs.edit { prefs ->
            val current = prefs[onboardedUidsKey].orEmpty()
                .split("|")
                .filter { it.isNotBlank() }
                .toMutableSet()
            if (current.add(uid)) {
                prefs[onboardedUidsKey] = current.take(10).joinToString("|")
            }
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
