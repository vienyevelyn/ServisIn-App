package org.umn.servis_in_project.data.model

import org.umn.servis_in_project.data.remote.dto.BookingScheduleDto

data class BookingWithWorker(
    val booking: BookingScheduleDto,
    val workerName: String
)
