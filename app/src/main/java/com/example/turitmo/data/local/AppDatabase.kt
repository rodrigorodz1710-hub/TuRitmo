package com.example.turitmo.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.turitmo.data.local.dao.RoutineCompletionDao
import com.example.turitmo.data.local.dao.RoutineDao
import com.example.turitmo.data.local.entity.RoutineCompletionEntity
import com.example.turitmo.data.local.entity.RoutineEntity
import com.example.turitmo.data.local.entity.RoutineScheduleEntity

@Database(
    entities = [
        RoutineEntity::class,
        RoutineScheduleEntity::class,
        RoutineCompletionEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun routineDao(): RoutineDao
    abstract fun routineCompletionDao(): RoutineCompletionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ritmo_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}