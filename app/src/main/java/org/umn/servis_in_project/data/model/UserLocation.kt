package org.umn.servis_in_project.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserLocation(
    @SerialName("location_id")
    val locationId: Int,
    val name: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,

    @SerialName("user_id")
    val userId: String
)
