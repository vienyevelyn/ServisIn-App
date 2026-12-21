package org.umn.servis_in_project.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import org.umn.servis_in_project.data.local.entity.UserLocationEntity

@Dao
interface UserLocationDao {
    @Query("SELECT * FROM user_locations WHERE userId = :userId ORDER BY locationId ASC")
    suspend fun getLocationsForUser(userId: String): List<UserLocationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<UserLocationEntity>)

    @Query("DELETE FROM user_locations WHERE userId = :userId")
    suspend fun clearForUser(userId: String)

    @Transaction
    suspend fun replaceForUser(userId: String, items: List<UserLocationEntity>) {
        clearForUser(userId)
        if (items.isNotEmpty()) {
            upsertAll(items)
        }
    }
}
