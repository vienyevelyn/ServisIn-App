package org.umn.servis_in_app.data.model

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

@Serializable
data class UserLocationDto(
    @SerialName("location_id")
    val locationId: Int,
    val name: String? = null,
    @SerialName("user_id")
    val userId: String? = null
)

@Serializable
data class CategoryDto(
    @SerialName("category_id")
    val categoryId: Int,
    val name: String
)

@Serializable
data class SkillDto(
    @SerialName("skill_id") val skillId: Int,
    val name: String
)

@Serializable
data class WorkerSkillJoinDto(
    @SerialName("skill_id") val skillId: Int,
    val skill: SkillDto? = null
)

@Serializable
data class WorkerProfileDto(
    @SerialName("worker_id") val workerId: Int,
    @SerialName("hourly_pay") val hourlyPay: Double? = null,
    val rating: Float? = null,
    val description: String? = null,
    @SerialName("user_id") val userId: String? = null,
    val category: Int? = null,
    @SerialName("userProfile") val userProfile: UserProfileDto? = null,
    @SerialName("workerSkill") val workerSkills: List<WorkerSkillJoinDto> = emptyList(),
    @SerialName("work_experience") val workerExperience: Int? = null
)