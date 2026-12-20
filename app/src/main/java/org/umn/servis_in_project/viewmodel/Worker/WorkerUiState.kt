package org.umn.servis_in_project.viewmodel.Worker

import org.umn.servis_in_project.ui.screens.User.Worker.WorkerUiItem

data class WorkerUiState(
    val categoryId: Int? = null,
    val workers: List<WorkerUiItem> = emptyList(),
    val activeAreaLabel: String? = null,
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)