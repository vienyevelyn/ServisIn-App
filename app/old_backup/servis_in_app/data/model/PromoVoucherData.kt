package org.umn.servis_in_app.data.model

import androidx.annotation.DrawableRes

data class PromoVoucherData(
    @DrawableRes val imageRes: Int,
    val title: String = "",
    val code: String? = null,
    val disc: Int = 0,

)
