package org.umn.servis_in_project.data.repository


import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.umn.servis_in_project.di.SupabaseModule
import org.umn.servis_in_project.data.remote.dto.BookingScheduleDto
import org.umn.servis_in_project.data.remote.dto.UserProfileDto
import org.umn.servis_in_project.data.remote.dto.WorkerAreaJoinDto
import org.umn.servis_in_project.data.remote.dto.WorkerProfileDto

class WorkerHomeRepository {
    private val client = SupabaseModule.client

    suspend fun getCurrentUserId(): String? = withContext(Dispatchers.IO) {
        client.auth.currentUserOrNull()?.id
    }

    suspend fun getUserProfile(userId: String): Result<UserProfileDto> = withContext(Dispatchers.IO) {
        runCatching {
            client.from("userProfile")
                .select {
                    filter {
                        eq("user_id", userId)
                    }
                }
                .decodeSingle<UserProfileDto>()
        }
    }

    suspend fun getWorkerProfileByUserId(userId: String): Result<WorkerProfileDto> = withContext(Dispatchers.IO) {
        runCatching {
            client.from("workerProfile")
                .select {
                    filter {
                        eq("user_id", userId)
                    }
                }
                .decodeSingle<WorkerProfileDto>()
        }
    }

    suspend fun getWorkerAreaNames(workerId: Int): Result<List<String>> = withContext(Dispatchers.IO) {
        runCatching {
            val rows = client.from("workerArea")
                .select(Columns.raw("worker_id, area_id, serviceArea(name)")) {
                    filter {
                        eq("worker_id", workerId)
                    }
                }
                .decodeList<WorkerAreaJoinDto>()

            rows.mapNotNull { it.serviceArea?.name }.distinct()
        }
    }

    suspend fun getWorkerBookings(workerId: Int): Result<List<BookingScheduleDto>> = withContext(Dispatchers.IO) {
        runCatching {
            client.from("bookingSchedule")
                .select {
                    filter {
                        eq("worker_id", workerId)
                    }
                    order("booking_date", Order.ASCENDING)
                    order("start_time", Order.ASCENDING)
                }
                .decodeList<BookingScheduleDto>()
        }
    }

    suspend fun updateBookingStatus(bookingId: Int, newStatus: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            client.from("bookingSchedule")
                .update({
                    set("status", newStatus)
                }) {
                    filter {
                        eq("booking_id", bookingId)
                    }
                }
            Unit
        }
    }
}