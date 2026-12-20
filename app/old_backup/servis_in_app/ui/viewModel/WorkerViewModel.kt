
package org.umn.servis_in_project.viewmodel.Worker

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.umn.servis_in_project.data.local.ServisInDatabase
import org.umn.servis_in_project.data.repository.AuthRepository
import org.umn.servis_in_project.data.repository.WorkerRepository
import org.umn.servis_in_project.data.repository.WorkerCardModel
import org.umn.servis_in_project.ui.screens.User.Worker.WorkerUiItem

data class WorkerUiState(
    val isLoading: Boolean = true,
    val searchQuery: String = "",
    val selectedCategoryId: Int? = null,
    val allWorkers: List<WorkerUiItem> = emptyList(),
    val workers: List<WorkerUiItem> = emptyList(),
    val activeAreaLabel: String? = null,
    val errorMessage: String? = null
)

class WorkerViewModel(
    application: Application,
    categoryId: Int?
) : AndroidViewModel(application) {

    private val database = ServisInDatabase.getInstance(application)

    private val workerRepository = WorkerRepository(
        workerCacheDao = database.workerCacheDao()
    )

    private val authRepository = AuthRepository()

    private val _uiState = MutableStateFlow(
        WorkerUiState(selectedCategoryId = categoryId)
    )

    val uiState: StateFlow<WorkerUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        observeCachedWorkers()
        loadWorkers()
    }

    // Observe Room so cached workers appear immediately.
    private fun observeCachedWorkers() {
        viewModelScope.launch {
            workerRepository
                .observeWorkers(_uiState.value.selectedCategoryId)
                .collect { cachedWorkers ->

                    val uiWorkers = cachedWorkers.map { it.toUiItem() }

                    _uiState.update { state ->
                        state.copy(
                            allWorkers = uiWorkers,
                            workers = filterWorkers(
                                uiWorkers,
                                state.searchQuery
                            )
                        )
                    }
                }
        }
    }

    // Refresh worker data from Supabase.
    fun loadWorkers() {
        loadJob?.cancel()

        loadJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            try {
                val userId = authRepository.currentUserIdOrNull()
                    ?: throw Exception("No active user session.")

                val location = authRepository
                    .getCurrentUserLocation()
                    .getOrThrow()
                    ?: throw Exception("Please select your location first.")

                _uiState.update {
                    it.copy(
                        activeAreaLabel = location.name.ifBlank {
                            location.address
                        }
                    )
                }

                workerRepository.refreshWorkers(
                    categoryId = _uiState.value.selectedCategoryId,
                    userId = userId,
                    latitude = location.latitude,
                    longitude = location.longitude,
                    allowEmptyOverwrite = true
                ).getOrThrow()

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        errorMessage = e.message
                            ?: "Failed to load workers."
                    )
                }
            } finally {
                _uiState.update {
                    it.copy(isLoading = false)
                }
            }
        }
    }

    // Search workers by name, skill, or service area.
    fun onSearchQueryChange(query: String) {
        _uiState.update { state ->
            state.copy(
                searchQuery = query,
                workers = filterWorkers(
                    state.allWorkers,
                    query
                )
            )
        }
    }

    private fun filterWorkers(
        workers: List<WorkerUiItem>,
        query: String
    ): List<WorkerUiItem> {

        if (query.isBlank()) return workers

        return workers.filter { worker ->
            worker.name.contains(query, ignoreCase = true) ||
                    worker.skills.any {
                        it.contains(query, ignoreCase = true)
                    } ||
                    worker.areaNames.any {
                        it.contains(query, ignoreCase = true)
                    }
        }
    }

    private fun WorkerCardModel.toUiItem(): WorkerUiItem {
        return WorkerUiItem(
            id = workerId,
            name = name,
            skills = skills,
            rating = rating,
            categoryId = categoryId,
            areaNames = areaNames,
            pictureRes = null
        )
    }

    companion object {

        fun factory(
            context: android.content.Context,
            categoryId: Int?
        ): ViewModelProvider.Factory {

            return object : ViewModelProvider.Factory {

                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(
                    modelClass: Class<T>
                ): T {

                    if (modelClass.isAssignableFrom(
                            WorkerViewModel::class.java
                        )
                    ) {
                        return WorkerViewModel(
                            context.applicationContext as Application,
                            categoryId
                        ) as T
                    }

                    throw IllegalArgumentException(
                        "Unknown ViewModel class"
                    )
                }
            }
        }
    }
}

