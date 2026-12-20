package org.umn.servis_in_project.viewmodel.Auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import org.umn.servis_in_project.data.UserSessionStore
import org.umn.servis_in_project.data.repository.AuthRepository

class WorkerLoginViewModel(
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {
    var uiState by mutableStateOf(WorkerLoginUiState())
        private set

    fun onIdentifierChanged(value: String) {
        uiState = uiState.copy(
            identifier = value,
            errorMessage = null
        )
    }

    fun onPasswordChanged(value: String) {
        uiState = uiState.copy(
            password = value,
            errorMessage = null
        )
    }

    fun login(
        onBeforeSignIn: () -> Unit = {},
        onVerificationFinished: (authenticated: Boolean) -> Unit = {},
        onSuccess: () -> Unit = {}
    ) {
        if (uiState.isLoading) return

        val email = uiState.identifier.trim()
        val password = uiState.password

        when {
            email.isEmpty() -> {
                uiState = uiState.copy(errorMessage = "Email worker wajib diisi")
                return
            }

            password.isEmpty() -> {
                uiState = uiState.copy(errorMessage = "Password wajib diisi")
                return
            }
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            onBeforeSignIn()

            val signInResult = authRepository.signIn(email = email, password = password)
            signInResult.fold(
                onSuccess = { profile ->
                    if (!profile.userRole.equals("worker", ignoreCase = true)) {
                        authRepository.signOut()
                        UserSessionStore.clear()
                        onVerificationFinished(false)
                        uiState = uiState.copy(
                            isLoading = false,
                            errorMessage = "Akun ini bukan akun worker"
                        )
                        return@launch
                    }

                    onVerificationFinished(true)
                    uiState = uiState.copy(isLoading = false)
                    onSuccess()
                },
                onFailure = { throwable ->
                    onVerificationFinished(false)
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = throwable.message ?: "Email atau password salah"
                    )
                }
            )
        }
    }

    companion object {
        fun factory(
            authRepository: AuthRepository = AuthRepository()
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                WorkerLoginViewModel(authRepository) as T
        }
    }
}