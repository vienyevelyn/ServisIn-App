package org.umn.servis_in_project.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CategoryDto(
    @SerialName("category_id")
    val categoryId: Int,
    val name: String,
    val description: String? = null
)

@Serializable
data class PromoCodeDto(
    @SerialName("promo_id")
    val promoId: Int,
    val name: String,
    val code: String,
    val discount: Int,
    @SerialName("expired_date")
    val expiredDate: String? = null
)