package org.umn.servis_in_project.viewmodel.Location

// Handles GPS permission
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.umn.servis_in_project.data.repository.AuthRepository
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import android.content.Context
import android.location.Geocoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale
import android.util.Log
data class LocationUiState(
    val latitude: Double? = null,
    val longitude: Double? = null,
    val address: String = "",
    val locationName: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class LocationViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LocationUiState())
    val uiState: StateFlow<LocationUiState> = _uiState.asStateFlow()

    fun updateSelectedLocation(
        context: Context,
        latitude: Double,
        longitude: Double
    ) {
        viewModelScope.launch {

            // Show loading while retrieving address
            _uiState.update {
                it.copy(
                    latitude = latitude,
                    longitude = longitude,
                    address = "",
                    isLoading = true,
                    errorMessage = null
                )
            }

            try {
                val address = withContext(Dispatchers.IO) {

                    val geocoder = Geocoder(
                        context,
                        Locale.getDefault()
                    )

                    @Suppress("DEPRECATION")
                    val results = geocoder.getFromLocation(
                        latitude,
                        longitude,
                        1
                    )

                    results?.firstOrNull()?.getAddressLine(0)
                }

                _uiState.update {
                    it.copy(
                        address = address ?: "",
                        isLoading = false,
                        errorMessage = if (address.isNullOrBlank()) {
                            "Unable to retrieve address."
                        } else null
                    )
                }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        address = "",
                        isLoading = false,
                        errorMessage = "Failed to retrieve address."
                    )
                }
            }
        }
    }

    fun updateLocationName(name: String) {
        _uiState.update {
            it.copy(locationName = name)
        }
    }

    fun saveLocation(onSuccess: () -> Unit) {
        val location = _uiState.value
        Log.d(TAG, "saveLocation called: lat=${location.latitude}, lng=${location.longitude}, address='${location.address}'")

        if (location.latitude == null || location.longitude == null ||
            location.address.isBlank() || location.locationName.isBlank()
        ) {
            Log.w(TAG, "saveLocation aborted: location not complete")
            _uiState.update {
                it.copy(errorMessage = "Please select a location first.")
            }
            return
        }

        viewModelScope.launch {
            Log.d(TAG, "saveLocation: sending to repository...")
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null)
            }

            val result = authRepository.updateUserLocation(
                latitude = location.latitude,
                longitude = location.longitude,
                address = location.address,
                locationName = location.locationName
            )

            result.onSuccess {
                Log.d(TAG, "saveLocation: SUCCESS, calling onSuccess()")
                _uiState.update {
                    it.copy(isLoading = false)
                }
                onSuccess()
                Log.d(TAG, "saveLocation: onSuccess() returned")
            }

            result.onFailure { error ->
                Log.e(TAG, "saveLocation: FAILED -> ${error.message}", error)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Failed to save location."
                    )
                }
            }
        }
    }

    companion object {
        private const val TAG = "LocationVM"
        fun factory() = viewModelFactory {
            initializer {
                LocationViewModel(
                    authRepository = AuthRepository()
                )
            }
        }
    }
}
