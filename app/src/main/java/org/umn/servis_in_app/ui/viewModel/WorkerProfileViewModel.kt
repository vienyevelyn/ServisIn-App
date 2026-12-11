package org.umn.servis_in_app.ui.viewModel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import org.umn.servis_in_app.data.model.WorkerDetail
import org.umn.servis_in_app.data.repository.WorkerRepository

class WorkerProfileViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {
    private val workerId: String = savedStateHandle["workerId"] ?: ""
    private val repository = WorkerRepository()

    var worker by mutableStateOf<WorkerDetail?>(null)
        private set
    var isLoading by mutableStateOf(false)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set

    init {
        loadWorker()
    }

    fun loadWorker() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null

            try {
                val id = workerId.toIntOrNull()

                if (id == null) {
                    errorMessage = "ID pekerja tidak valid"
                    worker = null
                    return@launch
                }

                val result = repository.getWorkerById(id)

                result.onSuccess { workerDetail ->
                    worker = workerDetail
                }.onFailure { exception ->
                    errorMessage = exception.localizedMessage
                        ?: "Gagal memuat profil pekerja"
                }

            } catch (e: Exception) {
                errorMessage = e.localizedMessage
                    ?: "Gagal memuat profil pekerja"
            } finally {
                isLoading = false
            }
        }
    }
}