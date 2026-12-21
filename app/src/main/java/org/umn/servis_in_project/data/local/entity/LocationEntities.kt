package org.umn.servis_in_project.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_locations")
data class UserLocationEntity(
    @PrimaryKey val locationId: Int,
    val userId: String,
    val name: String,
    val address: String,
    val latitude: Double,
    val longitude: Double
)
