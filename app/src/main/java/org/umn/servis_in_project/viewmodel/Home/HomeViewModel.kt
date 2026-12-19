package org.umn.servis_in_project.viewmodel.Home

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.umn.servis_in_project.data.UserSessionStore
import org.umn.servis_in_project.data.local.ServisInDatabase
import org.umn.servis_in_project.data.repository.AuthRepository
import org.umn.servis_in_project.data.repository.HomeRepository
import org.umn.servis_in_project.data.work.WorkerPrefetchWorker

class HomeViewModel(
    private val homeRepository: HomeRepository,
    private val authRepository: AuthRepository = AuthRepository(),
    private val onPrefetchWorkers: () -> Unit = {}
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            authRepository.currentUserProfile.collect { profile ->
                val name = profile?.name?.takeIf { it.isNotBlank() }
                    ?: UserSessionStore.profile.value?.name?.takeIf { it.isNotBlank() }
                if (name != null) {
                    _uiState.update { it.copy(userName = name) }
                }
            }
        }

        viewModelScope.launch {
            UserSessionStore.locationName.collect { cachedLocation ->
                if (!cachedLocation.isNullOrBlank()) {
                    _uiState.update { current ->
                        if (current.locationName.isBlank() || current.locationName == "Lokasi belum dipilih") {
                            current.copy(locationName = cachedLocation)
                        } else {
                            current
                        }
                    }
                }
            }
        }

        viewModelScope.launch {
            homeRepository.observeCategories().collect { categories ->
                _uiState.update { it.copy(categories = categories) }
            }
        }

        viewModelScope.launch {
            homeRepository.observePromoVouchers().collect { promos ->
                _uiState.update { it.copy(promoVouchers = promos) }
            }
        }
    }

    fun loadHomeData() {
        viewModelScope.launch {
            val hasCachedContent = _uiState.value.categories.isNotEmpty() || _uiState.value.promoVouchers.isNotEmpty()
            _uiState.update { it.copy(isLoading = !hasCachedContent, errorMessage = null) }

            val profileResult = authRepository.getCurrentUserProfile()
            val categoriesResult = homeRepository.refreshCategories()
            val promosResult = homeRepository.refreshPromoVouchers()
            onPrefetchWorkers()

            val profileName = profileResult.getOrNull()?.name?.takeIf { it.isNotBlank() }
                ?: UserSessionStore.profile.value?.name?.takeIf { it.isNotBlank() }

            _uiState.update { current ->
                val noDataAvailable = current.categories.isEmpty() && current.promoVouchers.isEmpty()
                current.copy(
                    userName = profileName ?: current.userName,
                    isLoading = false,
                    errorMessage = if (noDataAvailable) {
                        categoriesResult.exceptionOrNull()?.message
                            ?: promosResult.exceptionOrNull()?.message
                    } else {
                        null
                    }
                )
            }
        }
    }

    fun loadLocationName() {
        viewModelScope.launch {
            val cached = UserSessionStore.locationName.value
            if (!cached.isNullOrBlank()) {
                _uiState.update { it.copy(locationName = cached) }
            }

            val result = authRepository.getCurrentUserLocation()
            result.onSuccess { location ->
                val name = location?.name?.takeIf { it.isNotBlank() }
                if (name != null) {
                    UserSessionStore.updateLocationCache(
                        hasLocation = true,
                        locationName = name
                    )
                    _uiState.update { it.copy(locationName = name) }
                }
            }
        }
    }

    fun signOut(onSuccess: () -> Unit) {
        viewModelScope.launch {
            authRepository.signOut()
            UserSessionStore.clear()
            onSuccess()
        }
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val db = ServisInDatabase.getInstance(context)
                val homeRepo = HomeRepository(
                    categoryDao = db.categoryDao(),
                    promoCodeDao = db.promoCodeDao()
                )
                return HomeViewModel(
                    homeRepository = homeRepo,
                    authRepository = AuthRepository(),
                    onPrefetchWorkers = { WorkerPrefetchWorker.enqueue(context) }
                ) as T
            }
        }
    }
}