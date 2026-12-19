package org.umn.servis_in_project.data.repository

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.umn.servis_in_project.data.local.dao.CategoryDao
import org.umn.servis_in_project.data.local.dao.PromoCodeDao
import org.umn.servis_in_project.data.local.entity.CategoryEntity
import org.umn.servis_in_project.data.local.entity.PromoCodeEntity
import org.umn.servis_in_project.data.model.PromoExpiryParser
import org.umn.servis_in_project.data.model.PromoVoucherData
import org.umn.servis_in_project.data.model.PromoVoucherMapper
import org.umn.servis_in_project.data.remote.dto.CategoryDto
import org.umn.servis_in_project.data.remote.dto.PromoCodeDto
import org.umn.servis_in_project.di.SupabaseModule

class HomeRepository(
    private val categoryDao: CategoryDao,
    private val promoCodeDao: PromoCodeDao,
    private val supabase: SupabaseClient = SupabaseModule.client
) {
    fun observeCategories(): Flow<List<CategoryDto>> =
        categoryDao.observeCategories().map { rows ->
            rows.map { CategoryDto(it.categoryId, it.name, it.description) }
        }

    fun observePromoVouchers(includeExpired: Boolean = false): Flow<List<PromoVoucherData>> =
        promoCodeDao.observePromos().map { rows ->
            rows
                .map {
                    PromoCodeDto(
                        promoId = it.promoId,
                        name = it.name,
                        code = it.code,
                        discount = it.discount,
                        expiredDate = it.expiredDate
                    )
                }
                .filter { includeExpired || !PromoExpiryParser.isExpired(it.expiredDate) }
                .mapIndexed { index, dto -> PromoVoucherMapper.fromDto(dto, index) }
        }

    suspend fun refreshCategories(): Result<Unit> = runCatching {
        val remote = supabase.from("category")
            .select()
            .decodeList<CategoryDto>()

        categoryDao.replaceAll(
            remote.map {
                CategoryEntity(
                    categoryId = it.categoryId,
                    name = it.name,
                    description = it.description
                )
            }
        )
    }

    suspend fun refreshPromoVouchers(): Result<Unit> = runCatching {
        val remote = supabase.from("promoCode")
            .select()
            .decodeList<PromoCodeDto>()

        promoCodeDao.replaceAll(
            remote.map {
                PromoCodeEntity(
                    promoId = it.promoId,
                    name = it.name,
                    code = it.code,
                    discount = it.discount,
                    expiredDate = it.expiredDate
                )
            }
        )
    }
}