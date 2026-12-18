package org.umn.servis_in_project.viewmodel.Auth

data class LoginUiState(
    val identifier: String = "",
    val password: String = "",
    val errorMessage: String? = null,
    val isLoading: Boolean = false
)