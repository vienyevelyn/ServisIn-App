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
import org.umn.servis_in_project.data.repository.WorkerRepository
import org.umn.servis_in_project.di.SupabaseModule
import java.util.concurrent.TimeUnit

class WorkerPrefetchWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val db = ServisInDatabase.getInstance(applicationContext)
        val repository = WorkerRepository(
            workerCacheDao = db.workerCacheDao(),
            supabase = SupabaseModule.client
        )
        val authRepository = AuthRepository()

        val userId = authRepository.currentUserIdOrNull()
        val location = authRepository.getCurrentUserLocation().getOrNull()

        return repository.refreshWorkers(
            categoryId = null,
            userId = userId,
            latitude = location?.latitude,
            longitude = location?.longitude,
            allowEmptyOverwrite = false
        ).fold(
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
                    ExistingWorkPolicy.KEEP,
                    request
                )
        }
    }
}