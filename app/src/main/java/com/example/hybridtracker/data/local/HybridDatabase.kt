package com.example.hybridtracker.data.local

import android.content.Context
import androidx.room.*
import com.example.hybridtracker.ui.screens.SessionType

class Converters {
    @TypeConverter
    fun fromSessionType(value: SessionType): String = value.name

    @TypeConverter
    fun toSessionType(value: String): SessionType = SessionType.valueOf(value)
}

@Database(
    entities = [
        WeeklyScheduleEntity::class,
        ExerciseTemplateEntity::class,
        SetTemplateEntity::class,
        WorkoutLogEntity::class,
        RunLogEntity::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class HybridDatabase : RoomDatabase() {
    abstract fun hybridDao(): HybridDao

    companion object {
        @Volatile
        private var INSTANCE: HybridDatabase? = null

        fun getInstance(context: Context): HybridDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    HybridDatabase::class.java,
                    "hybrid_tracker.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}