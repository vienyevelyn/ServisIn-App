
package org.umn.servis_in_project.viewmodel.Worker

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import org.umn.servis_in_project.data.local.ServisInDatabase
import org.umn.servis_in_project.data.model.WorkerDetail
import org.umn.servis_in_project.data.repository.WorkerRepository

class WorkerProfileViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    private val workerId: String =
        savedStateHandle["workerId"] ?: ""

    // Initialize Room database
    private val database = ServisInDatabase.getInstance(application)

    // Pass WorkerCacheDao to WorkerRepository
    private val repository = WorkerRepository(
        workerCacheDao = database.workerCacheDao()
    )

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
