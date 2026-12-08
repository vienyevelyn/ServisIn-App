package org.umn.servis_in_app.data.repository

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.umn.servis_in_app.data.model.CategoryDto
import org.umn.servis_in_app.data.model.CategoryItemData
import org.umn.servis_in_app.data.model.CategoryItemDataSource
import org.umn.servis_in_app.di.SupabaseModule

class CategoryRepository(
    private val supabase: SupabaseClient = SupabaseModule.client
) {
    suspend fun getCategories(): Result<List<CategoryItemData>> = withContext(Dispatchers.IO) {
        try {
            val remoteCategories = supabase.from("category")
                .select()
                .decodeList<CategoryDto>()
                .sortedBy { it.categoryId }

            if (remoteCategories.isEmpty()) {
                Result.success(CategoryItemDataSource.CategoryItem)
            } else {
                val mapped = remoteCategories.map { dto ->
                    val matchedTemplate = CategoryItemDataSource.CategoryItem.firstOrNull { template ->
                        template.title.equals(dto.name.trim(), ignoreCase = true)
                    }

                    if (matchedTemplate != null) {
                        matchedTemplate.copy(
                            title = dto.name,
                            categoryId = dto.categoryId
                        )
                    } else {
                        CategoryItemDataSource.CategoryItem.first().copy(
                            title = dto.name,
                            categoryId = dto.categoryId
                        )
                    }
                }
                Result.success(mapped)
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}