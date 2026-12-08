package org.umn.servis_in_app.ui.viewModel

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.umn.servis_in_app.data.repository.WorkerRepository
import org.umn.servis_in_app.ui.screens.Worker.WorkerScreen
import org.umn.servis_in_app.ui.screens.Worker.WorkerUiItem

data class WorkerUiState(
    val isLoading: Boolean = false,
    val searchQuery: String = "",
    val selectedCategoryId: Int? = null,
    val allWorkers: List<WorkerUiItem> = emptyList(),
    val filteredWorkers: List<WorkerUiItem> = emptyList(),
    val errorMessage: String? = null
)

class WorkerViewModel(
    private val repository: WorkerRepository = WorkerRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(WorkerUiState())
    val uiState: StateFlow<WorkerUiState> = _uiState.asStateFlow()

    init {
        loadWorkers()
    }

    fun setCategoryFilter(categoryId: Int?) {
        if (_uiState.value.selectedCategoryId == categoryId && _uiState.value.allWorkers.isNotEmpty()) {
            _uiState.update { state ->
                state.copy(
                    filteredWorkers = filterWorkers(state.allWorkers, state.searchQuery, categoryId)
                )
            }
            return
        }

        _uiState.update { state ->
            state.copy(
                selectedCategoryId = categoryId,
                filteredWorkers = filterWorkers(state.allWorkers, state.searchQuery, categoryId)
            )
        }
        loadWorkers(categoryId = categoryId)
    }

    fun loadWorkers(categoryId: Int? = _uiState.value.selectedCategoryId) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            repository.getWorkers(categoryId = categoryId)
                .onSuccess { workers ->
                    _uiState.update { state ->
                        val activeCategory = categoryId ?: state.selectedCategoryId
                        state.copy(
                            isLoading = false,
                            selectedCategoryId = activeCategory,
                            allWorkers = workers,
                            filteredWorkers = filterWorkers(workers, state.searchQuery, activeCategory)
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = throwable.localizedMessage ?: "Gagal memuat data worker"
                        )
                    }
                }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { state ->
            state.copy(
                searchQuery = query,
                filteredWorkers = filterWorkers(state.allWorkers, query, state.selectedCategoryId)
            )
        }
    }

    private fun filterWorkers(
        workers: List<WorkerUiItem>,
        query: String,
        categoryId: Int?
    ): List<WorkerUiItem> {
        val trimmed = query.trim()
        return workers.filter { worker ->
            val matchesCategory = categoryId == null || worker.categoryId == categoryId
            val matchesQuery = trimmed.isEmpty() ||
                    worker.name.contains(trimmed, ignoreCase = true) ||
                    worker.skills.any { it.contains(trimmed, ignoreCase = true) }
            matchesCategory && matchesQuery
        }
    }
}

@Composable
fun WorkerRoute(
    categoryId: Int? = null,
    onBackClick: () -> Unit = {},
    onWorkerClick: (WorkerUiItem) -> Unit = {},
    viewModel: WorkerViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(categoryId) {
        viewModel.setCategoryFilter(categoryId)
    }

    WorkerScreen(
        workers = uiState.filteredWorkers,
        searchQuery = uiState.searchQuery,
        isLoading = uiState.isLoading,
        errorMessage = uiState.errorMessage,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onRetry = { viewModel.loadWorkers(categoryId = uiState.selectedCategoryId) },
        onBackClick = onBackClick,
        onWorkerClick = onWorkerClick
    )
}