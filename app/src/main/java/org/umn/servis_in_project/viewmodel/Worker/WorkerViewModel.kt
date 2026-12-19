package org.umn.servis_in_project.viewmodel.Worker

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.umn.servis_in_project.data.local.ServisInDatabase
import org.umn.servis_in_project.data.repository.WorkerRepository
import org.umn.servis_in_project.ui.screens.User.Worker.WorkerUiItem

class WorkerViewModel(
    private val categoryId: Int?,
    private val workerRepository: WorkerRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WorkerUiState(categoryId = categoryId, isLoading = true))
    val uiState: StateFlow<WorkerUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            workerRepository.observeWorkers(categoryId).collect { cards ->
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
                _uiState.update { current ->
                    current.copy(
                        workers = items,
                        isLoading = if (items.isNotEmpty()) false else current.isLoading,
                        errorMessage = if (items.isNotEmpty()) null else current.errorMessage
                    )
                }
            }
        }
        loadWorkers()
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun loadWorkers() {
        viewModelScope.launch {
            _uiState.update { current ->
                current.copy(
                    isLoading = current.workers.isEmpty(),
                    errorMessage = null
                )
            }

            workerRepository.refreshWorkers(categoryId)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false, errorMessage = null) }
                }
                .onFailure { throwable ->
                    val message = if (
                        throwable.message?.contains("Unable to resolve host", ignoreCase = true) == true ||
                        throwable.message?.contains("No address associated with hostname", ignoreCase = true) == true
                    ) {
                        "Tidak ada koneksi internet."
                    } else {
                        throwable.message ?: "Gagal memuat worker"
                    }

                    _uiState.update { current ->
                        current.copy(
                            isLoading = false,
                            errorMessage = if (current.workers.isEmpty()) message else "MODE_OFFLINE"
                        )
                    }
                }
        }
    }

    companion object {
        fun factory(
            context: Context,
            categoryId: Int?
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val db = ServisInDatabase.getInstance(context)
                val repo = WorkerRepository(workerCacheDao = db.workerCacheDao())
                return WorkerViewModel(categoryId, repo) as T
            }
        }
    }
}