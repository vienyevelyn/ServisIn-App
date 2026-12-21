package org.umn.servis_in_project.viewmodel.Auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import io.github.jan.supabase.gotrue.SessionStatus
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import org.umn.servis_in_project.data.UserSessionStore
import org.umn.servis_in_project.data.remote.dto.UserProfileDto
import org.umn.servis_in_project.data.repository.AuthRepository

sealed interface AuthSessionState {
    data object Loading : AuthSessionState
    data object Unauthenticated : AuthSessionState
    data class Authenticated(
        val profile: UserProfileDto,
        val hasLocation: Boolean? = null
    ) : AuthSessionState
}

class SessionViewModel(
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _sessionState = MutableStateFlow<AuthSessionState>(AuthSessionState.Loading)
    val sessionState: StateFlow<AuthSessionState> = _sessionState.asStateFlow()

    private val _isWorkerMode = MutableStateFlow(false)
    val isWorkerMode: StateFlow<Boolean> = _isWorkerMode.asStateFlow()

    private val _requiresLocationSetup = MutableStateFlow(false)
    val requiresLocationSetup: StateFlow<Boolean> = _requiresLocationSetup.asStateFlow()

    private val _sessionStartedAtHome = MutableStateFlow(false)
    val sessionStartedAtHome: StateFlow<Boolean> = _sessionStartedAtHome.asStateFlow()

    private val _isVerifyingWorkerLogin = MutableStateFlow(false)

    private var profileJob: Job? = null

    init {
        observeSession()
    }

    private fun observeSession() {
        viewModelScope.launch {
            combine(
                authRepository.sessionStatus,
                authRepository.isStoreHydrated,
                _isVerifyingWorkerLogin
            ) { status, isHydrated, isVerifyingWorker ->
                Triple(status, isHydrated, isVerifyingWorker)
            }.collect { (status, isHydrated, isVerifyingWorker) ->
                if (!isHydrated) {
                    _sessionStartedAtHome.value = false
                    _sessionState.value = AuthSessionState.Loading
                    return@collect
                }

                when (status) {
                    is SessionStatus.LoadingFromStorage -> {
                        _sessionStartedAtHome.value = false
                        _sessionState.value = AuthSessionState.Loading
                    }

                    is SessionStatus.Authenticated -> {
                        if (isVerifyingWorker) {
                            _sessionState.value = AuthSessionState.Loading
                            return@collect
                        }
                        refreshProfile(forceRefresh = false)
                    }

                    is SessionStatus.NotAuthenticated -> {
                        profileJob?.cancel()
                        _requiresLocationSetup.value = false
                        _sessionStartedAtHome.value = false
                        _isWorkerMode.value = false
                        authRepository.clearCachedProfile()
                        UserSessionStore.clear()
                        _sessionState.value = AuthSessionState.Unauthenticated
                    }

                    is SessionStatus.NetworkError -> {
                        if (isVerifyingWorker) {
                            _sessionState.value = AuthSessionState.Unauthenticated
                            return@collect
                        }
                        val cached = authRepository.currentUserProfile.value ?: UserSessionStore.profile.value
                        if (cached != null) {
                            val currentHasLocation =
                                (_sessionState.value as? AuthSessionState.Authenticated)?.hasLocation
                                    ?: UserSessionStore.hasSavedLocation.value
                            _sessionState.value = AuthSessionState.Authenticated(
                                profile = cached,
                                hasLocation = currentHasLocation
                            )
                        } else {
                            _sessionStartedAtHome.value = false
                            _sessionState.value = AuthSessionState.Unauthenticated
                        }
                    }
                }
            }
        }
    }

    fun beginWorkerLoginVerification() {
        profileJob?.cancel()
        _isWorkerMode.value = false
        _isVerifyingWorkerLogin.value = true
        _sessionState.value = AuthSessionState.Loading
    }

    fun endWorkerLoginVerification(authenticated: Boolean = false) {
        _isVerifyingWorkerLogin.value = false
        if (!authenticated) {
            _isWorkerMode.value = false
            _sessionState.value = AuthSessionState.Unauthenticated
        }
    }

    fun markHomeSessionStarted() {
        _sessionStartedAtHome.value = true
    }

    fun resetHomeSession() {
        _sessionStartedAtHome.value = false
    }

    fun markLocationSetupRequired() {
        _requiresLocationSetup.value = true
        _sessionStartedAtHome.value = false
    }

    fun clearLocationSetupRequired() {
        _requiresLocationSetup.value = false
        UserSessionStore.updateLocationCache(hasLocation = true)
        val current = _sessionState.value
        if (current is AuthSessionState.Authenticated) {
            _sessionState.value = current.copy(hasLocation = true)
        }
    }

    fun enterWorkerMode() {
        _isWorkerMode.value = true
    }

    fun exitWorkerMode() {
        _isWorkerMode.value = false
        _isVerifyingWorkerLogin.value = false
        _sessionStartedAtHome.value = false
        viewModelScope.launch {
            authRepository.signOut()
            UserSessionStore.clear()
            _sessionState.value = AuthSessionState.Unauthenticated
        }
    }

    fun refreshProfile(forceRefresh: Boolean = true) {
        profileJob?.cancel()
        profileJob = viewModelScope.launch {
            val currentState = _sessionState.value
            val previousHasLocation =
                (currentState as? AuthSessionState.Authenticated)?.hasLocation
                    ?: UserSessionStore.hasSavedLocation.value

            val cachedProfile = authRepository.currentUserProfile.value ?: UserSessionStore.profile.value
            if (cachedProfile != null && previousHasLocation != null && !_requiresLocationSetup.value) {
                _sessionState.value = AuthSessionState.Authenticated(
                    profile = cachedProfile,
                    hasLocation = previousHasLocation
                )
            } else if (currentState !is AuthSessionState.Authenticated || previousHasLocation == null) {
                _sessionState.value = AuthSessionState.Loading
            }

            authRepository.getCurrentUserProfile(forceRefresh = forceRefresh)
                .onSuccess { profile ->
                    UserSessionStore.update(profile)

                    val locationResult = authRepository.getCurrentUserLocation()
                    val resolvedHasLocation = when {
                        _requiresLocationSetup.value -> false
                        locationResult.isSuccess -> {
                            val loc = locationResult.getOrNull()
                            val exists = loc != null
                            UserSessionStore.updateLocationCache(
                                hasLocation = exists,
                                locationName = loc?.name
                            )
                            exists
                        }
                        previousHasLocation != null -> previousHasLocation
                        else -> false
                    }

                    _sessionState.value = AuthSessionState.Authenticated(
                        profile = profile,
                        hasLocation = resolvedHasLocation
                    )
                }
                .onFailure {
                    val fallback = authRepository.currentUserProfile.value ?: UserSessionStore.profile.value
                    if (fallback != null) {
                        val fallbackLocation = if (_requiresLocationSetup.value) {
                            false
                        } else {
                            previousHasLocation ?: UserSessionStore.hasSavedLocation.value ?: false
                        }
                        _sessionState.value = AuthSessionState.Authenticated(
                            profile = fallback,
                            hasLocation = fallbackLocation
                        )
                    } else if (authRepository.currentUserIdOrNull() == null) {
                        _sessionStartedAtHome.value = false
                        _sessionState.value = AuthSessionState.Unauthenticated
                    }
                }
        }
    }

    fun signOut() {
        _isWorkerMode.value = false
        _isVerifyingWorkerLogin.value = false
        _requiresLocationSetup.value = false
        _sessionStartedAtHome.value = false
        viewModelScope.launch {
            authRepository.signOut()
            UserSessionStore.clear()
            _sessionState.value = AuthSessionState.Unauthenticated
        }
    }

    companion object {
        fun factory(
            authRepository: AuthRepository = AuthRepository()
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                SessionViewModel(authRepository) as T
        }
    }
}