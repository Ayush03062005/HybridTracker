package com.example.hybridtracker.ui.state

import com.example.hybridtracker.ui.screens.DummyDayStatus
import com.example.hybridtracker.ui.screens.DummyExercise
import com.example.hybridtracker.ui.screens.initialLiftWorkouts
import com.example.hybridtracker.ui.screens.initialWeek

data class HybridUiState(
    val week: List<DummyDayStatus> = emptyList(),
    val workoutsBySplit: Map<String, List<DummyExercise>> = emptyMap(),
    val activeSplit: String = "Full Body A",
    val remainingRestSeconds: Int = 0,
    val isRestTimerRunning: Boolean = false,
    val weeklyVolumeKg: Double = 0.0,
    val weeklyDistanceKm: Double = 0.0,
    val prMessage: String? = null
)