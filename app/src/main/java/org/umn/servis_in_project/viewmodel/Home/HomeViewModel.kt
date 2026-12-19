package org.umn.servis_in_project.viewmodel.Home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.umn.servis_in_project.data.repository.AuthRepository
import org.umn.servis_in_project.data.repository.HomeRepository

class HomeViewModel(
    private val homeRepository: HomeRepository = HomeRepository(),
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            authRepository.currentUserProfile.collect { profile ->
                val name = profile?.name?.takeIf { it.isNotBlank() }
                if (name != null) {
                    _uiState.update { it.copy(userName = name) }
                }
            }
        }
    }

    fun loadHomeData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val profileResult = authRepository.getCurrentUserProfile()
            val categoriesResult = homeRepository.getCategories()
            val promosResult = homeRepository.getPromoVouchers()

            val profileName = profileResult.getOrNull()?.name?.takeIf { it.isNotBlank() }

            _uiState.update { current ->
                current.copy(
                    userName = profileName ?: current.userName,
                    categories = categoriesResult.getOrDefault(current.categories),
                    promoVouchers = promosResult.getOrDefault(current.promoVouchers),
                    isLoading = false,
                    errorMessage = categoriesResult.exceptionOrNull()?.message
                        ?: promosResult.exceptionOrNull()?.message
                )
            }
        }
    }

    fun loadLocationName() {
        viewModelScope.launch {
            val result = authRepository.getCurrentUserLocation()

            result.onSuccess { location ->
                _uiState.update {
                    it.copy(
                        locationName = location?.name ?: ""
                    )
                }
            }
        }
    }

    fun signOut(onSuccess: () -> Unit) {
        viewModelScope.launch {
            authRepository.signOut()
            onSuccess()
        }
    }

    companion object {
        fun factory(
            homeRepository: HomeRepository = HomeRepository(),
            authRepository: AuthRepository = AuthRepository()
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return HomeViewModel(homeRepository, authRepository) as T
            }
        }
    }
}