package org.umn.servis_in_project.viewmodel.Auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import org.umn.servis_in_project.data.repository.AuthRepository

class SignupViewModel(
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {
    var uiState by mutableStateOf(SignupUiState())
        private set

    fun onUsernameChanged(value: String) {
        uiState = uiState.copy(username = value, errorMessage = null)
    }

    fun onEmailChanged(value: String) {
        uiState = uiState.copy(email = value, errorMessage = null)
    }

    fun onPhoneChanged(value: String) {
        uiState = uiState.copy(phone = value, errorMessage = null)
    }

    fun onPasswordChanged(value: String) {
        uiState = uiState.copy(password = value, errorMessage = null)
    }

    fun onConfirmPasswordChanged(value: String) {
        uiState = uiState.copy(confirmPassword = value, errorMessage = null)
    }

    fun signup(onSuccess: () -> Unit) {
        if (uiState.isLoading) return

        val name = uiState.username.trim()
        val email = uiState.email.trim()
        val phone = uiState.phone.trim()
        val password = uiState.password
        val confirmPassword = uiState.confirmPassword

        when {
            name.isEmpty() -> {
                uiState = uiState.copy(errorMessage = "Username wajib diisi")
                return
            }

            email.isEmpty() -> {
                uiState = uiState.copy(errorMessage = "Email wajib diisi")
                return
            }

            phone.isEmpty() -> {
                uiState = uiState.copy(errorMessage = "Nomor HP wajib diisi")
                return
            }

            password.isEmpty() -> {
                uiState = uiState.copy(errorMessage = "Password wajib diisi")
                return
            }

            password.length < 6 -> {
                uiState = uiState.copy(errorMessage = "Password minimal 6 karakter")
                return
            }

            confirmPassword != password -> {
                uiState = uiState.copy(errorMessage = "Konfirmasi password tidak cocok")
                return
            }
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)

            authRepository.signUp(
                email = email,
                password = password,
                name = name,
                phone = phone
            )
                .onSuccess {
                    uiState = uiState.copy(isLoading = false)
                    onSuccess()
                }
                .onFailure { throwable ->
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = throwable.message ?: "Gagal mendaftar"
                    )
                }
        }
    }

    companion object {
        fun factory(
            authRepository: AuthRepository = AuthRepository()
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return SignupViewModel(authRepository) as T
            }
        }
    }
}