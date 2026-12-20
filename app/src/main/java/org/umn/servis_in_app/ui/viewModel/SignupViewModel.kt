package org.umn.servis_in_app.ui.viewModel

import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import org.umn.servis_in_app.data.repository.AuthRepository
import org.umn.servis_in_app.ui.screens.auth.AuthErrorMapper

class SignupViewModel(
    private val authRepository: AuthRepository = AuthRepository(),
    private val role: String = "user"
) : ViewModel() {

    var username by mutableStateOf("")
        private set

    var email by mutableStateOf("")
        private set

    var phone by mutableStateOf("")
        private set

    var password by mutableStateOf("")
        private set

    var confirmPassword by mutableStateOf("")
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun onUsernameChanged(value: String) {
        username = value
        if (errorMessage != null) errorMessage = null
    }

    fun onEmailChanged(value: String) {
        email = value
        if (errorMessage != null) errorMessage = null
    }

    fun onPhoneChanged(value: String) {
        phone = value
        if (errorMessage != null) errorMessage = null
    }

    fun onPasswordChanged(value: String) {
        password = value
        if (errorMessage != null) errorMessage = null
    }

    fun onConfirmPasswordChanged(value: String) {
        confirmPassword = value
        if (errorMessage != null) errorMessage = null
    }

    fun signup(onSuccess: () -> Unit) {
        val trimmedName = username.trim()
        val trimmedEmail = email.trim()
        val trimmedPhone = phone.trim()

        when {
            trimmedName.isBlank() ||
                    trimmedEmail.isBlank() ||
                    trimmedPhone.isBlank() ||
                    password.isBlank() ||
                    confirmPassword.isBlank() -> {
                errorMessage = "Semua field wajib diisi."
                return
            }
            !Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches() -> {
                errorMessage = "Format email tidak valid."
                return
            }
            trimmedPhone.length < 8 -> {
                errorMessage = "Nomor HP tidak valid."
                return
            }
            password.length < 6 -> {
                errorMessage = "Password minimal 6 karakter."
                return
            }
            password != confirmPassword -> {
                errorMessage = "Password dan konfirmasi password tidak sama."
                return
            }
        }
        if (isLoading) return

        viewModelScope.launch {
            isLoading = true
            errorMessage = null

            authRepository.signUp(
                email = trimmedEmail,
                password = password,
                name = trimmedName,
                phone = trimmedPhone,
                role = role
            )
                .onSuccess {
                    isLoading = false
                    onSuccess()
                }
                .onFailure { throwable ->
                    isLoading = false
                    errorMessage = AuthErrorMapper.toSignupMessage(throwable)
                }
        }
    }
}