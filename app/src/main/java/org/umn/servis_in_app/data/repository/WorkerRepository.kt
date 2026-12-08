package org.umn.servis_in_app.data.repository

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.umn.servis_in_app.data.model.WorkerProfileDto
import org.umn.servis_in_app.di.SupabaseModule
import org.umn.servis_in_app.ui.screens.Worker.WorkerUiItem

class WorkerRepository(
    private val supabase: SupabaseClient = SupabaseModule.client
) {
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
}