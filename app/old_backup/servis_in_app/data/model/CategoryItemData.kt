package org.umn.servis_in_app.data.model

import androidx.annotation.DrawableRes

data class CategoryItemData(
    @DrawableRes val imageRes: Int,
    val title: String,
    val description: String,
    val categoryRoute: String,
    val categoryId: Int? = null
)