package org.umn.servis_in_project.viewmodel.Category

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.umn.servis_in_project.data.local.ServisInDatabase
import org.umn.servis_in_project.data.model.CategoryMapper
import org.umn.servis_in_project.data.model.CategoryUiModel
import org.umn.servis_in_project.data.repository.HomeRepository

data class CategoryUiState(
    val categories: List<CategoryUiModel> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class CategoryViewModel(
    private val homeRepository: HomeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CategoryUiState(isLoading = true))
    val uiState: StateFlow<CategoryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            homeRepository.observeCategories().collect { dtos ->
                _uiState.update { current ->
                    current.copy(
                        categories = dtos.map(CategoryMapper::fromDto),
                        isLoading = if (dtos.isNotEmpty()) false else current.isLoading
                    )
                }
            }
        }
        loadCategories()
    }

    fun loadCategories() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = it.categories.isEmpty(), errorMessage = null) }

            homeRepository.refreshCategories()
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false, errorMessage = null) }
                }
                .onFailure { throwable ->
                    _uiState.update { current ->
                        current.copy(
                            isLoading = false,
                            errorMessage = if (current.categories.isEmpty()) {
                                throwable.message ?: "Gagal memuat kategori"
                            } else {
                                null
                            }
                        )
                    }
                }
        }
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val db = ServisInDatabase.getInstance(context)
                val homeRepository = HomeRepository(
                    categoryDao = db.categoryDao(),
                    promoCodeDao = db.promoCodeDao()
                )
                return CategoryViewModel(homeRepository) as T
            }
        }
    }
}