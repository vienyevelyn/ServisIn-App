package org.umn.servis_in_project.data.repository

import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.postgrest.from
import org.umn.servis_in_project.data.UserSessionStore
import org.umn.servis_in_project.data.local.dao.UserLocationDao
import org.umn.servis_in_project.data.local.entity.UserLocationEntity
import org.umn.servis_in_project.data.model.UserLocation
import org.umn.servis_in_project.di.SupabaseModule

class LocationRepository(
    private val userLocationDao: UserLocationDao? = null
) {
    private val supabase = SupabaseModule.client

    suspend fun getUserLocations(): Result<List<UserLocation>> =
        runCatching {
            val userId = supabase.auth.currentUserOrNull()?.id
                ?: UserSessionStore.profile.value?.userId
                ?: error("User is not logged in")

            try {
                val remote = supabase
                    .from("userLocations")
                    .select {
                        filter {
                            eq("user_id", userId)
                        }
                    }
                    .decodeList<UserLocation>()

                userLocationDao?.replaceForUser(
                    userId = userId,
                    items = remote.map { loc ->
                        UserLocationEntity(
                            locationId = loc.locationId,
                            userId = loc.userId,
                            name = loc.name,
                            address = loc.address,
                            latitude = loc.latitude,
                            longitude = loc.longitude
                        )
                    }
                )
                remote
            } catch (e: Exception) {
                if (userLocationDao == null) throw e
                userLocationDao.getLocationsForUser(userId).map { entity ->
                    UserLocation(
                        locationId = entity.locationId,
                        name = entity.name,
                        address = entity.address,
                        latitude = entity.latitude,
                        longitude = entity.longitude,
                        userId = entity.userId
                    )
                }
            }
        }
}
