package com.example.hybridtracker.data.local

import com.example.hybridtracker.ui.screens.initialLiftWorkouts
import com.example.hybridtracker.ui.screens.initialWeek

object DatabaseSeeder {
    suspend fun seedIfEmpty(dao: HybridDao) {
        if (dao.countWeekRows() > 0) return

        // 1. Seed weekly schedule
        val weekEntities = initialWeek.mapIndexed { index, day ->
            WeeklyScheduleEntity(
                id = day.id,
                dayLetter = day.dayLetter,
                dayName = day.dayName,
                label = day.label,
                sessionType = day.sessionType,
                workoutTitle = day.workoutTitle,
                isCompleted = day.isCompleted,
                isOverridden = day.isOverridden,
                targetDistanceKm = day.targetDistanceKm,
                targetPace = day.targetPace,
                pastSummary = day.pastSummary,
                sortOrder = index
            )
        }
        dao.insertWeek(weekEntities)

        // 2. Seed Full Body A / B / C exercises and sets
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
                        previous = set.previous,
                        kg = set.kg,
                        reps = set.reps,
                        isDone = set.isDone
                    )
                }
                dao.insertSets(setEntities)
            }
        }
    }
}