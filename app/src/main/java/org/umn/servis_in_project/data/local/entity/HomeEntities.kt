package org.umn.servis_in_project.data.local.entity


import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val categoryId: Int,
    val name: String,
    val description: String? = null
)

@Entity(tableName = "promo_codes")
data class PromoCodeEntity(
    @PrimaryKey val promoId: Int,
    val name: String,
    val code: String,
    val discount: Int,
    val expiredDate: String? = null
)