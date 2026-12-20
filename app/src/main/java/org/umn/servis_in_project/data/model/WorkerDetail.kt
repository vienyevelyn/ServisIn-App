package org.umn.servis_in_project.data.model

import androidx.annotation.DrawableRes

data class WorkerDetail(
    val id: String,
    val name: String,
    val hourlyPay: Double,
    val rating: Double,
    val description: String,
    val skills: List<String> = emptyList(),
    val workExperience: Int? = null,
    val photoUrl: String? = null,

    @DrawableRes val photoRes: Int? = null
)
