package org.umn.servis_in_project.data.repository

import io.github.jan.supabase.postgrest.from
import org.umn.servis_in_project.data.model.PromoCodeDto
import org.umn.servis_in_project.di.SupabaseModule

class PromoCodeRepository {
    suspend fun getPromoCode(code: String): PromoCodeDto? {
        return SupabaseModule.client
            .from("promoCode")
            .select {
                filter {
                    eq("code", code)
                }
            }
            .decodeList<PromoCodeDto>()
            .firstOrNull()
    }
}
