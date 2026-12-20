package org.umn.servis_in_project.di

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage

object SupabaseModule {
    val client = createSupabaseClient(
        supabaseUrl = "https://wzvzvadxrqptqmqirhmw.supabase.co",
        supabaseKey = "sb_publishable_M2oNdgziXe23kCmrxGDUTw_DTAzpHGo"
    ) {
        install(Auth) {
            alwaysAutoRefresh = true
            autoLoadFromStorage = true
        }
        install(Postgrest)
        install(Storage)
    }
}