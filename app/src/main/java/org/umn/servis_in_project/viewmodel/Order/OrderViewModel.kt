package org.umn.servis_in_project.viewmodel.Order

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.umn.servis_in_project.data.model.BookingWithWorker
import org.umn.servis_in_project.data.repository.OrderRepository
import org.umn.servis_in_project.data.work.BookingSyncWorker

data class OrderUiState(
    val bookings: List<BookingWithWorker> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class OrderViewModel(
    private val repository: OrderRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrderUiState())
    val uiState: StateFlow<OrderUiState> = _uiState.asStateFlow()

    fun loadBookings(context: Context? = null) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null
            )

            if (context != null) {
                BookingSyncWorker.syncPendingBookings(context.applicationContext)
            }

            val result = repository.getMyBookingsWithWorkers()

            _uiState.value = result.fold(
                onSuccess = { bookings ->
                    OrderUiState(
                        bookings = bookings
                    )
                },
                onFailure = { exception ->
                    OrderUiState(
                        error = exception.message
                            ?: "Failed to load orders"
                    )
                }
            )
        }
    }
}

class OrderViewModelFactory(
    private val repository: OrderRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(OrderViewModel::class.java)) {
            return OrderViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
