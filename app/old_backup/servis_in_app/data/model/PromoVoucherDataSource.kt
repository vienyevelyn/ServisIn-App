package org.umn.servis_in_app.data.model

import org.umn.servis_in_project.R

object PromoVoucherDataSource {
    val promoVoucherItem = listOf(
        PromoVoucherData(
            imageRes = R.drawable.voucher1,
            title = "Cleaning Promo",
            code = "CLEAN20",
            disc = 20
        ),
        PromoVoucherData(
            imageRes = R.drawable.voucher2,
            title = "AC Service Promo",
            code = "COOL15",
            disc = 15
        )
    )
}