package org.umn.servis_in_project.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Entity(tableName = "worker_cards")
data class WorkerCacheEntity(
    @PrimaryKey val workerId: Int,
    val userId: String? = null,
    val categoryId: Int? = null,
    val hourlyPay: Double? = null,
    val rating: Float = 0f,
    val description: String? = null,
    val workExperience: Int? = null,
    val name: String,
    val pictureUrl: String? = null,
    val skills: List<String> = emptyList()
)

class WorkerConverters {
    private val json = Json { ignoreUnknownKeys = true }

    @TypeConverter
    fun fromStringList(value: List<String>): String = json.encodeToString(value)

    @TypeConverter
    fun toStringList(value: String): List<String> = runCatching {
        json.decodeFromString<List<String>>(value)
    }.getOrDefault(emptyList())
}