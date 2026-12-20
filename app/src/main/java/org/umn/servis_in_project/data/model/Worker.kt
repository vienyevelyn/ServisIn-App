package org.umn.servis_in_project.data.model

import androidx.annotation.DrawableRes
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

@Serializable
data class Worker(
    @SerialName("user_id")
    val id: String,

    val name: String,
    val category: String? = null,
    val rating: Double = 0.0,

    @SerialName("review_count")
    val reviewCount: Int = 0,

    @SerialName("photo_url")
    val photoUrl: String? = null,

    @Transient
    @DrawableRes
    val photoRes: Int? = null
)
