package org.umn.servis_in_app.ui.screens.Worker

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.umn.servis_in_app.data.model.WorkerDetail
import org.umn.servis_in_app.data.model.WorkerDetailDataSource

class WorkerProfileViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {
    // Diambil dari route WorkerProfile/{workerId}
    private val workerId: String = savedStateHandle["workerId"] ?: ""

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
                // TODO: ganti dengan query Supabase, contoh:
                // postgrest["workerProfile"]
                //     .select(Columns.raw("worker_id, hourly_pay, rating, description, userProfile(name, picture), workerSkill(skill(name))")) {
                //         filter { eq("worker_id", workerId.toInt()) }
                //     }
                //     .decodeSingle<...>()  lalu ubah ke WorkerDetail
                delay(400)
                worker = WorkerDetailDataSource.sampleDetails.find { it.id == workerId }
            } catch (e: Exception) {
                errorMessage = e.localizedMessage ?: "Gagal memuat profil pekerja"
            } finally {
                isLoading = false
            }
        }
    }
}
