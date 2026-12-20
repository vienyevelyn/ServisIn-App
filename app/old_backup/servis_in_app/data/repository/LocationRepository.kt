package org.umn.servis_in_app.data.repository

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.postgrest.from
import org.umn.servis_in_app.data.model.UserLocation
import org.umn.servis_in_app.di.SupabaseModule

class LocationRepository {
    private val supabase = SupabaseModule.client

    suspend fun getUserLocations(): Result<List<UserLocation>> =
        runCatching {
            val userId = supabase.auth.currentUserOrNull()?.id
                ?: error ("User is not logged in")

            supabase
                .from("userLocations")
                .select {
                    filter {
                        eq("user_id", userId)
                    }
                }
                .decodeList<UserLocation>()
        }
}
