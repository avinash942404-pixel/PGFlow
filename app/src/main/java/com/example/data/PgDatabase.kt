package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        RoomEntity::class,
        BedEntity::class,
        TenantEntity::class,
        ComplaintEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class PgDatabase : RoomDatabase() {
    abstract fun pgDao(): PgDao

    companion object {
        @Volatile
        private var INSTANCE: PgDatabase? = null

        fun getInstance(context: Context): PgDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PgDatabase::class.java,
                    "pgflow_database.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}
