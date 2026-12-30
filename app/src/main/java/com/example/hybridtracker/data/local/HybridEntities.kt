package com.example.hybridtracker.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.hybridtracker.ui.screens.SessionType

@Entity(tableName = "weekly_schedule")
data class WeeklyScheduleEntity(
    @PrimaryKey val id: String,          // "mon", "tue", "wed", ...
    val dayLetter: String,
    val dayName: String,
    val label: String,
    val sessionType: SessionType,
    val workoutTitle: String,
    val isCompleted: Boolean = false,
    val isOverridden: Boolean = false,
    val targetDistanceKm: String = "5.0",
    val targetPace: String = "05:20 /km",
    val pastSummary: String = "",
    val sortOrder: Int
)

@Entity(tableName = "exercise_templates")
data class ExerciseTemplateEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val splitName: String,               // "Full Body A", "Full Body B", "Full Body C"
    val name: String,
    val muscleGroup: String,
    val restSeconds: Int,
    val sortOrder: Int = 0
)

@Entity(
    tableName = "set_templates",
    foreignKeys = [
        ForeignKey(
            entity = ExerciseTemplateEntity::class,
            parentColumns = ["id"],
            childColumns = ["exerciseId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("exerciseId")]
)
data class SetTemplateEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val exerciseId: Long,
    val setNumber: Int,
    val previous: String,
    val kg: String,
    val reps: String,
    val isDone: Boolean = false
)

@Entity(tableName = "workout_logs")
data class WorkoutLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateMillis: Long,
    val splitName: String,
    val totalVolumeKg: Double,
    val totalSets: Int
)

@Entity(tableName = "run_logs")
data class RunLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateMillis: Long,
    val distanceKm: Double,
    val elapsedSeconds: Int,
    val avgPacePerKm: String,
    val elevationGainM: Double
)