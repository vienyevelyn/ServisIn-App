package org.umn.servis_in_project.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "worker_cards")
data class WorkerCacheEntity(
    @PrimaryKey val workerId: Int,
    val categoryId: Int,
    val name: String,
    val skillsCsv: String,
    val rating: Float,
    val areasCsv: String = "",
    val pictureUrl: String? = null,
    val hourlyPay: Double? = null,
    val description: String? = null,
    val workExperience: Int? = null
)