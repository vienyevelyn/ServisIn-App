package org.umn.servis_in_project.data.repository

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.storage.storage
import org.umn.servis_in_project.data.model.BookingIdDto
import org.umn.servis_in_project.data.model.BookingInsertDto
import org.umn.servis_in_project.data.model.BookingPhotoUpdateDto
import org.umn.servis_in_project.data.model.TransactionInsertDto
import org.umn.servis_in_project.data.model.WorkerHourlyPayDto
import org.umn.servis_in_project.data.model.WorkerScheduleDto
import org.umn.servis_in_project.data.remote.dto.BookingScheduleDto
import java.time.LocalDate
import java.time.LocalTime

data class TimeSlot(
    val startTime: String,
    val endTime: String,
    val isAvailable: Boolean
)

class BookingRepository(val supabase: SupabaseClient) {
    suspend fun getWorkerSchedule(
        workerId: Int,
        dayOfWeek: Int
    ): List<WorkerScheduleDto> {

        return supabase
            .from("workerSchedule")
            .select {
                filter {
                    eq("worker_id", workerId)
                }
            }
            .decodeList<WorkerScheduleDto>()
    }

    suspend fun getExistingBookings(
        workerId: Int,
        date: LocalDate
    ): List<BookingScheduleDto> {

        return supabase
            .from("bookingSchedule")
            .select {
                filter {
                    eq("worker_id", workerId)
                    eq("booking_date", date.toString())
                }
            }
            .decodeList<BookingScheduleDto>()
    }

    suspend fun insertBooking(
        booking: BookingInsertDto
    ): Result<Int> {
        return runCatching {
            supabase
                .from("bookingSchedule")
                .insert(booking) {
                    select(Columns.list("booking_id"))
                }
                .decodeSingle<BookingIdDto>()
                .bookingId
        }
    }

    suspend fun insertTransaction(
        transaction: TransactionInsertDto
    ): Result<Unit> {
        return runCatching {
            supabase
                .from("transactions")
                .insert(transaction)
        }
    }

    suspend fun getAvailableTimeSlots(
        workerId: Int,
        date: LocalDate,
        durationHours: Int
    ): Result<List<TimeSlot>> {

        return runCatching {

            require(durationHours in 1..4) {
                "Duration must be between 1 and 4 hours."
            }

            // Sunday = 0, Monday = 1, ..., Saturday = 6.
            val dayOfWeek = date.dayOfWeek.value % 7

            val schedules = getWorkerSchedule(workerId, dayOfWeek)
                .filter { it.dayOfWeek == dayOfWeek && it.isAvailable }

            val bookings = getExistingBookings(workerId, date)
                .filter {
                    it.status.equals("pending", ignoreCase = true) ||
                        it.status.equals("accepted", ignoreCase = true)
                }

            val slots = mutableListOf<TimeSlot>()

            for (schedule in schedules) {

                val workStart = LocalTime.parse(schedule.startTime.take(8))
                val workEnd = LocalTime.parse(schedule.endTime.take(8))

                var slotStart = workStart

                while (true) {

                    val slotEnd = slotStart.plusHours(durationHours.toLong())

                    if (slotEnd.isAfter(workEnd)) break

                    val hasConflict = bookings.any { booking ->

                        val bookingStart =
                            LocalTime.parse(booking.startTime.take(8))

                        val bookingEnd =
                            LocalTime.parse(booking.endTime.take(8))

                        slotStart.isBefore(bookingEnd) &&
                                slotEnd.isAfter(bookingStart)
                    }

                    slots.add(
                        TimeSlot(
                            startTime = slotStart.toString().take(5),
                            endTime = slotEnd.toString().take(5),
                            isAvailable = !hasConflict
                        )
                    )

                    slotStart = slotStart.plusHours(1)
                }
            }

            slots.distinctBy { it.startTime }
                .sortedBy { it.startTime }
        }
    }

    suspend fun hasSlotConflict(
        workerId: Int,
        date: LocalDate,
        startTime: String,
        durationHours: Int
    ): Boolean {
        val slotStart = LocalTime.parse(startTime.take(8))
        val slotEnd = slotStart.plusHours(durationHours.toLong())
        val bookings = getExistingBookings(workerId, date)
            .filter {
                it.status.equals("pending", ignoreCase = true) ||
                    it.status.equals("accepted", ignoreCase = true)
            }
        return bookings.any { booking ->
            val bookingStart = LocalTime.parse(booking.startTime.take(8))
            val bookingEnd = LocalTime.parse(booking.endTime.take(8))
            slotStart.isBefore(bookingEnd) && slotEnd.isAfter(bookingStart)
        }
    }

    suspend fun getWorkerHourlyPay(workerId: Int): Result<Double> {
        return runCatching {
            supabase.from("workerProfile")
                .select(columns = Columns.list("hourly_pay")) {
                    filter {
                        eq("worker_id", workerId)
                    }
                }
                .decodeSingle<WorkerHourlyPayDto>()
                .hourlyPay
        }
    }

    suspend fun uploadBookingPhoto(
        path: String,
        imageBytes: ByteArray
    ) {
        supabase.storage
            .from("booking-photo")
            .upload(path, imageBytes)
    }

    suspend fun updateBookingPhoto(
        bookingId: Int,
        photoPath: String
    ) {
        supabase
            .from("bookingSchedule")
            .update(
                BookingPhotoUpdateDto(photo = photoPath)
            ) {
                filter {
                    eq("booking_id", bookingId)
                }
            }
    }
}
