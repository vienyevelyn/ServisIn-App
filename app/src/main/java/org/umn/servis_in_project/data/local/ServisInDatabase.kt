package org.umn.servis_in_project.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import org.umn.servis_in_project.data.local.dao.CategoryDao
import org.umn.servis_in_project.data.local.dao.OrderCacheDao
import org.umn.servis_in_project.data.local.dao.PromoCodeDao
import org.umn.servis_in_project.data.local.dao.UserLocationDao
import org.umn.servis_in_project.data.local.dao.WorkerCacheDao
import org.umn.servis_in_project.data.local.entity.CachedOrderEntity
import org.umn.servis_in_project.data.local.entity.CategoryEntity
import org.umn.servis_in_project.data.local.entity.PendingBookingEntity
import org.umn.servis_in_project.data.local.entity.PromoCodeEntity
import org.umn.servis_in_project.data.local.entity.UserLocationEntity
import org.umn.servis_in_project.data.local.entity.WorkerCacheEntity
import org.umn.servis_in_project.data.local.entity.WorkerConverters
@Database(
    entities = [
        CategoryEntity::class,
        PromoCodeEntity::class,
        WorkerCacheEntity::class,
        CachedOrderEntity::class,
        PendingBookingEntity::class,
        UserLocationEntity::class
    ],
    version = 6,
    exportSchema = false
)
@TypeConverters(WorkerConverters::class)
abstract class ServisInDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun promoCodeDao(): PromoCodeDao
    abstract fun workerCacheDao(): WorkerCacheDao
    abstract fun orderCacheDao(): OrderCacheDao
    abstract fun userLocationDao(): UserLocationDao

    companion object {
        @Volatile
        private var INSTANCE: ServisInDatabase? = null

        fun getInstance(context: Context): ServisInDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ServisInDatabase::class.java,
                    "servis_in.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}