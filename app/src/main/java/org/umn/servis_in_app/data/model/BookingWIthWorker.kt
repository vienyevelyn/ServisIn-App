package org.umn.servis_in_app.data.model

data class BookingWithWorker(
    val booking: BookingScheduleDto,
    val workerName: String
)