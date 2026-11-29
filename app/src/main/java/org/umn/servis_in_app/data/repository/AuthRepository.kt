package org.umn.servis_in_app.data.repository

import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.gotrue.providers.builtin.Email
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.umn.servis_in_app.di.SupabaseModule

class AuthRepository {
    private val supabase = SupabaseModule.client

    // Fungsi Pendaftaran (Signup)
    suspend fun signUp(email: String, password: String, username: String, phone: String) {
        supabase.auth.signUpWith(Email) {
            this.email = email
            this.password = password
            // Mengirim data tambahan ke metadata yang nanti ditangkap oleh trigger SQL profiles
            data = buildJsonObject {
                put("username", username)
                put("phone", phone)
            }
        }
    }

    // Fungsi Masuk (Login)
    suspend fun signIn(email: String, password: String) {
        supabase.auth.signInWith(Email) {
            this.email = email
            this.password = password
        }
    }
}