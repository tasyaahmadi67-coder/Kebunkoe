package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        GroupUserEntity::class,
        PlantEntity::class,
        ActivityLogEntity::class,
        LocationSettingsEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun groupUserDao(): GroupUserDao
    abstract fun plantDao(): PlantDao
    abstract fun activityLogDao(): ActivityLogDao
    abstract fun locationSettingsDao(): LocationSettingsDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "kebun_bersama_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
