package org.umn.servis_in_project.viewmodel.WorkerUser

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.umn.servis_in_project.data.UserSessionStore
import org.umn.servis_in_project.data.remote.dto.BookingScheduleDto
import org.umn.servis_in_project.data.repository.WorkerHomeRepository
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class WorkerOrderFilter(val label: String) {
    UPCOMING("Upcoming"),
    NEED_APPROVED("Need Approved"),
    FINISHED("Finished"),
    CANCELLED("Cancelled"),
    REJECTED("Rejected")
}

data class WorkerOrderItem(
    val id: Int,
    val title: String,
    val priceText: String,
    val distanceText: String,
    val locationText: String,
    val scheduleText: String,
    val status: String
)

data class WorkerHomeUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val workerId: Int? = null,
    val workerName: String = "Worker",
    val locationSummary: String = "",
    val upcomingCount: Int = 0,
    val approvalCount: Int = 0,
    val finishedCount: Int = 0,
    val selectedFilter: WorkerOrderFilter = WorkerOrderFilter.UPCOMING,
    val todayActiveJob: WorkerOrderItem? = null,
    val allOrders: List<BookingScheduleDto> = emptyList(),
    val filteredOrders: List<WorkerOrderItem> = emptyList()
)

class WorkerHomeViewModel(
    private val repository: WorkerHomeRepository = WorkerHomeRepository(),
    private val fallbackName: String = "Worker"
) : ViewModel() {

    var uiState by mutableStateOf(WorkerHomeUiState(workerName = fallbackName))
        private set

    private var loadJob: Job? = null

    private val rupiahFormat = NumberFormat.getCurrencyInstance(Locale("id", "ID")).apply {
        maximumFractionDigits = 0
    }
    private val displayDateFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale("id", "ID"))

    init {
        loadDashboard()
    }

    fun loadDashboard(forceRefresh: Boolean = false) {
        if (!forceRefresh && loadJob?.isActive == true) return
        loadJob?.cancel()

        loadJob = viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)

            val userId = repository.getCurrentUserId()
            if (userId.isNullOrBlank()) {
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = "Session worker tidak ditemukan. Silakan login ulang."
                )
                return@launch
            }

            val cachedName = UserSessionStore.profile.value?.name?.takeIf { it.isNotBlank() }
            val userNameLoaded = repository.getUserProfile(userId)
                .getOrNull()
                ?.name
                ?.takeIf { it.isNotBlank() }
                ?: cachedName
                ?: uiState.workerName

            val workerProfile = repository.getWorkerProfileByUserId(userId).getOrElse { err ->
                uiState = uiState.copy(
                    isLoading = false,
                    workerName = userNameLoaded,
                    errorMessage = err.message ?: "Gagal memuat profil worker"
                )
                return@launch
            }

            val areas = repository.getWorkerAreaNames(workerProfile.workerId).getOrDefault(emptyList())
            val bookings = repository.getWorkerBookings(workerProfile.workerId).getOrElse { err ->
                uiState = uiState.copy(
                    isLoading = false,
                    workerId = workerProfile.workerId,
                    workerName = userNameLoaded,
                    errorMessage = err.message ?: "Gagal memuat daftar pesanan"
                )
                return@launch
            }

            val todayStr = LocalDate.now().toString()
            // Upcoming = accepted saja; Approval = pending; Finished = completed
            val upcoming = bookings.count { it.status.equals("accepted", ignoreCase = true) }
            val approval = bookings.count { it.status.equals("pending", ignoreCase = true) }
            val finished = bookings.count { it.status.equals("completed", ignoreCase = true) }

            val todayJobDto = bookings.firstOrNull {
                it.bookingDate == todayStr && it.status.equals("accepted", ignoreCase = true)
            } ?: bookings.firstOrNull {
                it.status.equals("accepted", ignoreCase = true)
            }

            val locationText = if (areas.isNotEmpty()) {
                areas.joinToString(" • ")
            } else {
                "Area Layanan Belum Diatur"
            }

            val currentFilter = uiState.selectedFilter
            uiState = uiState.copy(
                isLoading = false,
                errorMessage = null,
                workerId = workerProfile.workerId,
                workerName = userNameLoaded,
                locationSummary = locationText,
                upcomingCount = upcoming,
                approvalCount = approval,
                finishedCount = finished,
                allOrders = bookings,
                todayActiveJob = todayJobDto?.toOrderItem(),
                filteredOrders = applyFilter(bookings, currentFilter)
            )
        }
    }

    fun onFilterSelected(filter: WorkerOrderFilter) {
        uiState = uiState.copy(
            selectedFilter = filter,
            filteredOrders = applyFilter(uiState.allOrders, filter)
        )
    }

    fun acceptOrder(bookingId: Int) = updateOrderStatus(bookingId, "accepted")

    fun rejectOrder(bookingId: Int) = updateOrderStatus(bookingId, "rejected")

    private fun updateOrderStatus(bookingId: Int, newStatus: String) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            repository.updateBookingStatus(bookingId, newStatus).fold(
                onSuccess = { loadDashboard(forceRefresh = true) },
                onFailure = { err ->
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Gagal memperbarui status pesanan"
                    )
                }
            )
        }
    }

    private fun applyFilter(
        bookings: List<BookingScheduleDto>,
        filter: WorkerOrderFilter
    ): List<WorkerOrderItem> {
        val matched = when (filter) {
            WorkerOrderFilter.UPCOMING -> bookings.filter {
                it.status.equals("accepted", ignoreCase = true)
            }
            WorkerOrderFilter.NEED_APPROVED -> bookings.filter {
                it.status.equals("pending", ignoreCase = true)
            }
            WorkerOrderFilter.FINISHED -> bookings.filter {
                it.status.equals("completed", ignoreCase = true)
            }
            WorkerOrderFilter.CANCELLED -> bookings.filter {
                it.status.equals("cancelled", ignoreCase = true)
            }
            WorkerOrderFilter.REJECTED -> bookings.filter {
                it.status.equals("rejected", ignoreCase = true)
            }
        }
        return matched.map { it.toOrderItem() }
    }

    private fun BookingScheduleDto.toOrderItem(): WorkerOrderItem {
        val formattedDate = runCatching {
            LocalDate.parse(bookingDate).format(displayDateFormatter)
        }.getOrDefault(bookingDate)

        return WorkerOrderItem(
            id = bookingId,
            title = "Pesanan #$bookingId",
            priceText = rupiahFormat.format(price),
            distanceText = if (latitude != null && longitude != null) "Di area layanan" else "-",
            locationText = serviceAddress ?: "Alamat belum tersedia",
            scheduleText = "$formattedDate, ${startTime.take(5)} - ${endTime.take(5)}",
            status = status
        )
    }

    companion object {
        fun factory(
            repository: WorkerHomeRepository = WorkerHomeRepository(),
            fallbackName: String = "Worker"
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                WorkerHomeViewModel(repository, fallbackName) as T
        }
    }
}