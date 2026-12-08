package org.umn.servis_in_app.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.umn.servis_in_app.data.model.UserLocation
import org.umn.servis_in_app.data.repository.LocationRepository

class BookingViewModel : ViewModel() {
    private val repository = LocationRepository()
    private val _locations =
        MutableStateFlow<List<UserLocation>>(emptyList())
    val locations: StateFlow<List<UserLocation>> =
        _locations.asStateFlow()
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> =
        _isLoading.asStateFlow()
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> =
        _error.asStateFlow()

    fun loadLocations() {
        viewModelScope.launch {

            _isLoading.value = true
            _error.value = null

            repository.getUserLocations()
                .onSuccess { result ->
                    _locations.value = result
                }
                .onFailure { exception ->
                    _error.value = exception.message
                }

            _isLoading.value = false
        }
    }
}