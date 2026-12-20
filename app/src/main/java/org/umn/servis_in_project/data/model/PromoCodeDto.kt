package org.umn.servis_in_project.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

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
