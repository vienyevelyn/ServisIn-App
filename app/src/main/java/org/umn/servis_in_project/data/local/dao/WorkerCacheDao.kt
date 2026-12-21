package org.umn.servis_in_project.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow
import org.umn.servis_in_project.data.local.entity.WorkerCacheEntity

@Dao
interface WorkerCacheDao {
    @Query("SELECT * FROM worker_cards ORDER BY rating DESC, workerId ASC")
    fun observeAllWorkers(): Flow<List<WorkerCacheEntity>>

    @Query("SELECT * FROM worker_cards WHERE categoryId = :categoryId ORDER BY rating DESC, workerId ASC")
    fun observeWorkersByCategory(categoryId: Int): Flow<List<WorkerCacheEntity>>

    @Query("SELECT * FROM worker_cards WHERE workerId = :workerId LIMIT 1")
    suspend fun getWorkerById(workerId: Int): WorkerCacheEntity?

    @Query("SELECT * FROM worker_cards")
    suspend fun getAllOnce(): List<WorkerCacheEntity>

    @Query("UPDATE worker_cards SET hourlyPay = :hourlyPay WHERE workerId = :workerId")
    suspend fun updateHourlyPay(workerId: Int, hourlyPay: Double)

    @Query("UPDATE worker_cards SET hourlyPay = :hourlyPay, description = :description, workExperience = :workExperience WHERE workerId = :workerId")
    suspend fun updateWorkerDetails(
        workerId: Int,
        hourlyPay: Double,
        description: String?,
        workExperience: Int?
    )

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<WorkerCacheEntity>)

    @Query("DELETE FROM worker_cards")
    suspend fun clearAll()

    @Query("DELETE FROM worker_cards WHERE categoryId = :categoryId")
    suspend fun clearByCategory(categoryId: Int)

    @Transaction
    suspend fun replaceAll(items: List<WorkerCacheEntity>) {
        clearAll()
        upsertAll(items)
    }

    @Transaction
    suspend fun replaceByCategory(categoryId: Int, items: List<WorkerCacheEntity>) {
        clearByCategory(categoryId)
        upsertAll(items)
    }

    @Transaction
    suspend fun replaceCategory(categoryId: Int?, items: List<WorkerCacheEntity>) {
        if (categoryId == null) {
            clearAll()
        } else {
            clearByCategory(categoryId)
        }
        if (items.isNotEmpty()) {
            upsertAll(items)
        }
    }
}