package org.umn.servis_in_app.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.umn.servis_in_app.data.model.GeocodingResult
import org.umn.servis_in_app.data.model.UserLocation
import org.umn.servis_in_app.data.remote.NominatimService
import org.umn.servis_in_app.data.repository.BookingRepository
import org.umn.servis_in_app.data.repository.LocationRepository
import org.umn.servis_in_app.data.repository.TimeSlot
import org.umn.servis_in_app.di.SupabaseModule
import java.time.LocalDate
import io.github.jan.supabase.gotrue.auth
import org.umn.servis_in_app.data.model.BookingInsertDto
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class BookingViewModel : ViewModel() {
    val bookingRepository = BookingRepository(
        supabase = SupabaseModule.client
    )

    val _timeSlots =
        MutableStateFlow<List<TimeSlot>>(emptyList())

    val timeSlots: StateFlow<List<TimeSlot>> =
        _timeSlots.asStateFlow()

    val _isLoadingSlots = MutableStateFlow(false)

    val isLoadingSlots: StateFlow<Boolean> =
        _isLoadingSlots.asStateFlow()

    val _availabilityError = MutableStateFlow<String?>(null)

    val availabilityError: StateFlow<String?> =
        _availabilityError.asStateFlow()

    val repository = LocationRepository()
    val _locations =
        MutableStateFlow<List<UserLocation>>(emptyList())
    val locations: StateFlow<List<UserLocation>> =
        _locations.asStateFlow()
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> =
        _isLoading.asStateFlow()
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> =
        _error.asStateFlow()

    //load from supabase
    fun loadLocations() {
        viewModelScope.launch {

            _isLoading.value = true
            _error.value = null

            repository.getUserLocations()
                .onSuccess { result ->
                    _locations.value = result
                }
                .onFailure { exception ->
                    _error.value = exception.message
                }

            _isLoading.value = false
        }
    }


    fun loadAvailableTimeSlots(
        workerId: Int,
        date: LocalDate,
        durationHours: Int
    ) {
        viewModelScope.launch {
            _isLoadingSlots.value = true
            _availabilityError.value = null
            _timeSlots.value = emptyList()

            try {
                bookingRepository.getAvailableTimeSlots(
                    workerId = workerId,
                    date = date,
                    durationHours = durationHours
                )
                    .onSuccess { slots ->
                        _timeSlots.value = slots
                    }
                    .onFailure { exception ->
                        _availabilityError.value =
                            exception.message ?: "Failed to load available times."
                    }

            } catch (e: Exception) {
                _availabilityError.value =
                    e.message ?: "Something went wrong while loading available times."
            } finally {
                _isLoadingSlots.value = false
            }
        }
    }


    private val _workerHourlyPay = MutableStateFlow<Double?>(null)
    val workerHourlyPay = _workerHourlyPay.asStateFlow()
    private val _hourlyPayError = MutableStateFlow<String?>(null)
    val hourlyPayError = _hourlyPayError.asStateFlow()

    private val _isLoadingHourlyPay = MutableStateFlow(false)
    val isLoadingHourlyPay = _isLoadingHourlyPay.asStateFlow()

    fun loadWorkerHourlyPay(workerId: Int) {
        viewModelScope.launch {
            _isLoadingHourlyPay.value = true
            _hourlyPayError.value = null

            try {
                bookingRepository.getWorkerHourlyPay(workerId)
                    .onSuccess { pay ->
                        _workerHourlyPay.value = pay
                    }
                    .onFailure { exception ->
                        _hourlyPayError.value = exception.message
                        println("Hourly pay error: ${exception.stackTraceToString()}")
                    }
            } finally {
                _isLoadingHourlyPay.value = false
            }
        }
    }

    // load from nominatim
    val nominatimService = NominatimService()
    val _searchResult = MutableStateFlow<GeocodingResult?>(null)
    val searchResult = _searchResult.asStateFlow()
    val _isSearching = MutableStateFlow(false)
    val isSearching = _isSearching.asStateFlow()
    var searchJob: Job? = null

    fun searchAddress(query: String) {
        searchJob?.cancel()

        if (query.trim().length < 3) {
            _searchResult.value = null
            _isSearching.value = false
            return
        }

        searchJob = viewModelScope.launch {
            delay(1000)

            _isSearching.value = true
            _searchResult.value = null

            try {
                _searchResult.value =
                    nominatimService.searchAddress(query.trim())
            } catch (e: Exception) {
                _searchResult.value = null
            } finally {
                _isSearching.value = false
            }
        }
    }

    // BOOKING SUBMISSION
    private val _isSubmittingBooking = MutableStateFlow(false)
    val isSubmittingBooking = _isSubmittingBooking.asStateFlow()

    private val _bookingSubmissionError = MutableStateFlow<String?>(null)
    val bookingSubmissionError = _bookingSubmissionError.asStateFlow()

    private val _bookingSubmitted = MutableStateFlow(false)
    val bookingSubmitted = _bookingSubmitted.asStateFlow()

    fun submitBooking(
        workerId: Int,
        bookingDate: LocalDate,
        startTime: String,
        durationHours: Int,
        negotiatedFare: Long,
        photoUrl: String? = null
    ) {
        viewModelScope.launch {
            _isSubmittingBooking.value = true
            _bookingSubmissionError.value = null
            _bookingSubmitted.value = false

            try {
                // Get the currently logged-in user's ID
                val userId = SupabaseModule.client.auth
                    .currentUserOrNull()?.id
                    ?: throw Exception("Please log in before making a booking.")

                // Calculate the ending time
                require(durationHours in 1..4) {
                    "Invalid booking duration."
                }

                require(negotiatedFare >= 0L) {
                    "Booking price cannot be negative."
                }

                val start = LocalTime.parse(startTime)
                val end = start.plusHours(durationHours.toLong())

                val timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")

                // Prepare booking data
                val booking = BookingInsertDto(
                    bookingDate = bookingDate.toString(),
                    startTime = start.format(timeFormatter),
                    endTime = end.format(timeFormatter),
                    price = negotiatedFare.toDouble(),
                    workerId = workerId,
                    userId = userId,
                    photo = photoUrl
                )

                // Insert into Supabase
                bookingRepository.insertBooking(booking)
                    .onSuccess {
                        _bookingSubmitted.value = true
                    }
                    .onFailure { exception ->
                        _bookingSubmissionError.value =
                            exception.message ?: "Failed to submit booking."
                    }

            } catch (e: Exception) {
                _bookingSubmissionError.value =
                    e.message ?: "Something went wrong."
            } finally {
                _isSubmittingBooking.value = false
            }
        }
    }
}