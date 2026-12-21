package org.umn.servis_in_project.data.work

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import io.github.jan.supabase.gotrue.auth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.umn.servis_in_project.data.local.ServisInDatabase
import org.umn.servis_in_project.data.local.entity.PendingBookingEntity
import org.umn.servis_in_project.data.model.BookingInsertDto
import org.umn.servis_in_project.data.model.TransactionInsertDto
import org.umn.servis_in_project.data.repository.BookingRepository
import org.umn.servis_in_project.di.SupabaseModule
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID
import java.util.concurrent.TimeUnit

class BookingSyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val succeeded = syncPendingBookings(applicationContext)
        return if (succeeded) {
            Result.success()
        } else if (runAttemptCount < 5) {
            Result.retry()
        } else {
            Result.failure()
        }
    }

    companion object {
        private const val UNIQUE_WORK_NAME = "sync_pending_bookings"
        private const val TAG = "BookingSyncWorker"

        fun enqueue(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val request = OneTimeWorkRequestBuilder<BookingSyncWorker>()
                .setConstraints(constraints)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.SECONDS)
                .build()

            WorkManager.getInstance(context.applicationContext)
                .enqueueUniqueWork(
                    UNIQUE_WORK_NAME,
                    ExistingWorkPolicy.REPLACE,
                    request
                )
        }

        /**
         * Syncs all queued offline bookings with Supabase.
         * Returns true if all queued items were processed (synced or marked rejected),
         * or false if a transient/network error prevented syncing.
         */
        suspend fun syncPendingBookings(context: Context): Boolean = withContext(Dispatchers.IO) {
            val db = ServisInDatabase.getInstance(context.applicationContext)
            val dao = db.orderCacheDao()
            val queued = dao.getQueuedBookings()
            if (queued.isEmpty()) return@withContext true

            val bookingRepository = BookingRepository(SupabaseModule.client)
            runCatching { SupabaseModule.client.auth.awaitInitialization() }
            val activeUserId = SupabaseModule.client.auth.currentUserOrNull()?.id
            if (activeUserId == null) {
                Log.w(TAG, "No authenticated Supabase session; deferring booking sync")
                return@withContext false
            }

            var allProcessed = true

            for (item in queued) {
                if (item.userId != activeUserId) {
                    Log.d(TAG, "Skipping queued booking ${item.localId} for different user ${item.userId}")
                    continue
                }
                try {
                    val date = LocalDate.parse(item.bookingDate)
                    val slotStart = LocalTime.parse(item.startTime.take(8))
                    val slotEnd = LocalTime.parse(item.endTime.take(8))

                    val existingBookings = bookingRepository.getExistingBookings(item.workerId, date)
                        .filter {
                            it.status.equals("pending", ignoreCase = true) ||
                                it.status.equals("accepted", ignoreCase = true)
                        }

                    val hasConflict = existingBookings.any { existing ->
                        val existingStart = LocalTime.parse(existing.startTime.take(8))
                        val existingEnd = LocalTime.parse(existing.endTime.take(8))
                        slotStart.isBefore(existingEnd) && slotEnd.isAfter(existingStart)
                    }

                    if (hasConflict) {
                        dao.updatePendingBooking(
                            item.copy(
                                syncStatus = PendingBookingEntity.SYNC_STATUS_REJECTED,
                                errorMessage = "Slot already booked by another user."
                            )
                        )
                        Log.d(TAG, "Queued booking ${item.localId} rejected due to slot conflict")
                        continue
                    }

                    val effectiveUserId = activeUserId ?: item.userId
                    val bookingDto = BookingInsertDto(
                        bookingDate = item.bookingDate,
                        startTime = item.startTime,
                        endTime = item.endTime,
                        price = item.totalPrice,
                        workerId = item.workerId,
                        userId = effectiveUserId,
                        photo = null,
                        serviceAddress = item.address,
                        latitude = item.latitude,
                        longitude = item.longitude
                    )

                    val bookingId = bookingRepository.insertBooking(bookingDto).getOrThrow()

                    if (!item.photoUriString.isNullOrBlank()) {
                        val photoUri = Uri.parse(item.photoUriString)
                        val imageBytes = context.applicationContext.contentResolver
                            .openInputStream(photoUri)
                            ?.use { it.readBytes() }
                        if (imageBytes != null && imageBytes.isNotEmpty()) {
                            val photoPath = "$effectiveUserId/booking_${bookingId}_${UUID.randomUUID()}.jpg"
                            bookingRepository.uploadBookingPhoto(photoPath, imageBytes)
                            bookingRepository.updateBookingPhoto(bookingId, photoPath)
                        }
                    }

                    val transaction = TransactionInsertDto(
                        amount = item.finalAmount.toDouble(),
                        paymentMethod = item.paymentMethod,
                        bookingId = bookingId,
                        promoId = item.promoId
                    )
                    bookingRepository.insertTransaction(transaction).getOrThrow()

                    dao.deletePendingBooking(item.localId)
                    Log.d(TAG, "Queued booking ${item.localId} synced as booking $bookingId")
                } catch (e: Exception) {
                    Log.w(TAG, "Failed to sync queued booking ${item.localId}", e)
                    allProcessed = false
                }
            }

            allProcessed
        }
    }
}
