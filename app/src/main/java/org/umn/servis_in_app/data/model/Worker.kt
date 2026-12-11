package org.umn.servis_in_app.data.model

import androidx.annotation.DrawableRes
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

@Serializable
data class Worker(
    val id: String,
    val name: String,
    val category: String? = null,
    val rating: Double = 0.0,
    @SerialName("review_count") val reviewCount: Int = 0,
    @SerialName("photo_url") val photoUrl: String? = null,

    // Local-only: lets sample data use drawables. Never sent to / read from Supabase.
    @Transient @DrawableRes val photoRes: Int? = null
)
