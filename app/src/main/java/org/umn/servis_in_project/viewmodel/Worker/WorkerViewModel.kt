package org.umn.servis_in_project.viewmodel.Worker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.umn.servis_in_project.data.repository.WorkerRepository
import org.umn.servis_in_project.ui.screens.User.Worker.WorkerUiItem



class WorkerViewModel(
    private val categoryId: Int?,
    private val workerRepository: WorkerRepository = WorkerRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(WorkerUiState(categoryId = categoryId))
    val uiState: StateFlow<WorkerUiState> = _uiState.asStateFlow()

    init {
        loadWorkers()
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun loadWorkers() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            workerRepository.getWorkers(categoryId)
                .onSuccess { cards ->
                    val items = cards.map { card ->
                        WorkerUiItem(
                            id = card.worker.workerId,
                            name = card.name,
                            skills = card.skills,
                            rating = card.worker.rating,
                            categoryId = card.worker.categoryId,
                            pictureRes = null
                        )
                    }
                    _uiState.update {
                        it.copy(
                            workers = items,
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = throwable.message ?: "Gagal memuat worker"
                        )
                    }
                }
        }
    }

    companion object {
        fun factory(
            categoryId: Int?,
            workerRepository: WorkerRepository = WorkerRepository()
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return WorkerViewModel(categoryId, workerRepository) as T
            }
        }
    }
}