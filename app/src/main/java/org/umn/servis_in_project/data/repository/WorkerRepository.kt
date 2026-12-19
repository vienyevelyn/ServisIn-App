package org.umn.servis_in_project.data.repository

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.umn.servis_in_project.data.local.dao.WorkerCacheDao
import org.umn.servis_in_project.data.local.entity.WorkerCacheEntity
import org.umn.servis_in_project.data.remote.dto.SkillDto
import org.umn.servis_in_project.data.remote.dto.UserProfileDto
import org.umn.servis_in_project.data.remote.dto.WorkerCardData
import org.umn.servis_in_project.data.remote.dto.WorkerProfileDto
import org.umn.servis_in_project.data.remote.dto.WorkerSkillDto
import org.umn.servis_in_project.di.SupabaseModule

class WorkerRepository(
    private val workerCacheDao: WorkerCacheDao,
    private val supabase: SupabaseClient = SupabaseModule.client
) {
    fun observeWorkers(categoryId: Int? = null): Flow<List<WorkerCardData>> {
        val source = if (categoryId != null) {
            workerCacheDao.observeWorkersByCategory(categoryId)
        } else {
            workerCacheDao.observeAllWorkers()
        }

        return source.map { rows ->
            rows.map { row ->
                WorkerCardData(
                    worker = WorkerProfileDto(
                        workerId = row.workerId,
                        userId = row.userId,
                        categoryId = row.categoryId,
                        hourlyPay = row.hourlyPay,
                        rating = row.rating,
                        description = row.description,
                        workExperience = row.workExperience
                    ),
                    name = row.name,
                    pictureUrl = row.pictureUrl,
                    skills = row.skills
                )
            }
        }
    }

    suspend fun refreshWorkers(categoryId: Int? = null): Result<Unit> = runCatching {
        val workers = supabase.from("workerProfile")
            .select {
                if (categoryId != null) {
                    filter {
                        eq("category", categoryId)
                    }
                }
            }
            .decodeList<WorkerProfileDto>()

        if (workers.isEmpty()) {
            if (categoryId != null) {
                workerCacheDao.clearByCategory(categoryId)
            } else {
                workerCacheDao.clearAll()
            }
            return@runCatching
        }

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

        val entities = workers.map { worker ->
            val profile = worker.userId?.let { usersById[it] }
            WorkerCacheEntity(
                workerId = worker.workerId,
                userId = worker.userId,
                categoryId = worker.categoryId,
                hourlyPay = worker.hourlyPay,
                rating = worker.rating,
                description = worker.description,
                workExperience = worker.workExperience,
                name = profile?.name?.takeIf { it.isNotBlank() } ?: "Worker #${worker.workerId}",
                pictureUrl = profile?.picture,
                skills = skillsByWorkerId[worker.workerId].orEmpty()
            )
        }

        if (categoryId != null) {
            workerCacheDao.replaceByCategory(categoryId, entities)
        } else {
            workerCacheDao.replaceAll(entities)
        }
    }
}