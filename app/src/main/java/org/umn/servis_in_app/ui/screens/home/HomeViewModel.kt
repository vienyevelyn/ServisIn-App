package org.umn.servis_in_app.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.umn.servis_in_app.data.model.MenuServiceItemData
import org.umn.servis_in_app.data.model.MenuServiceItemDataSource
import org.umn.servis_in_app.data.model.PromoVoucherData
import org.umn.servis_in_app.data.model.PromoVoucherDataSource
import org.umn.servis_in_app.data.model.UserLocationDto
import org.umn.servis_in_app.data.model.UserProfileDto
import org.umn.servis_in_app.data.repository.AuthRepository
import org.umn.servis_in_app.data.repository.HomeRepository

data class HomeUiState(
    val isLoading: Boolean = true,
    val userId: String? = null,
    val userName: String = "Lorem",
    val userRole: String = "user",
    val userAvatarUrl: String? = null,
    val locationName: String = "Masukkan Alamat Anda",
    val activeLocation: UserLocationDto? = null,
    val userProfile: UserProfileDto? = null,
    val categories: List<MenuServiceItemData> = MenuServiceItemDataSource.MenuServiceItem,
    val promoVouchers: List<PromoVoucherData> = PromoVoucherDataSource.promoVoucherItem,
    val selectedVoucher: PromoVoucherData? = null,
    val errorMessage: String? = null
)

class HomeViewModel(
    private val homeRepository: HomeRepository = HomeRepository(),
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadHomeData()
    }

    fun loadHomeData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val authUserId = homeRepository.getCurrentAuthUserId()
            val categoriesDeferred = async { homeRepository.getCategories() }

            val profileResult = if (authUserId != null) {
                homeRepository.getUserProfile(authUserId)
            } else {
                Result.success(null)
            }

            val locationResult = if (authUserId != null) {
                homeRepository.getUserDefaultLocation(authUserId)
            } else {
                Result.success(null)
            }

            val categoriesResult = categoriesDeferred.await()

            val profile = profileResult.getOrNull()
            val location = locationResult.getOrNull()
            val resolvedCategories = categoriesResult.getOrElse {
                MenuServiceItemDataSource.MenuServiceItem
            }

            val errorText = profileResult.exceptionOrNull()?.localizedMessage
                ?: locationResult.exceptionOrNull()?.localizedMessage
                ?: categoriesResult.exceptionOrNull()?.localizedMessage

            _uiState.update { current ->
                current.copy(
                    isLoading = false,
                    userId = authUserId,
                    userProfile = profile,
                    userName = profile?.name?.takeIf { it.isNotBlank() } ?: "Lorem",
                    userRole = profile?.userRole?.takeIf { it.isNotBlank() } ?: "user",
                    userAvatarUrl = profile?.picture?.takeIf { it.isNotBlank() },
                    activeLocation = location,
                    locationName = location?.name?.takeIf { it.isNotBlank() } ?: "Masukkan Alamat Anda",
                    categories = resolvedCategories,
                    errorMessage = errorText
                )
            }
        }
    }

    fun signOut(onSuccess: () -> Unit) {
        viewModelScope.launch {
            authRepository.signOut()
                .onSuccess {
                    _uiState.value = HomeUiState(isLoading = false)
                    onSuccess()
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(errorMessage = throwable.localizedMessage ?: "Gagal keluar akun.")
                    }
                }
        }
    }

    fun onVoucherSelected(voucher: PromoVoucherData) {
        _uiState.update { it.copy(selectedVoucher = voucher) }
    }

    fun clearSelectedVoucher() {
        _uiState.update { it.copy(selectedVoucher = null) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    companion object {
        fun factory(
            repository: HomeRepository = HomeRepository(),
            authRepository: AuthRepository = AuthRepository()
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return HomeViewModel(repository, authRepository) as T
                }
            }
    }
}