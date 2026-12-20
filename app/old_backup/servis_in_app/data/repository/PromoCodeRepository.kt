package org.umn.servis_in_app.data.repository

import io.github.jan.supabase.postgrest.from
import org.umn.servis_in_app.data.model.PromoCodeDto
import org.umn.servis_in_app.di.SupabaseModule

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