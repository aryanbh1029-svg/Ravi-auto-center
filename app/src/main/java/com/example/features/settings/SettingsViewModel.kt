package com.example.features.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.InventoryTransactionEntity
import com.example.data.local.entity.UserEntity
import com.example.data.local.entity.WorkshopSettingsEntity
import com.example.data.preferences.AppPreferences
import com.example.data.preferences.AppPreferencesRepository
import com.example.data.repository.GarageRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class SettingsUiState(
    val settings: WorkshopSettingsEntity = WorkshopSettingsEntity(),
    val users: List<UserEntity> = emptyList(),
    val preferences: AppPreferences = AppPreferences(),
    val recentAuditLogs: List<InventoryTransactionEntity> = emptyList()
)

class SettingsViewModel(
    private val repository: GarageRepository,
    private val preferences: AppPreferencesRepository
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = combine(
        repository.observeSettings(),
        repository.observeUsers(),
        preferences.preferencesFlow,
        repository.observeRecentInventoryTransactions(25)
    ) { settings, users, prefs, logs ->
        SettingsUiState(
            settings = settings,
            users = users,
            preferences = prefs,
            recentAuditLogs = logs
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SettingsUiState()
    )

    fun saveWorkshopProfile(updated: WorkshopSettingsEntity, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.updateSettings(updated)
            onDone()
        }
    }

    fun updateUser(
        userId: Long,
        newName: String,
        currentPassword: String?,
        newPassword: String?,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.Default) {
                repository.updateUserProfile(
                    userId = userId,
                    newName = newName,
                    currentPassword = currentPassword,
                    newPassword = newPassword
                )
            }
            onResult(result)
        }
    }

    fun togglePinLock(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setPinLockEnabled(enabled)
        }
    }

    suspend fun generateBackupJson(): String {
        val json = repository.exportBackupJson()
        preferences.setLastBackupTimestamp(System.currentTimeMillis())
        return json
    }

    suspend fun restoreBackupJson(json: String): Result<String> {
        return repository.restoreFromBackupJson(json)
    }

    companion object {
        fun factory(
            repository: GarageRepository,
            preferences: AppPreferencesRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return SettingsViewModel(repository, preferences) as T
            }
        }
    }
}
