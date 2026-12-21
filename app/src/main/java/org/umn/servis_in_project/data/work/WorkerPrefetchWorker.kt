package org.umn.servis_in_project.data.work

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import org.umn.servis_in_project.data.local.ServisInDatabase
import org.umn.servis_in_project.data.repository.AuthRepository
import org.umn.servis_in_project.data.repository.HomeRepository
import org.umn.servis_in_project.data.repository.LocationRepository
import org.umn.servis_in_project.data.repository.OrderRepository
import org.umn.servis_in_project.data.repository.WorkerRepository
import org.umn.servis_in_project.di.SupabaseModule
import java.util.concurrent.TimeUnit

class WorkerPrefetchWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val db = ServisInDatabase.getInstance(applicationContext)
        val workerRepository = WorkerRepository(
            workerCacheDao = db.workerCacheDao(),
            supabase = SupabaseModule.client
        )
        val homeRepository = HomeRepository(
            categoryDao = db.categoryDao(),
            promoCodeDao = db.promoCodeDao(),
            supabase = SupabaseModule.client
        )
        val orderRepository = OrderRepository(
            supabase = SupabaseModule.client,
            orderCacheDao = db.orderCacheDao()
        )
        val authRepository = AuthRepository()

        homeRepository.refreshCategories()
        homeRepository.refreshPromoVouchers()

        val userId = authRepository.currentUserIdOrNull()
        val location = authRepository.getCurrentUserLocation().getOrNull()

        val workersResult = workerRepository.refreshWorkers(
            categoryId = null,
            userId = userId,
            latitude = location?.latitude,
            longitude = location?.longitude,
            allowEmptyOverwrite = false
        )
        workerRepository.prefetchAllWorkerDetails()

        if (userId != null) {
            LocationRepository(db.userLocationDao()).getUserLocations()
            BookingSyncWorker.syncPendingBookings(applicationContext)
            orderRepository.getMyBookingsWithWorkers()
        }

        return workersResult.fold(
            onSuccess = { Result.success() },
            onFailure = {
                if (runAttemptCount < 3) Result.retry() else Result.failure()
            }
        )
    }

    companion object {
        private const val UNIQUE_WORK_NAME = "prefetch_all_workers"

        fun enqueue(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val request = OneTimeWorkRequestBuilder<WorkerPrefetchWorker>()
                .setConstraints(constraints)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
                .build()

            WorkManager.getInstance(context.applicationContext)
                .enqueueUniqueWork(
                    UNIQUE_WORK_NAME,
                    ExistingWorkPolicy.REPLACE,
                    request
                )
        }
    }
}
