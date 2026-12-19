package org.umn.servis_in_project.data.repository

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.gotrue.SessionStatus
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.gotrue.providers.builtin.Email
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.umn.servis_in_project.data.UserSessionStore
import org.umn.servis_in_project.data.remote.dto.UserLocationDto
import org.umn.servis_in_project.data.remote.dto.UserProfileDto
import org.umn.servis_in_project.di.SupabaseModule

sealed class SignUpOutcome {
    data object SignedIn : SignUpOutcome()
    data object EmailConfirmationRequired : SignUpOutcome()
}

class AuthRepository(
    private val supabase: SupabaseClient = SupabaseModule.client,
    private val sessionStore: UserSessionStore = UserSessionStore
) {
    private val auth = supabase.auth

    val sessionStatus: Flow<SessionStatus>
        get() = auth.sessionStatus

    val currentUserProfile: StateFlow<UserProfileDto?>
        get() = sessionStore.profile

    val isStoreHydrated: StateFlow<Boolean>
        get() = sessionStore.isHydrated

    fun currentUserIdOrNull(): String? = auth.currentUserOrNull()?.id

    fun clearCachedProfile() {
        sessionStore.clear()
    }

    suspend fun signUp(
        email: String,
        password: String,
        name: String,
        phone: String,
        role: String = "user"
    ): Result<SignUpOutcome> = runCatching {
        val cleanEmail = email.trim()
        val cleanName = name.trim()
        val cleanPhone = phone.trim()

        auth.signUpWith(Email) {
            this.email = cleanEmail
            this.password = password
            data = buildJsonObject {
                put("name", cleanName)
                put("phone", cleanPhone)
                put("user_role", role)
            }
        }

        val currentUser = auth.currentUserOrNull()
            ?: return@runCatching SignUpOutcome.EmailConfirmationRequired

        val profile = UserProfileDto(
            userId = currentUser.id,
            name = cleanName.ifEmpty { "John Doe" },
            phone = cleanPhone.ifEmpty { null },
            userRole = role,
            picture = null
        )

        supabase.from("userProfile").upsert(profile)
        sessionStore.update(profile)
        SignUpOutcome.SignedIn
    }

    suspend fun signIn(email: String, password: String): Result<UserProfileDto> = runCatching {
        auth.signInWith(Email) {
            this.email = email.trim()
            this.password = password
        }

        val profile = getCurrentUserProfile(forceRefresh = true).getOrThrow()
        sessionStore.update(profile)
        profile
    }

    suspend fun getCurrentUserProfile(forceRefresh: Boolean = false): Result<UserProfileDto> = runCatching {
        if (!forceRefresh) {
            sessionStore.profile.value?.let { return@runCatching it }
        }

        val user = auth.currentUserOrNull() ?: error("No active user session")

        val fetched = supabase.from("userProfile")
            .select {
                filter {
                    eq("user_id", user.id)
                }
            }
            .decodeSingleOrNull<UserProfileDto>()

        val resolved = fetched ?: UserProfileDto(
            userId = user.id,
            name = user.userMetadata?.get("name")?.toString()?.trim('"')
                ?.takeIf { it.isNotBlank() && it != "null" }
                ?: user.email?.substringBefore("@")
                ?: "User",
            phone = user.userMetadata?.get("phone")?.toString()?.trim('"')
                ?.takeIf { it.isNotBlank() && it != "null" },
            userRole = user.userMetadata?.get("user_role")?.toString()?.trim('"')
                ?.takeIf { it.isNotBlank() && it != "null" }
                ?: "user",
            picture = null
        )

        sessionStore.update(resolved)
        resolved
    }

    suspend fun signOut(): Result<Unit> = runCatching {
        auth.signOut()
        sessionStore.clear()
    }

    suspend fun getCurrentUserLocation(): Result<UserLocationDto?> =
        runCatching {
            val user = auth.currentUserOrNull()
                ?: error("No active user session")

            supabase.from("userLocations")
                .select {
                    filter {
                        eq("user_id", user.id)
                    }
                }
                .decodeSingleOrNull<UserLocationDto>()
        }

    suspend fun updateUserLocation(
        latitude: Double,
        longitude: Double,
        address: String,
        locationName: String,
        detail: String? = null
    ): Result<Unit> = runCatching {
        val user = auth.currentUserOrNull() ?: error("No active user")

        supabase.from("userLocations").upsert(
            buildJsonObject {
                put("user_id", user.id)
                put("latitude", latitude)
                put("longitude", longitude)
                put("address", address)
                put("name", locationName)
                 if (!detail.isNullOrBlank()) put("detail", detail.trim())
            }
        )
    }
}