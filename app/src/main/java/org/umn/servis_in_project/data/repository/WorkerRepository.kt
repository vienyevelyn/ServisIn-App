package org.umn.servis_in_project.data.repository

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.rpc
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.umn.servis_in_project.data.local.dao.WorkerCacheDao
import org.umn.servis_in_project.data.local.entity.WorkerCacheEntity
import org.umn.servis_in_project.data.model.WorkerDetail
import org.umn.servis_in_project.data.remote.dto.NearbyWorkerRpcDto
import org.umn.servis_in_project.data.remote.dto.NearbyWorkerRpcParams
import org.umn.servis_in_project.data.remote.dto.WorkerProfileDto
import org.umn.servis_in_project.di.SupabaseModule

data class WorkerCardModel(
    val workerId: Int,
    val categoryId: Int,
    val name: String,
    val skills: List<String>,
    val rating: Float,
    val areaNames: List<String> = emptyList(),
    val pictureUrl: String? = null
)

class WorkerRepository(
    private val workerCacheDao: WorkerCacheDao,
    private val supabase: SupabaseClient = SupabaseModule.client
) {

    // --------------------------------------------------
    // 1. OBSERVE WORKERS FROM ROOM CACHE
    // --------------------------------------------------

    fun observeWorkers(categoryId: Int?): Flow<List<WorkerCardModel>> {

        val sourceFlow = if (categoryId == null) {
            workerCacheDao.observeAllWorkers()
        } else {
            workerCacheDao.observeWorkersByCategory(categoryId)
        }

        return sourceFlow
            .distinctUntilChanged()
            .map { cachedList ->
                cachedList.map { entity ->
                    WorkerCardModel(
                        workerId = entity.workerId,
                        categoryId = entity.categoryId,
                        name = entity.name,
                        skills = entity.skillsCsv
                            .split("|")
                            .filter { it.isNotBlank() },
                        rating = entity.rating,
                        areaNames = entity.areasCsv
                            .split("|")
                            .filter { it.isNotBlank() },
                        pictureUrl = entity.pictureUrl
                    )
                }
            }
            .flowOn(Dispatchers.Default)
    }


    // --------------------------------------------------
    // 2. REFRESH WORKERS USING SUPABASE RPC
    // --------------------------------------------------

    suspend fun refreshWorkers(
        categoryId: Int?,
        userId: String? = null,
        latitude: Double? = null,
        longitude: Double? = null,
        allowEmptyOverwrite: Boolean = false
    ): Result<Int> = withContext(Dispatchers.IO) {

        try {
            val hasLocation = latitude != null && longitude != null

            if (!hasLocation && userId.isNullOrBlank()) {
                return@withContext Result.success(0)
            }

            val rows: List<NearbyWorkerRpcDto> = supabase
                .postgrest
                .rpc(
                    function = "get_nearby_workers",
                    parameters = NearbyWorkerRpcParams(
                        categoryId = categoryId,
                        userId = userId,
                        latitude = latitude,
                        longitude = longitude
                    )
                )
                .decodeList<NearbyWorkerRpcDto>()

            val existingById = workerCacheDao.getAllOnce().associateBy { it.workerId }

            val entities = rows.map { dto ->

                val skills = dto.skills.ifEmpty {
                    buildList {
                        if (dto.workExperience > 0) {
                            add("${dto.workExperience} thn")
                        }
                        addAll(dto.areaNames.take(2))
                    }
                }

                val existing = existingById[dto.workerId]
                WorkerCacheEntity(
                    workerId = dto.workerId,
                    categoryId = dto.categoryId,
                    name = dto.name.ifBlank {
                        "Worker #${dto.workerId}"
                    },
                    skillsCsv = skills.joinToString("|"),
                    rating = dto.rating,
                    areasCsv = dto.areaNames.joinToString("|"),
                    pictureUrl = dto.picture,
                    hourlyPay = existing?.hourlyPay,
                    description = existing?.description,
                    workExperience = dto.workExperience.toInt().takeIf { it > 0 } ?: existing?.workExperience
                )
            }

            if (entities.isNotEmpty() || allowEmptyOverwrite) {
                workerCacheDao.replaceCategory(
                    categoryId = categoryId,
                    items = entities
                )
            }

            Result.success(entities.size)

        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Result.failure(e)
        }
    }


    // --------------------------------------------------
    // 3. GET INDIVIDUAL WORKER PROFILE FROM SUPABASE
    // --------------------------------------------------

    suspend fun getWorkerById(workerId: Int): Result<WorkerDetail> =
        withContext(Dispatchers.IO) {

            try {
                val worker = supabase
                    .from("workerProfile")
                    .select(
                        columns = Columns.raw(
                            """
                            worker_id,
                            hourly_pay,
                            rating,
                            description,
                            user_id,
                            category,
                            work_experience,
                            userProfile (
                                user_id,
                                name,
                                picture
                            ),
                            workerSkill (
                                skill_id,
                                skill (
                                    skill_id,
                                    name
                                )
                            )
                            """.trimIndent()
                        )
                    ) {
                        filter {
                            eq("worker_id", workerId)
                        }
                    }
                    .decodeSingle<WorkerProfileDto>()

                val detail = worker.toWorkerDetail()
                workerCacheDao.updateWorkerDetails(
                    workerId = workerId,
                    hourlyPay = detail.hourlyPay,
                    description = detail.description.ifBlank { null },
                    workExperience = detail.workExperience
                )
                Result.success(detail)

            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                val cached = workerCacheDao.getWorkerById(workerId)
                if (cached != null) {
                    Result.success(cached.toWorkerDetail())
                } else {
                    Result.failure(e)
                }
            }
        }

    suspend fun prefetchAllWorkerDetails(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val profiles = supabase
                .from("workerProfile")
                .select(
                    columns = Columns.raw("worker_id, hourly_pay, description, work_experience")
                )
                .decodeList<WorkerProfileDto>()

            profiles.forEach { profile ->
                workerCacheDao.updateWorkerDetails(
                    workerId = profile.workerId,
                    hourlyPay = profile.hourlyPay ?: 0.0,
                    description = profile.description?.takeIf { it.isNotBlank() },
                    workExperience = profile.workExperience
                )
            }
        }
    }


    // --------------------------------------------------
    // 4. CONVERT SUPABASE DTO INTO WORKER DETAIL
    // --------------------------------------------------


    private fun WorkerProfileDto.toWorkerDetail(): WorkerDetail {
        return WorkerDetail(
            id = workerId.toString(),

            name = userProfile?.name
                ?.takeIf { it.isNotBlank() }
                ?: "Worker #$workerId",

            hourlyPay = hourlyPay ?: 0.0,

            rating = rating.toDouble(),

            description = description ?: "",

            skills = workerSkills
                .mapNotNull { it.skill?.name }
                .distinct(),

            photoUrl = userProfile?.picture,

            workExperience = workExperience
        )
    }

    private fun WorkerCacheEntity.toWorkerDetail(): WorkerDetail {
        return WorkerDetail(
            id = workerId.toString(),
            name = name,
            hourlyPay = hourlyPay ?: 0.0,
            rating = rating.toDouble(),
            description = description ?: "",
            skills = skillsCsv.split("|")
                .map { it.trim() }
                .filter { it.isNotEmpty() },
            photoUrl = pictureUrl,
            workExperience = workExperience
        )
    }

}
