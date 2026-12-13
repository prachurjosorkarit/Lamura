package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.messengerPrefs by preferencesDataStore(name = "ps_messenger_v5_prefs")

enum class MessengerAppTheme(
    val id: String,
    val labelEn: String,
    val labelBn: String,
    val isDark: Boolean,
) {
    MESSENGER_DARK("MESSENGER_DARK", "Messenger Dark", "মেসেঞ্জার ডার্ক", true),
    AMOLED_BLACK("AMOLED_BLACK", "AMOLED Pure Black", "অ্যামোলেড পিওর ব্ল্যাক", true),
    MESSENGER_LIGHT("MESSENGER_LIGHT", "Messenger Light", "মেসেঞ্জার লাইট", false),
    MIDNIGHT_VIOLET("MIDNIGHT_VIOLET", "Gradient Violet", "গ্র্যাডিয়েন্ট ভায়োলেট", true),
    EMERALD_CHAT("EMERALD_CHAT", "Emerald Dark", "এমারেল্ড ডার্ক", true);

    companion object {
        fun fromId(raw: String?): MessengerAppTheme =
            entries.firstOrNull { it.id.equals(raw, ignoreCase = true) } ?: MESSENGER_DARK
    }
}

data class MessengerPreferences(
    val appTheme: MessengerAppTheme = MessengerAppTheme.MESSENGER_DARK,
    val isBangla: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val showActiveStatus: Boolean = true,
)

class ThemePreferences(private val context: Context) {
    private val keyAppTheme = stringPreferencesKey("messenger_app_theme")
    private val keyIsBangla = booleanPreferencesKey("messenger_is_bangla")
    private val keyHaptics = booleanPreferencesKey("messenger_haptics")
    private val keyActiveStatus = booleanPreferencesKey("messenger_active_status")

    val preferencesFlow: Flow<MessengerPreferences> = context.messengerPrefs.data.map { prefs ->
        MessengerPreferences(
            appTheme = MessengerAppTheme.fromId(prefs[keyAppTheme]),
            isBangla = prefs[keyIsBangla] ?: false,
            hapticsEnabled = prefs[keyHaptics] ?: true,
            showActiveStatus = prefs[keyActiveStatus] ?: true,
        )
    }

    suspend fun setAppTheme(theme: MessengerAppTheme) {
        context.messengerPrefs.edit { it[keyAppTheme] = theme.id }
    }

    suspend fun setLanguageBangla(isBangla: Boolean) {
        context.messengerPrefs.edit { it[keyIsBangla] = isBangla }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.messengerPrefs.edit { it[keyHaptics] = enabled }
    }

    suspend fun setShowActiveStatus(enabled: Boolean) {
        context.messengerPrefs.edit { it[keyActiveStatus] = enabled }
    }
}
