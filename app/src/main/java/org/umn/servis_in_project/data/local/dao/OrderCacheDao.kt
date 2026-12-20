package org.umn.servis_in_project.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import org.umn.servis_in_project.data.local.entity.CachedOrderEntity
import org.umn.servis_in_project.data.local.entity.PendingBookingEntity

@Dao
interface OrderCacheDao {
    @Query("SELECT * FROM cached_orders WHERE userId = :userId ORDER BY bookingDate DESC, startTime DESC")
    suspend fun getCachedOrdersForUser(userId: String): List<CachedOrderEntity>

    @Query("SELECT * FROM cached_orders WHERE bookingId = :bookingId LIMIT 1")
    suspend fun getCachedOrderById(bookingId: Int): CachedOrderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOrders(orders: List<CachedOrderEntity>)

    @Query("DELETE FROM cached_orders WHERE userId = :userId")
    suspend fun clearOrdersForUser(userId: String)

    @Transaction
    suspend fun replaceOrdersForUser(userId: String, orders: List<CachedOrderEntity>) {
        clearOrdersForUser(userId)
        if (orders.isNotEmpty()) {
            upsertOrders(orders)
        }
    }

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPendingBooking(item: PendingBookingEntity): Long

    @Query("SELECT * FROM pending_bookings WHERE userId = :userId ORDER BY createdAt DESC")
    suspend fun getPendingBookingsForUser(userId: String): List<PendingBookingEntity>

    @Query("SELECT * FROM pending_bookings WHERE syncStatus = 'queued' ORDER BY createdAt ASC")
    suspend fun getQueuedBookings(): List<PendingBookingEntity>

    @Query("SELECT * FROM pending_bookings WHERE localId = :localId LIMIT 1")
    suspend fun getPendingBookingByLocalId(localId: Long): PendingBookingEntity?

    @Update
    suspend fun updatePendingBooking(item: PendingBookingEntity)

    @Query("DELETE FROM pending_bookings WHERE localId = :localId")
    suspend fun deletePendingBooking(localId: Long)
}
