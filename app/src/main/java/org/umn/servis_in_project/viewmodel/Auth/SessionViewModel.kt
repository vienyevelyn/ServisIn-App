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
import org.umn.servis_in_project.data.remote.dto.UserProfileDto
import org.umn.servis_in_project.data.repository.AuthRepository

sealed interface AuthSessionState {
    data object Loading : AuthSessionState
    data object Unauthenticated : AuthSessionState
    data class Authenticated(val profile: UserProfileDto) : AuthSessionState
}

class SessionViewModel(
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _sessionState = MutableStateFlow<AuthSessionState>(AuthSessionState.Loading)
    val sessionState: StateFlow<AuthSessionState> = _sessionState.asStateFlow()

    private val _isWorkerMode = MutableStateFlow(false)
    val isWorkerMode: StateFlow<Boolean> = _isWorkerMode.asStateFlow()

    private var profileJob: Job? = null

    init {
        observeSession()
    }

    private fun observeSession() {
        viewModelScope.launch {
            combine(
                authRepository.sessionStatus,
                authRepository.isStoreHydrated
            ) { status, isHydrated -> status to isHydrated }
                .collect { (status, isHydrated) ->
                    if (!isHydrated) {
                        _sessionState.value = AuthSessionState.Loading
                        return@collect
                    }

                    when (status) {
                        is SessionStatus.LoadingFromStorage -> {
                            _sessionState.value = AuthSessionState.Loading
                        }

                        is SessionStatus.Authenticated -> {
                            refreshProfile(forceRefresh = false)
                        }

                        is SessionStatus.NotAuthenticated -> {
                            profileJob?.cancel()
                            authRepository.clearCachedProfile()
                            _sessionState.value = AuthSessionState.Unauthenticated
                        }

                        is SessionStatus.NetworkError -> {
                            val cached = authRepository.currentUserProfile.value
                            _sessionState.value = if (cached != null) {
                                AuthSessionState.Authenticated(cached)
                            } else {
                                AuthSessionState.Unauthenticated
                            }
                        }
                    }
                }
        }
    }

    fun enterWorkerMode() {
        _isWorkerMode.value = true
    }

    fun exitWorkerMode() {
        _isWorkerMode.value = false
        viewModelScope.launch {
            authRepository.signOut()
        }
    }

    fun refreshProfile(forceRefresh: Boolean = true) {
        profileJob?.cancel()
        profileJob = viewModelScope.launch {
            authRepository.currentUserProfile.value?.let { cached ->
                _sessionState.value = AuthSessionState.Authenticated(cached)
            }

            authRepository.getCurrentUserProfile(forceRefresh = forceRefresh)
                .onSuccess { profile ->
                    _sessionState.value = AuthSessionState.Authenticated(profile)
                }
                .onFailure {
                    val fallback = authRepository.currentUserProfile.value
                    _sessionState.value = if (fallback != null) {
                        AuthSessionState.Authenticated(fallback)
                    } else {
                        AuthSessionState.Unauthenticated
                    }
                }
        }
    }

    fun signOut() {
        _isWorkerMode.value = false
        viewModelScope.launch {
            authRepository.signOut()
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