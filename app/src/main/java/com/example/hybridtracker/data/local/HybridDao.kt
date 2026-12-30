package com.example.hybridtracker.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

data class ExerciseWithSets(
    @Embedded val exercise: ExerciseTemplateEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "exerciseId"
    )
    val sets: List<SetTemplateEntity>
)

@Dao
interface HybridDao {

    // --- Weekly Schedule ---
    @Query("SELECT * FROM weekly_schedule ORDER BY sortOrder ASC")
    fun observeWeek(): Flow<List<WeeklyScheduleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeek(days: List<WeeklyScheduleEntity>)

    @Update
    suspend fun updateDay(day: WeeklyScheduleEntity)

    @Query("SELECT COUNT(*) FROM weekly_schedule")
    suspend fun countWeekRows(): Int

    // --- Exercises & Sets ---
    @Transaction
    @Query("SELECT * FROM exercise_templates ORDER BY splitName ASC, sortOrder ASC, id ASC")
    fun observeAllExercisesWithSets(): Flow<List<ExerciseWithSets>>

    @Insert
    suspend fun insertExercise(exercise: ExerciseTemplateEntity): Long

    @Delete
    suspend fun deleteExercise(exercise: ExerciseTemplateEntity)

    @Insert
    suspend fun insertSets(sets: List<SetTemplateEntity>)

    @Insert
    suspend fun insertSet(set: SetTemplateEntity)

    @Update
    suspend fun updateSet(set: SetTemplateEntity)

    @Delete
    suspend fun deleteSet(set: SetTemplateEntity)

    // --- Workout & Run History Logs ---
    @Query("SELECT * FROM workout_logs ORDER BY dateMillis ASC")
    fun observeWorkoutLogs(): Flow<List<WorkoutLogEntity>>

    @Insert
    suspend fun insertWorkoutLog(log: WorkoutLogEntity)

    @Insert
    suspend fun insertWorkoutLogs(logs: List<WorkoutLogEntity>)

    @Query("SELECT COUNT(*) FROM workout_logs")
    suspend fun countWorkoutLogs(): Int

    @Query("SELECT * FROM run_logs ORDER BY dateMillis ASC")
    fun observeRunLogs(): Flow<List<RunLogEntity>>

    @Insert
    suspend fun insertRunLog(log: RunLogEntity)

    @Insert
    suspend fun insertRunLogs(logs: List<RunLogEntity>)

    @Query("SELECT COUNT(*) FROM run_logs")
    suspend fun countRunLogs(): Int

}