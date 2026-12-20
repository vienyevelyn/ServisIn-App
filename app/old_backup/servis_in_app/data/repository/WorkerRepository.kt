package org.umn.servis_in_app.data.repository

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.umn.servis_in_app.data.model.WorkerDetail
import org.umn.servis_in_app.data.model.WorkerProfileDto
import org.umn.servis_in_app.di.SupabaseModule
import org.umn.servis_in_app.ui.screens.Worker.WorkerUiItem

class WorkerRepository(
    private val supabase: SupabaseClient = SupabaseModule.client
) {
    //get all worker
    suspend fun getWorkers(categoryId: Int? = null): Result<List<WorkerUiItem>> =
        withContext(Dispatchers.IO) {
            try {
                val rows = supabase.from("workerProfile")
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
                        if (categoryId != null) {
                            filter {
                                eq("category", categoryId)
                            }
                        }
                    }
                    .decodeList<WorkerProfileDto>()

                val items = rows.map { dto ->
                    val skillNames = dto.workerSkills
                        .mapNotNull { it.skill?.name }
                        .distinct()

                    WorkerUiItem(
                        id = dto.workerId,
                        name = dto.userProfile?.name?.takeIf { it.isNotBlank() }
                            ?: "Worker #${dto.workerId}",
                        skills = skillNames,
                        rating = dto.rating ?: 0f,
                        categoryId = dto.category,
                        pictureRes = null
                    )
                }

                Result.success(items)
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    // get worker by id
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

                Result.success(worker.toWorkerDetail())

            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    // convert dto into ui model
    private fun WorkerProfileDto.toWorkerDetail(): WorkerDetail {
        return WorkerDetail(
            id = workerId.toString(),
            name = userProfile?.name?.takeIf { it.isNotBlank() }
                ?: "Worker #$workerId",
            hourlyPay = hourlyPay ?: 0.0,
            rating = rating?.toDouble() ?: 0.0,
            description = description ?: "",
            skills = workerSkills
                .mapNotNull { it.skill?.name }
                .distinct(),
            photoUrl = userProfile?.picture,
            workExperience = workerExperience
        )
    }
}