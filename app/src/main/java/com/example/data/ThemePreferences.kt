package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.banglaTokPrefs by preferencesDataStore(name = "banglatok_v4_prefs")

enum class AppAccentTheme(
    val id: String,
    val labelEn: String,
    val labelBn: String,
    val isDarkDefault: Boolean = true,
) {
    MIDNIGHT_NEON("MIDNIGHT_NEON", "Midnight Neon", "মিডনাইট নিওন", true),
    AMOLED_BLACK("AMOLED_BLACK", "AMOLED Pure Black", "অ্যামোলেড পিওর ব্ল্যাক", true),
    ROYAL_EMERALD("ROYAL_EMERALD", "Royal Emerald", "রয়্যাল এমারেল্ড", true),
    ROSE_GOLD("ROSE_GOLD", "Rose Gold", "রোজ গোল্ড", true),
    CLEAN_DAYLIGHT("CLEAN_DAYLIGHT", "Clean Daylight", "ক্লিন ডে-লাইট", false);

    companion object {
        fun fromId(raw: String?): AppAccentTheme =
            entries.firstOrNull { it.id.equals(raw, ignoreCase = true) } ?: MIDNIGHT_NEON
    }
}

data class UserAppPreferences(
    val accentTheme: AppAccentTheme = AppAccentTheme.MIDNIGHT_NEON,
    val isBangla: Boolean = false,
    val cleanModeDefault: Boolean = false,
    val hapticsEnabled: Boolean = true,
)

class ThemePreferences(private val context: Context) {
    private val keyAccentTheme = stringPreferencesKey("accent_theme")
    private val keyIsBangla = booleanPreferencesKey("is_bangla")
    private val keyCleanMode = booleanPreferencesKey("clean_mode_default")
    private val keyHaptics = booleanPreferencesKey("haptics_enabled")

    val preferencesFlow: Flow<UserAppPreferences> = context.banglaTokPrefs.data.map { prefs ->
        UserAppPreferences(
            accentTheme = AppAccentTheme.fromId(prefs[keyAccentTheme]),
            isBangla = prefs[keyIsBangla] ?: false,
            cleanModeDefault = prefs[keyCleanMode] ?: false,
            hapticsEnabled = prefs[keyHaptics] ?: true,
        )
    }

    suspend fun setAccentTheme(theme: AppAccentTheme) {
        context.banglaTokPrefs.edit { it[keyAccentTheme] = theme.id }
    }

    suspend fun setLanguageBangla(isBangla: Boolean) {
        context.banglaTokPrefs.edit { it[keyIsBangla] = isBangla }
    }

    suspend fun setCleanModeDefault(enabled: Boolean) {
        context.banglaTokPrefs.edit { it[keyCleanMode] = enabled }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.banglaTokPrefs.edit { it[keyHaptics] = enabled }
    }
}
