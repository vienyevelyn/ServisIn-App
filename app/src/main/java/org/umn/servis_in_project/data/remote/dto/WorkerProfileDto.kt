
package org.umn.servis_in_project.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WorkerProfileDto(
    @SerialName("worker_id")
    val workerId: Int,

    @SerialName("user_id")
    val userId: String? = null,

    @SerialName("category")
    val categoryId: Int? = null,

    @SerialName("hourly_pay")
    val hourlyPay: Double? = null,

    @SerialName("rating")
    val rating: Float = 0f,

    @SerialName("description")
    val description: String? = null,

    @SerialName("work_experience")
    val workExperience: Int? = null,

    // Joined userProfile table
    @SerialName("userProfile")
    val userProfile: UserProfileDto? = null,

    // Joined workerSkill table
    @SerialName("workerSkill")
    val workerSkills: List<WorkerSkillDto> = emptyList()
)

@Serializable
data class WorkerSkillDto(
    @SerialName("worker_id")
    val workerId: Int? = null,

    @SerialName("skill_id")
    val skillId: Int? = null,

    // Joined skill table
    @SerialName("skill")
    val skill: SkillDto? = null
)

@Serializable
data class SkillDto(
    @SerialName("skill_id")
    val skillId: Int,

    @SerialName("name")
    val name: String
)

@Serializable
data class WorkerCardData(
    val worker: WorkerProfileDto,
    val name: String,
    val pictureUrl: String? = null,
    val skills: List<String> = emptyList()
)
