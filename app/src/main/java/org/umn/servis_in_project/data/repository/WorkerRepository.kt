package org.umn.servis_in_project.data.repository

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import org.umn.servis_in_project.data.remote.dto.SkillDto
import org.umn.servis_in_project.data.remote.dto.UserProfileDto
import org.umn.servis_in_project.data.remote.dto.WorkerCardData
import org.umn.servis_in_project.data.remote.dto.WorkerProfileDto
import org.umn.servis_in_project.data.remote.dto.WorkerSkillDto
import org.umn.servis_in_project.di.SupabaseModule

class WorkerRepository(
    private val supabase: SupabaseClient = SupabaseModule.client
) {
    suspend fun getWorkers(categoryId: Int? = null): Result<List<WorkerCardData>> = runCatching {
        val workers = supabase.from("workerProfile")
            .select {
                if (categoryId != null) {
                    filter {
                        eq("category", categoryId)
                    }
                }
            }
            .decodeList<WorkerProfileDto>()

        if (workers.isEmpty()) return@runCatching emptyList()

        val userIds = workers.mapNotNull { it.userId }.distinct()
        val usersById: Map<String, UserProfileDto> = if (userIds.isNotEmpty()) {
            supabase.from("userProfile")
                .select {
                    filter {
                        isIn("user_id", userIds)
                    }
                }
                .decodeList<UserProfileDto>()
                .associateBy { it.userId }
        } else {
            emptyMap()
        }

        val workerIds = workers.map { it.workerId }.distinct()
        val workerSkills = supabase.from("workerSkill")
            .select {
                filter {
                    isIn("worker_id", workerIds)
                }
            }
            .decodeList<WorkerSkillDto>()

        val skillIds = workerSkills.map { it.skillId }.distinct()
        val skillsById: Map<Int, String> = if (skillIds.isNotEmpty()) {
            supabase.from("skill")
                .select {
                    filter {
                        isIn("skill_id", skillIds)
                    }
                }
                .decodeList<SkillDto>()
                .associate { it.skillId to it.name }
        } else {
            emptyMap()
        }

        val skillsByWorkerId: Map<Int, List<String>> = workerSkills
            .groupBy { it.workerId }
            .mapValues { (_, links) ->
                links.mapNotNull { skillsById[it.skillId] }.distinct()
            }

        workers.map { worker ->
            val profile = worker.userId?.let { usersById[it] }
            WorkerCardData(
                worker = worker,
                name = profile?.name?.takeIf { it.isNotBlank() } ?: "Worker #${worker.workerId}",
                pictureUrl = profile?.picture,
                skills = skillsByWorkerId[worker.workerId].orEmpty()
            )
        }
    }
}