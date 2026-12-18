package org.umn.servis_in_project.data.model

import androidx.annotation.DrawableRes
import org.umn.servis_in_project.R
import org.umn.servis_in_project.data.remote.dto.PromoCodeDto
import java.time.Instant
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatterBuilder
import java.time.temporal.ChronoField

data class PromoVoucherData(
    val promoId: Int = 0,
    val title: String,
    val code: String,
    val discount: Int,
    val expiredDate: String? = null,
    @DrawableRes val imageRes: Int
)

object CategoryIconMapper {
    fun fromName(name: String): Int = when (name.trim().lowercase()) {
        "cleaning & pest control", "cleaning" -> R.drawable.menu_cleaning
        "ac & cooling", "ac service", "ac" -> R.drawable.menu_ac
        "electrician", "electrical", "electric" -> R.drawable.menu_electric
        "plumbing & sanitation", "plumbing", "plumber" -> R.drawable.menu_plumber
        "builder & constructor", "renovation", "builder" -> R.drawable.menu_builder
        "home electronic", "appliances", "home" -> R.drawable.menu_home
        else -> R.drawable.menu_home
    }

    fun routeFromName(name: String): String = when (name.trim().lowercase()) {
        "cleaning & pest control", "cleaning" -> "cleaning_route"
        "ac & cooling", "ac service", "ac" -> "ac_route"
        "electrician", "electrical", "electric" -> "electrical_route"
        "plumbing & sanitation", "plumbing", "plumber" -> "plumbing_route"
        "builder & constructor", "renovation", "builder" -> "renovation_route"
        "home electronic", "appliances", "home" -> "appliances_route"
        else -> "workers_route"
    }
}

object PromoExpiryParser {
    private val flexibleLocalDateTime = DateTimeFormatterBuilder()
        .appendPattern("yyyy-MM-dd")
        .optionalStart()
        .appendLiteral('T')
        .optionalEnd()
        .optionalStart()
        .appendLiteral(' ')
        .optionalEnd()
        .appendPattern("HH:mm:ss")
        .optionalStart()
        .appendFraction(ChronoField.NANO_OF_SECOND, 1, 9, true)
        .optionalEnd()
        .toFormatter()

    fun parseToLocalDateTime(
        raw: String?,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): LocalDateTime? {
        if (raw.isNullOrBlank()) return null
        val value = raw.trim()

        return runCatching { LocalDateTime.parse(value, flexibleLocalDateTime) }.getOrNull()
            ?: runCatching { OffsetDateTime.parse(value).atZoneSameInstant(zoneId).toLocalDateTime() }.getOrNull()
            ?: runCatching { Instant.parse(value).atZone(zoneId).toLocalDateTime() }.getOrNull()
    }

    fun isExpired(
        raw: String?,
        now: LocalDateTime = LocalDateTime.now()
    ): Boolean {
        val expiry = parseToLocalDateTime(raw) ?: return false
        return !expiry.isAfter(now)
    }
}

object PromoVoucherMapper {
    fun fromDto(dto: PromoCodeDto, index: Int): PromoVoucherData = PromoVoucherData(
        promoId = dto.promoId,
        title = dto.name,
        code = dto.code,
        discount = dto.discount,
        expiredDate = dto.expiredDate,
        imageRes = drawableFor(dto, index)
    )

    @DrawableRes
    private fun drawableFor(dto: PromoCodeDto, index: Int): Int {
        val key = "${dto.name} ${dto.code}".lowercase()
        return when {
            "clean" in key -> R.drawable.voucher1
            "ac" in key || "cool" in key -> R.drawable.voucher2
            index % 2 == 0 -> R.drawable.voucher1
            else -> R.drawable.voucher2
        }
    }
}