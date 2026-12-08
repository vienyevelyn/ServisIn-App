package org.umn.servis_in_app.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.umn.servis_in_app.data.model.GeocodingResult
import org.umn.servis_in_app.data.model.UserLocation
import org.umn.servis_in_app.data.remote.NominatimService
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

    //load from supabase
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

    // load from nominatim
    private val nominatimService = NominatimService()
    private val _searchResult = MutableStateFlow<GeocodingResult?>(null)
    val searchResult = _searchResult.asStateFlow()
    private val _isSearching = MutableStateFlow(false)
    val isSearching = _isSearching.asStateFlow()
    private var searchJob: Job? = null

    fun searchAddress(query: String) {
        searchJob?.cancel()

        if (query.trim().length < 3) {
            _searchResult.value = null
            _isSearching.value = false
            return
        }

        searchJob = viewModelScope.launch {
            delay(1000)

            _isSearching.value = true
            _searchResult.value = null

            try {
                _searchResult.value =
                    nominatimService.searchAddress(query.trim())
            } catch (e: Exception) {
                _searchResult.value = null
            } finally {
                _isSearching.value = false
            }
        }
    }
}