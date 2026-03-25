package com.bodyproductivity.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.bodyproductivity.data.dao.StatsDao
import com.bodyproductivity.data.entities.ActivityRecord

@Database(entities = [ActivityRecord::class, UserStats::class, Challenge::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun statsDao(): StatsDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "body_productivity_db"
                )
                .fallbackToDestructiveMigration() // Reset DB for schema change
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
