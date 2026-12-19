package org.umn.servis_in_project.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow
import org.umn.servis_in_project.data.local.entity.CategoryEntity
import org.umn.servis_in_project.data.local.entity.PromoCodeEntity

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY categoryId ASC")
    fun observeCategories(): Flow<List<CategoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<CategoryEntity>)

    @Query("DELETE FROM categories")
    suspend fun clearAll()

    @Transaction
    suspend fun replaceAll(items: List<CategoryEntity>) {
        clearAll()
        upsertAll(items)
    }
}

@Dao
interface PromoCodeDao {
    @Query("SELECT * FROM promo_codes ORDER BY promoId ASC")
    fun observePromos(): Flow<List<PromoCodeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<PromoCodeEntity>)

    @Query("DELETE FROM promo_codes")
    suspend fun clearAll()

    @Transaction
    suspend fun replaceAll(items: List<PromoCodeEntity>) {
        clearAll()
        upsertAll(items)
    }
}