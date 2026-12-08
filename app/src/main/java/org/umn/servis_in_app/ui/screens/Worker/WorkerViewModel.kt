package org.umn.servis_in_app.ui.screens.Worker

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.umn.servis_in_app.data.model.Worker
import org.umn.servis_in_app.data.model.WorkerDataSource

class WorkerViewModel : ViewModel() {
    var workers by mutableStateOf<List<Worker>>(emptyList())
        private set
    var query by mutableStateOf("")
        private set
    var isLoading by mutableStateOf(false)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set

    /** The list the screen shows: all workers, filtered by the search text. */
    val filteredWorkers: List<Worker>
        get() = if (query.isBlank()) workers
        else workers.filter { it.name.contains(query.trim(), ignoreCase = true) }

    init {
        loadWorkers()
    }

    fun onQueryChanged(value: String) {
        query = value
    }

    fun loadWorkers() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                // TODO(Supabase): replace the two lines below with the real query, e.g.
                //   workers = SupabaseModule.client.postgrest["workers"]
                //       .select()
                //       .decodeList<Worker>()
                // (needs: import io.github.jan.supabase.postgrest.postgrest,
                //  org.umn.servis_in_app.di.SupabaseModule, and RLS allowing select)
                delay(600) // simulates the network call so the loading state is visible
                workers = WorkerDataSource.sampleWorkers
            } catch (e: Exception) {
                errorMessage = e.localizedMessage ?: "Gagal memuat data pekerja"
            } finally {
                isLoading = false
            }
        }
    }
}
