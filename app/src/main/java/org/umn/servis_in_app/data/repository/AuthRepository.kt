package org.umn.servis_in_app.data.repository

import io.github.jan.supabase.gotrue.SessionStatus
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.gotrue.providers.builtin.Email
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.umn.servis_in_app.di.SupabaseModule

@Serializable
data class UserProfile(
    val user_id: String,
    val name: String,
    val phone: String,
    val user_role: String,
    val picture: String? = null
)

class AuthRepository {
    private val supabase = SupabaseModule.client
    private val auth = supabase.auth

    val sessionStatus: Flow<SessionStatus>
        get() = auth.sessionStatus

    suspend fun signUp(
        email: String,
        password: String,
        name: String,
        phone: String,
        role: String = "user"
    ): Result<Unit> = runCatching  {
        auth.signUpWith(Email) {
            this.email = email
            this.password = password
            data = buildJsonObject {
                put("name", name)
                put("phone", phone)
                put("user_role", role)
            }
        }

        val currentUser = auth.currentUserOrNull()
            ?: error("User session not found after sign up")

        supabase.from("userProfile").upsert(
            UserProfile(
                user_id = currentUser.id,
                name = name,
                phone = phone,
                user_role = role,
                picture = null
            )
        )
    }

    suspend fun signIn(email: String, password: String): Result<Unit> = runCatching {
        auth.signInWith(Email) {
            this.email = email
            this.password = password
        }
    }

    suspend fun signOut(): Result<Unit> = runCatching {
        auth.signOut()
    }
}