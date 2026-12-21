package org.umn.servis_in_project.viewmodel.Auth

data class WorkerLoginUiState(
    val identifier: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)