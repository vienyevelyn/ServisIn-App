package org.umn.servis_in_project.data.repository

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import org.umn.servis_in_project.data.UserSessionStore
import org.umn.servis_in_project.data.local.dao.OrderCacheDao
import org.umn.servis_in_project.data.local.entity.CachedOrderEntity
import org.umn.servis_in_project.data.local.entity.PendingBookingEntity
import org.umn.servis_in_project.data.model.BookingWithWorker
import org.umn.servis_in_project.data.model.TransactionDto
import org.umn.servis_in_project.data.model.Worker
import org.umn.servis_in_project.data.remote.dto.BookingScheduleDto
import org.umn.servis_in_project.data.remote.dto.WorkerProfileDto

class OrderRepository(
    private val supabase: SupabaseClient,
    private val orderCacheDao: OrderCacheDao? = null
) {
    private fun currentUserId(): String? =
        supabase.auth.currentUserOrNull()?.id ?: UserSessionStore.profile.value?.userId

    suspend fun getMyBookings(): Result<List<BookingScheduleDto>> {
        return runCatching {
            val userId = currentUserId()
                ?: error("No active user session")

            supabase
                .from("bookingSchedule")
                .select {
                    filter {
                        eq("user_id", userId)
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
            val userId = currentUserId()
                ?: error("No active user session")

            val localPending = orderCacheDao
                ?.getPendingBookingsForUser(userId)
                .orEmpty()
                .map { it.toBookingWithWorker() }

            try {
                val bookings = getMyBookings().getOrThrow()

                val workerIds = bookings
                    .map { it.workerId }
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

                val remoteItems = bookings.map { booking ->
                    val resolvedName = workersById[booking.workerId]?.name
                        ?: "Lookup failed (id=${booking.workerId})"

                    BookingWithWorker(booking = booking, workerName = resolvedName)
                }

                // Cache remote orders + transactions locally for offline viewing
                if (orderCacheDao != null) {
                    val txByBookingId = coroutineScope {
                        bookings.map { b ->
                            async {
                                b.bookingId to getTransactionForBookingRemote(b.bookingId).getOrNull()
                            }
                        }.awaitAll().toMap()
                    }
                    val entities = remoteItems.map { item ->
                        val b = item.booking
                        val tx = txByBookingId[b.bookingId]
                        CachedOrderEntity(
                            bookingId = b.bookingId,
                            userId = userId,
                            workerId = b.workerId,
                            workerName = item.workerName,
                            bookingDate = b.bookingDate,
                            startTime = b.startTime,
                            endTime = b.endTime,
                            status = b.status,
                            price = b.price,
                            photo = b.photo,
                            serviceAddress = b.serviceAddress,
                            latitude = b.latitude,
                            longitude = b.longitude,
                            paymentAmount = tx?.amount,
                            paymentMethod = tx?.paymentMethod,
                            promoId = tx?.promoId
                        )
                    }
                    orderCacheDao.replaceOrdersForUser(userId, entities)
                }

                localPending + remoteItems
            } catch (remoteError: Exception) {
                if (orderCacheDao == null) throw remoteError
                val cached = orderCacheDao.getCachedOrdersForUser(userId)
                    .map { it.toBookingWithWorker() }
                localPending + cached
            }
        }
    }

    private suspend fun getTransactionForBookingRemote(bookingId: Int): Result<TransactionDto?> {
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

    suspend fun getTransactionForBooking(bookingId: Int): Result<TransactionDto?> {
        if (bookingId < 0) {
            return runCatching {
                val pending = orderCacheDao?.getPendingBookingByLocalId((-bookingId).toLong())
                pending?.let {
                    TransactionDto(
                        amount = it.finalAmount.toDouble(),
                        paymentMethod = it.paymentMethod,
                        bookingId = bookingId,
                        promoId = it.promoId
                    )
                }
            }
        }

        val remote = getTransactionForBookingRemote(bookingId)
        if (remote.isSuccess) return remote

        val cached = orderCacheDao?.getCachedOrderById(bookingId)
        if (cached != null && cached.paymentAmount != null && cached.paymentMethod != null) {
            return Result.success(
                TransactionDto(
                    amount = cached.paymentAmount,
                    paymentMethod = cached.paymentMethod,
                    bookingId = bookingId,
                    promoId = cached.promoId
                )
            )
        }
        return remote
    }

    private fun PendingBookingEntity.toBookingWithWorker(): BookingWithWorker {
        val mappedStatus = when (syncStatus) {
            PendingBookingEntity.SYNC_STATUS_REJECTED -> "rejected"
            else -> "pending"
        }
        return BookingWithWorker(
            booking = BookingScheduleDto(
                bookingId = -localId.toInt(),
                bookingDate = bookingDate,
                startTime = startTime,
                endTime = endTime,
                status = mappedStatus,
                price = totalPrice,
                workerId = workerId,
                userId = userId,
                photo = photoUriString,
                serviceAddress = address,
                latitude = latitude,
                longitude = longitude
            ),
            workerName = workerName
        )
    }

    private fun CachedOrderEntity.toBookingWithWorker(): BookingWithWorker {
        return BookingWithWorker(
            booking = BookingScheduleDto(
                bookingId = bookingId,
                bookingDate = bookingDate,
                startTime = startTime,
                endTime = endTime,
                status = status,
                price = price,
                workerId = workerId,
                userId = userId,
                photo = photo,
                serviceAddress = serviceAddress,
                latitude = latitude,
                longitude = longitude
            ),
            workerName = workerName
        )
    }
}
