package org.umn.servis_in_project.data.model

import kotlinx.serialization.Serializable

@Serializable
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
    val photoUri: String? = null
)
