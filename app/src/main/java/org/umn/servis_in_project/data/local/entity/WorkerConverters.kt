package org.umn.servis_in_project.data.local.entity

import androidx.room.TypeConverter
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class WorkerConverters {
    @TypeConverter
    fun fromStringList(value: List<String>?): String {
        return Json.encodeToString(value ?: emptyList())
    }

    @TypeConverter
    fun toStringList(value: String?): List<String> {
        if (value.isNullOrBlank()) return emptyList()
        return runCatching { Json.decodeFromString<List<String>>(value) }
            .getOrElse { value.split("|").filter { item -> item.isNotBlank() } }
    }
}