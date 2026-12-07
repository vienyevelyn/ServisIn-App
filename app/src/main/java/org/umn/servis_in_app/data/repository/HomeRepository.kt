package org.umn.servis_in_app.data.repository

import android.util.Log
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import org.umn.servis_in_app.R
import org.umn.servis_in_app.data.model.CategoryDto
import org.umn.servis_in_app.data.model.MenuServiceItemData
import org.umn.servis_in_app.data.model.MenuServiceItemDataSource
import org.umn.servis_in_app.data.model.UserLocationDto
import org.umn.servis_in_app.data.model.UserProfileDto
import org.umn.servis_in_app.di.SupabaseModule

class HomeRepository(
    private val supabase: SupabaseClient = SupabaseModule.client
) {
    fun getCurrentAuthUserId(): String? {
        val id = supabase.auth.currentUserOrNull()?.id
        Log.d("ServisHomeRepo", "getCurrentAuthUserId = $id")
        return id
    }

    suspend fun getUserProfile(userId: String): Result<UserProfileDto?> = runCatching {
        val profile = supabase.from("userProfile")
            .select {
                filter {
                    eq("user_id", userId)
                }
            }
            .decodeSingleOrNull<UserProfileDto>()
        Log.d("ServisHomeRepo", "getUserProfile($userId) = $profile")
        profile
    }.onFailure {
        Log.e("ServisHomeRepo", "getUserProfile error", it)
    }

    suspend fun getUserDefaultLocation(userId: String): Result<UserLocationDto?> = runCatching {
        val location = supabase.from("userLocations")
            .select {
                filter {
                    eq("user_id", userId)
                }
                order("location_id", Order.ASCENDING)
                limit(1)
            }
            .decodeList<UserLocationDto>()
            .firstOrNull()
        Log.d("ServisHomeRepo", "getUserDefaultLocation($userId) = $location")
        location
    }.onFailure {
        Log.e("ServisHomeRepo", "getUserDefaultLocation error", it)
    }

    suspend fun getCategories(): Result<List<MenuServiceItemData>> = runCatching {
        val remoteCategories = supabase.from("category")
            .select()
            .decodeList<CategoryDto>()
            .sortedBy { it.categoryId }

        if (remoteCategories.isEmpty()) {
            MenuServiceItemDataSource.MenuServiceItem
        } else {
            remoteCategories.map { mapCategoryToMenuItem(it) }
        }
    }

    private fun mapCategoryToMenuItem(dto: CategoryDto): MenuServiceItemData {
        return when (dto.name.trim().lowercase()) {
            "ac & cooling" -> MenuServiceItemData(
                iconRes = R.drawable.menu_ac,
                title = dto.name,
                route = "ac_route"
            )
            "home electronic" -> MenuServiceItemData(
                iconRes = R.drawable.menu_electric,
                title = dto.name,
                route = "appliances_route"
            )
            "plumbing & sanitation" -> MenuServiceItemData(
                iconRes = R.drawable.menu_plumber,
                title = dto.name,
                route = "plumbing_route"
            )
            "electrician" -> MenuServiceItemData(
                iconRes = R.drawable.menu_electric,
                title = dto.name,
                route = "electrical_route"
            )
            "builder & constructor" -> MenuServiceItemData(
                iconRes = R.drawable.menu_builder,
                title = dto.name,
                route = "renovation_route"
            )
            "cleaning & pest control" -> MenuServiceItemData(
                iconRes = R.drawable.menu_cleaning,
                title = dto.name,
                route = "cleaning_route"
            )
            else -> MenuServiceItemData(
                iconRes = R.drawable.menu_cleaning,
                title = dto.name,
                route = "cleaning_route"
            )
        }
    }
}