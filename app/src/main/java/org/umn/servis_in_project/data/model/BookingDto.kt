package org.umn.servis_in_project.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WorkerScheduleDto(
    @SerialName("schedule_id")
    val scheduleId: Int,

    @SerialName("day_of_week")
    val dayOfWeek: Int,

    @SerialName("start_time")
    val startTime: String,

    @SerialName("end_time")
    val endTime: String,

    @SerialName("is_available")
    val isAvailable: Boolean,

    @SerialName("worker_id")
    val workerId: Int
)

@Serializable
data class WorkerHourlyPayDto(
    @SerialName("hourly_pay")
    val hourlyPay: Double
)

@Serializable
data class BookingIdDto(
    @SerialName("booking_id")
    val bookingId: Int
)
