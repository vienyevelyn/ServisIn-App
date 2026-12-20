package org.umn.servis_in_app.ui.screens.category

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.umn.servis_in_app.data.model.CategoryItemData
import org.umn.servis_in_app.data.model.CategoryItemDataSource
import org.umn.servis_in_app.data.repository.CategoryRepository

data class CategoryUiState(
    val isLoading: Boolean = false,
    val categories: List<CategoryItemData> = CategoryItemDataSource.CategoryItem,
    val errorMessage: String? = null
)

class CategoryViewModel(
    private val repository: CategoryRepository = CategoryRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(CategoryUiState())
    val uiState: StateFlow<CategoryUiState> = _uiState.asStateFlow()

    init {
        loadCategories()
    }

    fun loadCategories() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            repository.getCategories()
                .onSuccess { items ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            categories = items,
                            errorMessage = null
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = throwable.localizedMessage ?: "Gagal memuat kategori"
                        )
                    }
                }
        }
    }
}