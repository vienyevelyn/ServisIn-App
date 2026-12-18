package org.umn.servis_in_project.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserProfileDto(
    @SerialName("user_id")
    val userId: String,
    val name: String? = null,
    val phone: String? = null,
    @SerialName("user_role")
    val userRole: String? = null,
    val picture: String? = null
)