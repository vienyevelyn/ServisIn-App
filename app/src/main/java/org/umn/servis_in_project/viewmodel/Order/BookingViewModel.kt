package org.umn.servis_in_project.viewmodel.Order

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.jan.supabase.gotrue.auth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.umn.servis_in_project.data.UserSessionStore
import org.umn.servis_in_project.data.local.ServisInDatabase
import org.umn.servis_in_project.data.local.entity.PendingBookingEntity
import org.umn.servis_in_project.data.model.BookingInsertDto
import org.umn.servis_in_project.data.model.GeocodingResult
import org.umn.servis_in_project.data.model.PaymentInfo
import org.umn.servis_in_project.data.model.TransactionInsertDto
import org.umn.servis_in_project.data.model.UserLocation
import org.umn.servis_in_project.data.remote.NominatimService
import org.umn.servis_in_project.data.repository.BookingRepository
import org.umn.servis_in_project.data.repository.LocationRepository
import org.umn.servis_in_project.data.repository.TimeSlot
import org.umn.servis_in_project.data.work.BookingSyncWorker
import org.umn.servis_in_project.di.SupabaseModule
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.UUID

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

    // load from supabase (with Room cache fallback)
    fun loadLocations(context: Context? = null) {
        viewModelScope.launch {

            _isLoading.value = true
            _error.value = null

            val locationRepo = if (context != null) {
                LocationRepository(
                    ServisInDatabase.getInstance(context.applicationContext).userLocationDao()
                )
            } else {
                repository
            }

            locationRepo.getUserLocations()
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
                        if (isNetworkError(exception)) {
                            _timeSlots.value = offlineFallbackSlots(durationHours)
                        } else {
                            _availabilityError.value =
                                exception.message ?: "Failed to load available times."
                        }
                    }

            } catch (e: Exception) {
                if (isNetworkError(e)) {
                    _timeSlots.value = offlineFallbackSlots(durationHours)
                } else {
                    _availabilityError.value =
                        e.message ?: "Something went wrong while loading available times."
                }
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

    fun loadWorkerHourlyPay(workerId: Int, context: Context? = null) {
        viewModelScope.launch {
            _isLoadingHourlyPay.value = true
            _hourlyPayError.value = null

            try {
                bookingRepository.getWorkerHourlyPay(workerId)
                    .onSuccess { pay ->
                        _workerHourlyPay.value = pay
                        if (context != null) {
                            withContext(Dispatchers.IO) {
                                ServisInDatabase.getInstance(context.applicationContext)
                                    .workerCacheDao()
                                    .updateHourlyPay(workerId, pay)
                            }
                        }
                    }
                    .onFailure { exception ->
                        if (isNetworkError(exception)) {
                            val cachedPay = if (context != null) {
                                withContext(Dispatchers.IO) {
                                    ServisInDatabase.getInstance(context.applicationContext)
                                        .workerCacheDao()
                                        .getWorkerById(workerId)
                                        ?.hourlyPay
                                }
                            } else {
                                null
                            }
                            _workerHourlyPay.value = cachedPay ?: 0.0
                        } else {
                            _hourlyPayError.value = exception.message
                            println("Hourly pay error: ${exception.stackTraceToString()}")
                        }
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
        context: Context,
        workerId: Int,
        bookingDate: LocalDate,
        startTime: String,
        durationHours: Int,
        negotiatedFare: Long,
        paymentMethod: String,
        finalAmount: Long,
        promoId: Int?,
        address: String,
        latitude: Double?,
        longitude: Double?,
        photoUri: Uri? = null
    ) {
        viewModelScope.launch {
            _isSubmittingBooking.value = true
            _bookingSubmissionError.value = null
            _bookingSubmitted.value = false

            val userId = SupabaseModule.client.auth.currentUserOrNull()?.id
                ?: UserSessionStore.profile.value?.userId

            try {
                if (userId == null) {
                    throw IllegalArgumentException("Please log in before making a booking.")
                }

                require(durationHours in 1..4) {
                    "Invalid booking duration."
                }
                require(negotiatedFare >= 0L) {
                    "Booking price cannot be negative."
                }
                val maxPayable = PaymentInfo(negotiatedFare).total
                require(finalAmount in 0L..maxPayable) {
                    "Invalid final payment amount."
                }
                require(paymentMethod in listOf("Credit", "Cash", "QRIS")) {
                    "Invalid payment method."
                }
                require(address.isNotBlank()) {
                    "Please select a service address."
                }
                require((latitude == null) == (longitude == null)) {
                    "Invalid location."
                }

                val start = LocalTime.parse(startTime)
                val end = start.plusHours(durationHours.toLong())
                val endTime = end.format(DateTimeFormatter.ofPattern("HH:mm:ss"))

                if (bookingRepository.hasSlotConflict(workerId, bookingDate, startTime, durationHours)) {
                    throw IllegalArgumentException(
                        "This time slot has already been booked by another user. Please choose another time."
                    )
                }

                val booking = BookingInsertDto(
                    bookingDate = bookingDate.toString(),
                    startTime = startTime,
                    endTime = endTime,
                    price = maxPayable.toDouble(),
                    workerId = workerId,
                    userId = userId,
                    photo = null,
                    serviceAddress = address,
                    latitude = latitude,
                    longitude = longitude
                )

                // STEP 1: Insert booking
                val bookingId = bookingRepository
                    .insertBooking(booking)
                    .getOrThrow()

                Log.d("BookingSubmit", "Booking inserted: $bookingId")

                // STEP 2: Upload optional photo
                if (photoUri != null) {
                    Log.d("BookingSubmit", "Starting photo upload")

                    val imageBytes = readPhotoBytes(
                        context.applicationContext,
                        photoUri
                    )

                    require(imageBytes.isNotEmpty()) {
                        "Selected photo is empty."
                    }

                    val photoPath =
                        "$userId/booking_${bookingId}_${UUID.randomUUID()}.jpg"

                    bookingRepository.uploadBookingPhoto(
                        path = photoPath,
                        imageBytes = imageBytes
                    )

                    Log.d("BookingSubmit", "Photo uploaded: $photoPath")

                    // STEP 3: Update booking photo path
                    bookingRepository.updateBookingPhoto(
                        bookingId = bookingId,
                        photoPath = photoPath
                    )

                    Log.d("BookingSubmit", "Booking photo path updated")
                }

                // STEP 4: Insert transaction
                val transaction = TransactionInsertDto(
                    amount = finalAmount.toDouble(),
                    paymentMethod = paymentMethod,
                    bookingId = bookingId,
                    promoId = promoId
                )

                Log.d("BookingSubmit", "Starting transaction insert")

                bookingRepository
                    .insertTransaction(transaction)
                    .getOrThrow()

                Log.d("BookingSubmit", "Transaction inserted successfully")

                // STEP 5: Everything succeeded
                _bookingSubmitted.value = true

            } catch (e: IllegalArgumentException) {
                _bookingSubmissionError.value = e.message ?: "Invalid booking details."
            } catch (e: Exception) {
                if (userId != null && isNetworkError(e)) {
                    Log.w("BookingSubmit", "Offline detected; queuing booking locally", e)
                    val start = LocalTime.parse(startTime)
                    val endTime = start.plusHours(durationHours.toLong())
                        .format(DateTimeFormatter.ofPattern("HH:mm:ss"))
                    val db = ServisInDatabase.getInstance(context.applicationContext)
                    val workerName = withContext(Dispatchers.IO) {
                        db.workerCacheDao().getWorkerById(workerId)?.name ?: "Worker #$workerId"
                    }
                    val maxPayable = PaymentInfo(negotiatedFare).total
                    withContext(Dispatchers.IO) {
                        db.orderCacheDao().insertPendingBooking(
                            PendingBookingEntity(
                                userId = userId,
                                workerId = workerId,
                                workerName = workerName,
                                bookingDate = bookingDate.toString(),
                                startTime = startTime,
                                endTime = endTime,
                                durationHours = durationHours,
                                negotiatedFare = negotiatedFare,
                                totalPrice = maxPayable.toDouble(),
                                finalAmount = finalAmount,
                                paymentMethod = paymentMethod,
                                promoId = promoId,
                                address = address,
                                latitude = latitude,
                                longitude = longitude,
                                photoUriString = photoUri?.toString(),
                                syncStatus = PendingBookingEntity.SYNC_STATUS_QUEUED
                            )
                        )
                    }
                    BookingSyncWorker.enqueue(context.applicationContext)
                    _bookingSubmitted.value = true
                } else {
                    Log.e(
                        "BookingSubmit",
                        "Booking submission failed",
                        e
                    )

                    _bookingSubmissionError.value =
                        e.message ?: "Failed to submit booking."
                }
            } finally {
                _isSubmittingBooking.value = false
            }
        }
    }

    suspend fun readPhotoBytes(
        context: Context,
        uri: Uri
    ): ByteArray = withContext(Dispatchers.IO) {

        context.contentResolver
            .openInputStream(uri)
            ?.use { it.readBytes() }
            ?: throw Exception("Unable to read selected photo.")
    }

    private fun isNetworkError(throwable: Throwable): Boolean {
        var current: Throwable? = throwable
        while (current != null) {
            if (current is UnknownHostException ||
                current is ConnectException ||
                current is SocketTimeoutException ||
                current is IOException
            ) {
                return true
            }
            val msg = current.message?.lowercase().orEmpty()
            if ("unable to resolve host" in msg ||
                "failed to connect" in msg ||
                "network" in msg ||
                "timeout" in msg ||
                "no address associated" in msg
            ) {
                return true
            }
            current = current.cause
        }
        return false
    }

    private fun offlineFallbackSlots(durationHours: Int): List<TimeSlot> {
        val slots = mutableListOf<TimeSlot>()
        val workEnd = LocalTime.of(17, 0)
        var current = LocalTime.of(8, 0)
        while (true) {
            val end = current.plusHours(durationHours.toLong())
            if (end.isAfter(workEnd)) break
            slots.add(
                TimeSlot(
                    startTime = current.toString().take(5),
                    endTime = end.toString().take(5),
                    isAvailable = true
                )
            )
            current = current.plusHours(1)
        }
        return slots
    }
}
