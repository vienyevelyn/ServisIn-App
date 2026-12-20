package org.umn.servis_in_project.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BookingScheduleDto(
    @SerialName("booking_id") val bookingId: Int,
    @SerialName("booking_date") val bookingDate: String,
    @SerialName("start_time") val startTime: String,
    @SerialName("end_time") val endTime: String,
    val status: String,
    val price: Double = 0.0,
    @SerialName("worker_id") val workerId: Int,
    @SerialName("user_id") val userId: String,
    val photo: String? = null,
    @SerialName("service_address") val serviceAddress: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null
)

@Serializable
data class WorkerAreaJoinDto(
    @SerialName("worker_id") val workerId: Int,
    @SerialName("area_id") val areaId: Int,
    @SerialName("serviceArea") val serviceArea: ServiceAreaNameDto? = null
)

@Serializable
data class ServiceAreaNameDto(
    val name: String
)