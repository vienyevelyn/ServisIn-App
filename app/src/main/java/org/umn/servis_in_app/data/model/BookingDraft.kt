package org.umn.servis_in_app.data.model

import android.net.Uri

data class BookingDraft(
    val workerId: Int,
    val bookingDate: String,
    val startTime: String,
    val durationHours: Int,
    val negotiatedFare: Long,
    val address: String,
    val latitude: Double?,
    val longitude: Double?,
    val notes: String,
    val photoUrl: String? = null,
    val photoUri: Uri? = null
)
