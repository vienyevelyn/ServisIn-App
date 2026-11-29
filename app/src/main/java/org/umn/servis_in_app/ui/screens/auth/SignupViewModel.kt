package org.umn.servis_in_app.ui.screens.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import org.umn.servis_in_app.data.repository.AuthRepository

class SignupViewModel : ViewModel() {
    private val repository = AuthRepository()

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

    fun onUsernameChanged(v: String) { username = v }
    fun onEmailChanged(v: String) { email = v }
    fun onPhoneChanged(v: String) { phone = v }
    fun onPasswordChanged(v: String) { password = v }
    fun onConfirmPasswordChanged(v: String) { confirmPassword = v }

    fun signup(onSuccess: () -> Unit) {
        if (username.isBlank() || email.isBlank() || phone.isBlank() || password.isBlank()) {
            errorMessage = "Semua kolom wajib diisi"
            return
        }
        if (password.length < 6) {
            errorMessage = "Password minimal 6 karakter"
            return
        }
        if (password != confirmPassword) {
            errorMessage = "Password dan Konfirmasi Password tidak cocok"
            return
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                repository.signUp(email.trim(), password, username.trim(), phone.trim())
                isLoading = false
                onSuccess()
            } catch (e: Exception) {
                isLoading = false
                errorMessage = e.localizedMessage ?: "Terjadi kesalahan saat pendaftaran"
            }
        }
    }
}