package org.umn.servis_in_app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BookingPhotoUpdateDto(
    @SerialName("photo")
    val photo: String
)