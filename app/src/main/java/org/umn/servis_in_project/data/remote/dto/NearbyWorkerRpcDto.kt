package org.umn.servis_in_project.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NearbyWorkerRpcParams(
    @SerialName("p_category_id") val categoryId: Int? = null,
    @SerialName("p_user_id") val userId: String? = null,
    @SerialName("p_lat") val latitude: Double? = null,
    @SerialName("p_lng") val longitude: Double? = null
)

@Serializable
data class NearbyWorkerRpcDto(
    @SerialName("worker_id") val workerId: Int,
    @SerialName("category_id") val categoryId: Int,
    @SerialName("user_id") val userId: String,
    @SerialName("name") val name: String = "",
    @SerialName("picture") val picture: String? = null,
    @SerialName("rating") val rating: Float = 0f,
    @SerialName("hourly_pay") val hourlyPay: Double = 0.0,
    @SerialName("description") val description: String = "",
    @SerialName("work_experience") val workExperience: Short = 0,
    @SerialName("skills") val skills: List<String> = emptyList(),
    @SerialName("area_names") val areaNames: List<String> = emptyList()
)