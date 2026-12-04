package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.garagePrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "garageos_preferences"
)

data class AppPreferences(
    val activeUserId: Long = 1L,
    val pinLockEnabled: Boolean = true,
    val lastBackupTimestamp: Long = 0L,
    val backupPassphraseHint: String = "",
    val showQuickPinHint: Boolean = true
)

class AppPreferencesRepository(private val context: Context) {

    private object Keys {
        val ACTIVE_USER_ID = longPreferencesKey("active_user_id")
        val PIN_LOCK_ENABLED = booleanPreferencesKey("pin_lock_enabled")
        val LAST_BACKUP_TIMESTAMP = longPreferencesKey("last_backup_timestamp")
        val BACKUP_PASSPHRASE_HINT = stringPreferencesKey("backup_passphrase_hint")
        val SHOW_QUICK_PIN_HINT = booleanPreferencesKey("show_quick_pin_hint")
    }

    val preferencesFlow: Flow<AppPreferences> = context.garagePrefsDataStore.data.map { prefs ->
        AppPreferences(
            activeUserId = prefs[Keys.ACTIVE_USER_ID] ?: 1L,
            pinLockEnabled = prefs[Keys.PIN_LOCK_ENABLED] ?: true,
            lastBackupTimestamp = prefs[Keys.LAST_BACKUP_TIMESTAMP] ?: 0L,
            backupPassphraseHint = prefs[Keys.BACKUP_PASSPHRASE_HINT] ?: "",
            showQuickPinHint = prefs[Keys.SHOW_QUICK_PIN_HINT] ?: true
        )
    }

    suspend fun setActiveUserId(userId: Long) {
        context.garagePrefsDataStore.edit { it[Keys.ACTIVE_USER_ID] = userId }
    }

    suspend fun setPinLockEnabled(enabled: Boolean) {
        context.garagePrefsDataStore.edit { it[Keys.PIN_LOCK_ENABLED] = enabled }
    }

    suspend fun setLastBackupTimestamp(millis: Long) {
        context.garagePrefsDataStore.edit { it[Keys.LAST_BACKUP_TIMESTAMP] = millis }
    }

    suspend fun setShowQuickPinHint(show: Boolean) {
        context.garagePrefsDataStore.edit { it[Keys.SHOW_QUICK_PIN_HINT] = show }
    }
}
