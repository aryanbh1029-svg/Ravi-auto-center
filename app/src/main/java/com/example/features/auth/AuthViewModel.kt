package com.example.features.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.core.util.AuthConfig
import com.example.data.local.entity.UserEntity
import com.example.data.local.entity.WorkshopSettingsEntity
import com.example.data.preferences.AppPreferencesRepository
import com.example.data.repository.GarageRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class AuthUiState(
    val isSplashDone: Boolean = false,
    val isUnlocked: Boolean = false,
    val pinLockEnabled: Boolean = true,
    val users: List<UserEntity> = emptyList(),
    val activeUser: UserEntity? = null,
    val settings: WorkshopSettingsEntity = WorkshopSettingsEntity(),
    val emailInput: String = "",
    val passwordInput: String = "",
    val authError: String? = null,
    val isAuthenticating: Boolean = false,
    val lockoutSecondsRemaining: Int = 0
)

class AuthViewModel(
    private val repository: GarageRepository,
    private val preferences: AppPreferencesRepository
) : ViewModel() {

    private val _splashDone = MutableStateFlow(false)
    private val _unlocked = MutableStateFlow(false)
    private val _emailInput = MutableStateFlow("")
    private val _passwordInput = MutableStateFlow("")
    private val _authError = MutableStateFlow<String?>(null)
    private val _isAuthenticating = MutableStateFlow(false)
    private val _lockoutSeconds = MutableStateFlow(0)

    private var consecutiveFailures = 0
    private var lockoutJob: Job? = null

    private val credentialsFlow = combine(
        _emailInput,
        _passwordInput,
        _authError,
        _isAuthenticating,
        _lockoutSeconds
    ) { email, password, error, loading, lockout ->
        CredentialState(email, password, error, loading, lockout)
    }

    private val sessionFlow = combine(
        _splashDone,
        _unlocked,
        credentialsFlow
    ) { splashDone, unlocked, creds ->
        LocalAuthState(splashDone, unlocked, creds)
    }

    val uiState: StateFlow<AuthUiState> = combine(
        sessionFlow,
        repository.observeUsers(),
        repository.observeSettings(),
        preferences.preferencesFlow
    ) { local, users, settings, prefs ->
        val activeUser = users.find { it.id == prefs.activeUserId } ?: users.firstOrNull()
        val effectiveUnlocked = local.unlocked || !prefs.pinLockEnabled
        AuthUiState(
            isSplashDone = local.splashDone,
            isUnlocked = effectiveUnlocked,
            pinLockEnabled = prefs.pinLockEnabled,
            users = users,
            activeUser = activeUser,
            settings = settings,
            emailInput = local.creds.emailInput,
            passwordInput = local.creds.passwordInput,
            authError = local.creds.authError,
            isAuthenticating = local.creds.isAuthenticating,
            lockoutSecondsRemaining = local.creds.lockoutSecondsRemaining
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AuthUiState()
    )

    init {
        viewModelScope.launch {
            runCatching { repository.ensureSeeded() }
            runCatching {
                val prefs = preferences.preferencesFlow.first()
                if (!prefs.pinLockEnabled) {
                    _unlocked.value = true
                }
            }
            delay(1150L)
            _splashDone.value = true
        }
    }

    fun updateEmail(value: String) {
        _emailInput.value = value
        if (_authError.value != null) _authError.value = null
    }

    fun updatePassword(value: String) {
        _passwordInput.value = value
        if (_authError.value != null) _authError.value = null
    }

    fun submitLogin() {
        if (_isAuthenticating.value || _lockoutSeconds.value > 0) return

        val email = _emailInput.value.trim()
        val password = _passwordInput.value

        if (email.isBlank()) {
            _authError.value = "Please enter your authorized Gmail address."
            return
        }
        if (password.isBlank()) {
            _authError.value = "Please enter your password."
            return
        }

        viewModelScope.launch {
            _isAuthenticating.value = true
            _authError.value = null
            try {
                if (!AuthConfig.isAuthorizedEmail(email)) {
                    recordFailure("Access denied. Only the authorized Gmail account can sign in.")
                    return@launch
                }

                val verifiedUser = withContext(Dispatchers.Default) {
                    repository.verifyCredentials(email, password)
                }
                if (verifiedUser != null) {
                    consecutiveFailures = 0
                    preferences.setActiveUserId(verifiedUser.id)
                    _passwordInput.value = ""
                    _authError.value = null
                    _unlocked.value = true
                } else {
                    recordFailure(null)
                }
            } finally {
                _isAuthenticating.value = false
            }
        }
    }

    private fun recordFailure(customMessage: String?) {
        consecutiveFailures++
        _passwordInput.value = ""
        if (consecutiveFailures >= MAX_FAILED_ATTEMPTS) {
            startLockoutCountdown()
        } else {
            val remaining = MAX_FAILED_ATTEMPTS - consecutiveFailures
            _authError.value = customMessage
                ?: "Incorrect password. $remaining attempt${if (remaining == 1) "" else "s"} remaining."
        }
    }

    private fun startLockoutCountdown() {
        lockoutJob?.cancel()
        lockoutJob = viewModelScope.launch {
            for (sec in LOCKOUT_DURATION_SECONDS downTo 1) {
                _lockoutSeconds.value = sec
                _authError.value = "Too many failed attempts. Please wait ${sec}s before trying again."
                delay(1000L)
            }
            _lockoutSeconds.value = 0
            consecutiveFailures = 0
            _authError.value = null
        }
    }

    fun lockApp() {
        viewModelScope.launch {
            preferences.setPinLockEnabled(true)
            _passwordInput.value = ""
            _authError.value = null
            _unlocked.value = false
        }
    }

    private data class CredentialState(
        val emailInput: String,
        val passwordInput: String,
        val authError: String?,
        val isAuthenticating: Boolean,
        val lockoutSecondsRemaining: Int
    )

    private data class LocalAuthState(
        val splashDone: Boolean,
        val unlocked: Boolean,
        val creds: CredentialState
    )

    companion object {
        private const val MAX_FAILED_ATTEMPTS = 5
        private const val LOCKOUT_DURATION_SECONDS = 30

        fun factory(
            repository: GarageRepository,
            preferences: AppPreferencesRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return AuthViewModel(repository, preferences) as T
            }
        }
    }
}
