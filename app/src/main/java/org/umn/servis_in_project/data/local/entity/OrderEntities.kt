package org.umn.servis_in_project.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_orders")
data class CachedOrderEntity(
    @PrimaryKey val bookingId: Int,
    val userId: String,
    val workerId: Int,
    val workerName: String,
    val bookingDate: String,
    val startTime: String,
    val endTime: String,
    val status: String,
    val price: Double,
    val photo: String? = null,
    val serviceAddress: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val paymentAmount: Double? = null,
    val paymentMethod: String? = null,
    val promoId: Int? = null
)

@Entity(tableName = "pending_bookings")
data class PendingBookingEntity(
    @PrimaryKey(autoGenerate = true) val localId: Long = 0L,
    val userId: String,
    val workerId: Int,
    val workerName: String,
    val bookingDate: String,
    val startTime: String,
    val endTime: String,
    val durationHours: Int,
    val negotiatedFare: Long,
    val totalPrice: Double,
    val finalAmount: Long,
    val paymentMethod: String,
    val promoId: Int? = null,
    val address: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val photoUriString: String? = null,
    val syncStatus: String = SYNC_STATUS_QUEUED,
    val errorMessage: String? = null,
    val createdAt: Long = System.currentTimeMillis()
) {
    companion object {
        const val SYNC_STATUS_QUEUED = "queued"
        const val SYNC_STATUS_REJECTED = "rejected"
    }
}
