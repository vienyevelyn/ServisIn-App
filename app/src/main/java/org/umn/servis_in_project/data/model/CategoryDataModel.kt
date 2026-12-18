package org.umn.servis_in_project.data.model

import androidx.annotation.DrawableRes
import org.umn.servis_in_project.R
import org.umn.servis_in_project.data.remote.dto.CategoryDto

data class CategoryUiModel(
    val categoryId: Int,
    val title: String,
    val description: String,
    val route: String,
    @DrawableRes val menuIconRes: Int,
    @DrawableRes val bannerImageRes: Int
)

object CategoryMapper {
    fun fromDto(dto: CategoryDto): CategoryUiModel {
        val key = dto.name.trim().lowercase()
        return CategoryUiModel(
            categoryId = dto.categoryId,
            title = dto.name.trim(),
            description = dto.description?.trim().orEmpty(),
            route = CategoryIconMapper.routeFromName(key),
            menuIconRes = CategoryIconMapper.fromName(key),
            bannerImageRes = bannerFor(key)
        )
    }

    @DrawableRes
    private fun bannerFor(normalizedName: String): Int = when (normalizedName) {
        "ac & cooling", "ac service", "ac" -> R.drawable.cat_ac
        "home electronic", "appliances", "home" -> R.drawable.cat_home
        "plumbing & sanitation", "plumbing", "plumber" -> R.drawable.cat_plumber
        "electrician", "electrical", "electric" -> R.drawable.cat_electric
        "builder & constructor", "renovation", "builder" -> R.drawable.cat_builder
        "cleaning & pest control", "cleaning" -> R.drawable.cat_cleaner
        else -> R.drawable.cat_home
    }
}