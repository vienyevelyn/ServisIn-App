package org.umn.servis_in_project.viewmodel.Location

import android.content.Context
import android.location.Geocoder
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import org.umn.servis_in_project.data.repository.AuthRepository
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale

data class PlaceSearchResult(
    val displayName: String,
    val shortName: String,
    val latitude: Double,
    val longitude: Double
)

data class LocationUiState(
    val latitude: Double? = null,
    val longitude: Double? = null,
    val address: String = "",
    val locationName: String = "",
    val locationDetail: String = "",
    val searchQuery: String = "",
    val searchResults: List<PlaceSearchResult> = emptyList(),
    val isSearching: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val focusRequestId: Int = 0
)

class LocationViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LocationUiState())
    val uiState: StateFlow<LocationUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    fun updateSearchQuery(query: String, packageName: String = "org.umn.servis_in_project") {
        _uiState.update {
            it.copy(
                searchQuery = query,
                searchResults = if (query.isBlank()) emptyList() else it.searchResults,
                errorMessage = null
            )
        }

        searchJob?.cancel()
        val trimmed = query.trim()
        if (trimmed.length < 2) {
            _uiState.update { it.copy(searchResults = emptyList(), isSearching = false) }
            return
        }

        searchJob = viewModelScope.launch {
            delay(650L)
            runSearch(trimmed, packageName)
        }
    }

    fun searchAddress(packageName: String) {
        val query = _uiState.value.searchQuery.trim()
        if (query.length < 2) {
            _uiState.update { it.copy(errorMessage = "Masukkan minimal 2 huruf untuk mencari.") }
            return
        }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            runSearch(query, packageName)
        }
    }

    private suspend fun runSearch(query: String, packageName: String) {
        _uiState.update { it.copy(isSearching = true, errorMessage = null) }

        val results = withContext(Dispatchers.IO) {
            try {
                val encoded = URLEncoder.encode(query, "UTF-8")
                val url = URL(
                    "https://nominatim.openstreetmap.org/search" +
                            "?q=$encoded&format=json&countrycodes=id&addressdetails=1&limit=6"
                )
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    setRequestProperty("User-Agent", "$packageName/1.0 (servis-in-app)")
                    setRequestProperty("Accept-Language", "id,en")
                    connectTimeout = 8000
                    readTimeout = 8000
                }

                conn.inputStream.bufferedReader().use { reader ->
                    val jsonArray = JSONArray(reader.readText())
                    buildList {
                        for (i in 0 until jsonArray.length()) {
                            val obj = jsonArray.getJSONObject(i)
                            val displayName = obj.getString("display_name")
                            val shortName = obj.optString("name").ifBlank {
                                displayName.substringBefore(",").trim()
                            }
                            add(
                                PlaceSearchResult(
                                    displayName = displayName,
                                    shortName = shortName,
                                    latitude = obj.getDouble("lat"),
                                    longitude = obj.getDouble("lon")
                                )
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "searchAddress failed", e)
                emptyList()
            }
        }

        _uiState.update {
            it.copy(
                searchResults = results,
                isSearching = false,
                errorMessage = if (results.isEmpty()) "Lokasi tidak ditemukan." else null
            )
        }
    }

    fun selectSearchResult(result: PlaceSearchResult) {
        searchJob?.cancel()
        _uiState.update {
            it.copy(
                latitude = result.latitude,
                longitude = result.longitude,
                address = result.displayName,
                // Never auto-fill locationName; user fills it manually
                searchQuery = result.shortName,
                searchResults = emptyList(),
                isLoading = false,
                errorMessage = null,
                focusRequestId = it.focusRequestId + 1
            )
        }
    }

    fun updateSelectedLocation(
        context: Context,
        latitude: Double,
        longitude: Double
    ) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    latitude = latitude,
                    longitude = longitude,
                    address = "",
                    searchResults = emptyList(),
                    isLoading = true,
                    errorMessage = null,
                    focusRequestId = it.focusRequestId + 1
                )
            }

            try {
                val resolvedAddress = withContext(Dispatchers.IO) {
                    val nativeAddress = try {
                        val geocoder = Geocoder(context, Locale("id", "ID"))
                        @Suppress("DEPRECATION")
                        geocoder.getFromLocation(latitude, longitude, 1)
                            ?.firstOrNull()
                            ?.getAddressLine(0)
                    } catch (_: Exception) {
                        null
                    }

                    if (!nativeAddress.isNullOrBlank()) {
                        nativeAddress
                    } else {
                        reverseGeocodeNominatim(
                            latitude = latitude,
                            longitude = longitude,
                            packageName = context.packageName
                        )
                    }
                }

                _uiState.update {
                    it.copy(
                        address = resolvedAddress ?: "",
                        isLoading = false,
                        errorMessage = if (resolvedAddress.isNullOrBlank()) {
                            "Unable to retrieve address."
                        } else null
                    )
                }
            } catch (e: Exception) {
                Log.e(TAG, "updateSelectedLocation failed", e)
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

    private fun reverseGeocodeNominatim(
        latitude: Double,
        longitude: Double,
        packageName: String
    ): String? {
        return try {
            val url = URL(
                "https://nominatim.openstreetmap.org/reverse" +
                        "?lat=$latitude&lon=$longitude&format=json&zoom=18&addressdetails=1"
            )
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("User-Agent", "$packageName/1.0 (servis-in-app)")
                setRequestProperty("Accept-Language", "id,en")
                connectTimeout = 8000
                readTimeout = 8000
            }
            conn.inputStream.bufferedReader().use { reader ->
                val json = JSONObject(reader.readText())
                json.optString("display_name").takeIf { it.isNotBlank() }
            }
        } catch (e: Exception) {
            Log.e(TAG, "reverseGeocodeNominatim failed", e)
            null
        }
    }

    fun updateLocationName(name: String) {
        _uiState.update { it.copy(locationName = name) }
    }

    fun updateLocationDetail(detail: String) {
        _uiState.update { it.copy(locationDetail = detail) }
    }

    fun saveLocation(onSuccess: () -> Unit) {
        val location = _uiState.value
        if (
            location.latitude == null ||
            location.longitude == null ||
            location.address.isBlank() ||
            location.locationName.isBlank()
        ) {
            _uiState.update {
                it.copy(errorMessage = "Lengkapi nama lokasi dan pilih titik di peta.")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val result = authRepository.updateUserLocation(
                latitude = location.latitude,
                longitude = location.longitude,
                address = location.address,
                locationName = location.locationName,
                detail = location.locationDetail.trim().ifBlank { null }
            )

            result.onSuccess {
                _uiState.update { it.copy(isLoading = false) }
                onSuccess()
            }

            result.onFailure { error ->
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
                LocationViewModel(authRepository = AuthRepository())
            }
        }
    }
}