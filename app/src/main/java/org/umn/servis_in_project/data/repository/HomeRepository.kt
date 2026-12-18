package org.umn.servis_in_project.data.repository

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import org.umn.servis_in_project.data.model.PromoExpiryParser
import org.umn.servis_in_project.data.model.PromoVoucherData
import org.umn.servis_in_project.data.model.PromoVoucherMapper
import org.umn.servis_in_project.data.remote.dto.CategoryDto
import org.umn.servis_in_project.data.remote.dto.PromoCodeDto
import org.umn.servis_in_project.di.SupabaseModule

class HomeRepository(
    private val supabase: SupabaseClient = SupabaseModule.client
) {
    suspend fun getCategories(): Result<List<CategoryDto>> = runCatching {
        supabase.from("category")
            .select()
            .decodeList<CategoryDto>()
    }

    suspend fun getPromoVouchers(includeExpired: Boolean = false): Result<List<PromoVoucherData>> = runCatching {
        val rows = supabase.from("promoCode")
            .select()
            .decodeList<PromoCodeDto>()

        rows
            .filter { includeExpired || !PromoExpiryParser.isExpired(it.expiredDate) }
            .mapIndexed { index, dto -> PromoVoucherMapper.fromDto(dto, index) }
    }
}