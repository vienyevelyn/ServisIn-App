package org.umn.servis_in_app.data.model

import androidx.annotation.DrawableRes

data class MenuServiceItemData(
    @DrawableRes val iconRes: Int,
    val title: String,
    val route: String,
    val categoryId: Int? = null
)
