package org.umn.servis_in_project.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Row of the `transactions` table (read side of TransactionInsertDto). */
@Serializable
data class TransactionDto(
    val amount: Double,

    @SerialName("payment_method")
    val paymentMethod: String,

    @SerialName("booking_id")
    val bookingId: Int,

    @SerialName("promo_id")
    val promoId: Int? = null
)
