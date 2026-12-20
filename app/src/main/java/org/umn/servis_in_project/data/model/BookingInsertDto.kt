package org.umn.servis_in_project.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BookingInsertDto(
    @SerialName("booking_date")
    val bookingDate: String,

    @SerialName("start_time")
    val startTime: String,

    @SerialName("end_time")
    val endTime: String,

    @SerialName("price")
    val price: Double,

    @SerialName("worker_id")
    val workerId: Int,

    @SerialName("user_id")
    val userId: String,

    @SerialName("photo")
    val photo: String? = null,

    @SerialName("service_address")
    val serviceAddress: String,

    @SerialName("latitude")
    val latitude: Double?,

    @SerialName("longitude")
    val longitude: Double?
)
