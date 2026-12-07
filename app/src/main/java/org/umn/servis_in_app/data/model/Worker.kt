package org.umn.servis_in_app.data.model

import androidx.annotation.DrawableRes
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

/**
 * One worker shown on the "Our People" screen.
 *
 * The @SerialName values are the column names of the future Supabase `workers`
 * table (snake_case), so this same class can be used with
 * `postgrest["workers"].select().decodeList<Worker>()`.
 */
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
