package org.umn.servis_in_project.data.repository

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.rpc
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.umn.servis_in_project.data.local.dao.WorkerCacheDao
import org.umn.servis_in_project.data.local.entity.WorkerCacheEntity
import org.umn.servis_in_project.data.remote.dto.NearbyWorkerRpcDto
import org.umn.servis_in_project.data.remote.dto.NearbyWorkerRpcParams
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
                        skills = entity.skillsCsv.split("|").filter { it.isNotBlank() },
                        rating = entity.rating,
                        areaNames = entity.areasCsv.split("|").filter { it.isNotBlank() },
                        pictureUrl = entity.pictureUrl
                    )
                }
            }
            .flowOn(Dispatchers.Default)
    }

    suspend fun refreshWorkers(
        categoryId: Int?,
        userId: String? = null,
        latitude: Double? = null,
        longitude: Double? = null,
        allowEmptyOverwrite: Boolean = false
    ): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val hasLocation = latitude != null && longitude != null
            if (!hasLocation && userId.isNullOrBlank()) {
                return@runCatching 0
            }

            val rows: List<NearbyWorkerRpcDto> = supabase.postgrest.rpc(
                function = "get_nearby_workers",
                parameters = NearbyWorkerRpcParams(
                    categoryId = categoryId,
                    userId = userId,
                    latitude = latitude,
                    longitude = longitude
                )
            ).decodeList<NearbyWorkerRpcDto>()

            val entities = rows.map { dto ->
                val skills = dto.skills.ifEmpty {
                    buildList {
                        if (dto.workExperience > 0) add("${dto.workExperience} thn")
                        addAll(dto.areaNames.take(2))
                    }
                }
                WorkerCacheEntity(
                    workerId = dto.workerId,
                    categoryId = dto.categoryId,
                    name = dto.name.ifBlank { "Worker #${dto.workerId}" },
                    skillsCsv = skills.joinToString("|"),
                    rating = dto.rating,
                    areasCsv = dto.areaNames.joinToString("|"),
                    pictureUrl = dto.picture
                )
            }

            if (entities.isNotEmpty() || allowEmptyOverwrite) {
                workerCacheDao.replaceCategory(categoryId = categoryId, items = entities)
            }
            entities.size
        }
    }
}