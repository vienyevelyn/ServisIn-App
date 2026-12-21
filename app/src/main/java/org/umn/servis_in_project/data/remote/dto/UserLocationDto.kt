package org.umn.servis_in_project.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserLocationDto(
    @SerialName("user_id")
    val userId: String,
    val latitude: Double,
    val longitude: Double,
    val address: String,
    val name: String,
    @SerialName("detail") val detail: String? = null
)