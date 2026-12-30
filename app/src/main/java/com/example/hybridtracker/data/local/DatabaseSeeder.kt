package com.example.hybridtracker.data.local

import com.example.hybridtracker.ui.screens.initialLiftWorkouts
import com.example.hybridtracker.ui.screens.initialWeek

object DatabaseSeeder {
    suspend fun seedIfEmpty(dao: HybridDao) {
        if (dao.countWeekRows() > 0) return

        val weekEntities = initialWeek.mapIndexed { index, day ->
            WeeklyScheduleEntity(
                id = day.id,
                dayLetter = day.dayLetter,
                dayName = day.dayName,
                label = day.label,
                sessionType = day.sessionType,
                workoutTitle = day.workoutTitle,
                isCompleted = false,
                isOverridden = false,
                targetDistanceKm = day.targetDistanceKm,
                targetPace = day.targetPace,
                pastSummary = "",
                sortOrder = index
            )
        }
        dao.insertWeek(weekEntities)

        initialLiftWorkouts.forEach { (splitName, exercises) ->
            exercises.forEachIndexed { exIndex, ex ->
                val exId = dao.insertExercise(
                    ExerciseTemplateEntity(
                        splitName = splitName,
                        name = ex.name,
                        muscleGroup = ex.muscleGroup,
                        restSeconds = ex.restSeconds,
                        sortOrder = exIndex
                    )
                )
                val setEntities = ex.sets.map { set ->
                    SetTemplateEntity(
                        exerciseId = exId,
                        setNumber = set.setNumber,
                        previous = "-",
                        kg = "0",
                        reps = "0",
                        isDone = false
                    )
                }
                dao.insertSets(setEntities)
            }
        }
    }
}