package org.umn.servis_in_app.data.repository

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import org.umn.servis_in_app.data.model.BookingScheduleDto
import org.umn.servis_in_app.data.model.BookingWithWorker
import org.umn.servis_in_app.data.model.Worker
import io.github.jan.supabase.postgrest.query.Columns
import org.umn.servis_in_app.data.model.WorkerProfileDto
import org.umn.servis_in_app.data.model.TransactionDto

class OrderRepository(
    private val supabase: SupabaseClient
) {
    suspend fun getMyBookings(): Result<List<BookingScheduleDto>> {
        return runCatching {
            val user = supabase.auth.currentUserOrNull()
                ?: error("No active user session")

            supabase
                .from("bookingSchedule")
                .select {
                    filter {
                        eq("user_id", user.id)
                    }
                }
                .decodeList<BookingScheduleDto>()
        }
    }

    suspend fun getWorkerById(workerId: Int): Result<Worker> {
        return runCatching {

            val workerProfile = supabase
                .from("workerProfile")
                .select(Columns.raw("worker_id, user_id")) {
                    filter {
                        eq("worker_id", workerId)
                    }
                }
                .decodeSingle<WorkerProfileDto>()

            val userId = workerProfile.userId
                ?: error("Worker $workerId has no associated user_id")

            return@runCatching supabase
                .from("userProfile")
                .select(Columns.raw("user_id, name")) {
                    filter {
                        eq("user_id", userId)
                    }
                }
                .decodeSingle<Worker>()
        }
    }

    suspend fun getMyBookingsWithWorkers(): Result<List<BookingWithWorker>> {
        return runCatching {
            val bookings = getMyBookings().getOrThrow()
            if (bookings.isEmpty()) return@runCatching emptyList()

            val workerIds = bookings
                .mapNotNull { it.workerId }
                .distinct()

            val workersById: Map<Int, Worker> = coroutineScope {
                workerIds
                    .map { id ->
                        async<Pair<Int, Worker?>> {
                            val result = getWorkerById(id)

                            if (result.isFailure) {
                                android.util.Log.e(
                                    "OrderRepository",
                                    "Failed to retrieve worker ID: $id",
                                    result.exceptionOrNull()
                                )
                            }

                            id to result.getOrNull()
                        }
                    }
                    .awaitAll()
                    .mapNotNull { pair ->
                        val (id, worker) = pair
                        worker?.let { id to it }
                    }
                    .toMap()
            }

            bookings.map { booking ->
                val resolvedName = when {
                    booking.workerId == null -> "Unassigned (workerId null)"
                    else -> workersById[booking.workerId]?.name ?: "Lookup failed (id=${booking.workerId})"
                }

                BookingWithWorker(booking = booking, workerName = resolvedName)
            }
        }
    }

    suspend fun getTransactionForBooking(bookingId: Int): Result<TransactionDto?> {
        return runCatching {
            supabase
                .from("transactions")
                .select {
                    filter { eq("booking_id", bookingId) }
                }
                .decodeList<TransactionDto>()
                .firstOrNull()
        }
    }
}