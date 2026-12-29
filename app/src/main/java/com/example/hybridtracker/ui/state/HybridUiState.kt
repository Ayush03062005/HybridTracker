package com.example.hybridtracker.ui.state

import com.example.hybridtracker.ui.screens.DummyDayStatus
import com.example.hybridtracker.ui.screens.DummyExercise
import com.example.hybridtracker.ui.screens.initialLiftWorkouts
import com.example.hybridtracker.ui.screens.initialWeek

data class HybridUiState(
    val week: List<DummyDayStatus> = initialWeek,
    val workoutsBySplit: Map<String, List<DummyExercise>> = initialLiftWorkouts,
    val activeSplit: String = "Full Body B",
    val remainingRestSeconds: Int = 0,
    val isRestTimerRunning: Boolean = false,
    val weeklyVolumeKg: Double = 4820.0,
    val weeklyDistanceKm: Double = 11.4,
    val prMessage: String? = null
)