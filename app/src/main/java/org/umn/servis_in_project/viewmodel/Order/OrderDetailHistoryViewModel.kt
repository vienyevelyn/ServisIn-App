package org.umn.servis_in_project.viewmodel.Order

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.umn.servis_in_project.data.model.TransactionDto
import org.umn.servis_in_project.data.repository.OrderRepository

data class OrderPaymentUiState(
    val transaction: TransactionDto? = null,
    val isLoading: Boolean = true,
    val error: String? = null
)

class OrderDetailHistoryViewModel(
    private val repository: OrderRepository,
    private val bookingId: Int
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrderPaymentUiState())
    val uiState: StateFlow<OrderPaymentUiState> = _uiState.asStateFlow()

    init {
        loadPayment()
    }

    fun loadPayment() {
        viewModelScope.launch {
            _uiState.value = OrderPaymentUiState(isLoading = true)

            _uiState.value = repository.getTransactionForBooking(bookingId).fold(
                onSuccess = { OrderPaymentUiState(transaction = it, isLoading = false) },
                onFailure = {
                    OrderPaymentUiState(
                        isLoading = false,
                        error = it.message ?: "Failed to load payment"
                    )
                }
            )
        }
    }
}

class OrderDetailHistoryViewModelFactory(
    private val repository: OrderRepository,
    private val bookingId: Int
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(OrderDetailHistoryViewModel::class.java)) {
            return OrderDetailHistoryViewModel(repository, bookingId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
