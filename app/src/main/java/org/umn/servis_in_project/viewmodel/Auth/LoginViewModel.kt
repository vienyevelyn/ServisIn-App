package org.umn.servis_in_project.viewmodel.Auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import org.umn.servis_in_project.data.repository.AuthRepository

class LoginViewModel(
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {
    var uiState by mutableStateOf(LoginUiState())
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

    fun login(onSuccess: () -> Unit = {}) {
        if (uiState.isLoading) return

        val email = uiState.identifier.trim()
        val password = uiState.password

        when {
            email.isEmpty() -> {
                uiState = uiState.copy(errorMessage = "Email wajib diisi")
                return
            }

            password.isEmpty() -> {
                uiState = uiState.copy(errorMessage = "Password wajib diisi")
                return
            }
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            authRepository.signIn(email = email, password = password)
                .onSuccess {
                    uiState = uiState.copy(isLoading = false)
                    onSuccess()
                }
                .onFailure { throwable ->
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = throwable.message ?: "Email atau password salah"
                    )
                }
        }
    }

    companion object {
        fun factory(
            authRepository: AuthRepository = AuthRepository()
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                LoginViewModel(authRepository) as T
        }
    }
}