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

class LoginViewModel(
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    var identifier by mutableStateOf("")
        private set

    var password by mutableStateOf("")
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun onIdentifierChanged(value: String) {
        identifier = value
        if (errorMessage != null) errorMessage = null
    }

    fun onPasswordChanged(value: String) {
        password = value
        if (errorMessage != null) errorMessage = null
    }

    fun login(onSuccess: () -> Unit) {
        val trimmedEmail = identifier.trim()
        if (trimmedEmail.isBlank() || password.isBlank()) {
            errorMessage = "Email dan password wajib diisi."
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
            errorMessage = "Format email tidak valid."
            return
        }
        if (isLoading) return

        viewModelScope.launch {
            isLoading = true
            errorMessage = null

            authRepository.signIn(email = trimmedEmail, password = password)
                .onSuccess {
                    isLoading = false
                    onSuccess()
                }
                .onFailure { throwable ->
                    isLoading = false
                    errorMessage = AuthErrorMapper.toLoginMessage(throwable)
                }
        }
    }
}