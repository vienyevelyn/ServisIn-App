package org.umn.servis_in_project.viewmodel.Home


import org.umn.servis_in_project.data.model.PromoVoucherData
import org.umn.servis_in_project.data.remote.dto.CategoryDto

data class HomeUiState(
    val userName: String = "User",
    val locationName: String = "Lokasi belum dipilih",
    val avatarUrl: String? = null,
    val categories: List<CategoryDto> = emptyList(),
    val promoVouchers: List<PromoVoucherData> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)