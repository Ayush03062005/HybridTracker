package com.example.hybridtracker.ui.screens

enum class SessionType(val label: String) {
    LIFT("Lift"),
    RUN("Run"),
    REST("Rest")
}

data class DummySet(
    val setNumber: Int,
    val previous: String,
    val kg: String,
    val reps: String,
    val isDone: Boolean
)

data class DummyExercise(
    val name: String,
    val muscleGroup: String,
    val restSeconds: Int,
    val sets: List<DummySet>
)

data class DummyDayStatus(
    val id: String,
    val dayLetter: String,
    val dayName: String,
    val label: String,
    val sessionType: SessionType,
    val workoutTitle: String,
    val isCompleted: Boolean,
    val isToday: Boolean,
    val isPast: Boolean,
    val isOverridden: Boolean = false,
    val targetDistanceKm: String = "5.0",
    val targetPace: String = "05:20 /km",
    val pastSummary: String = ""
)

val initialLiftWorkouts: Map<String, List<DummyExercise>> = mapOf(
    "Full Body A" to listOf(
        DummyExercise(
            name = "Barbell Bench Press",
            muscleGroup = "Chest • Compound",
            restSeconds = 120,
            sets = listOf(
                DummySet(1, "60 × 8", "62.5", "8", false),
                DummySet(2, "60 × 8", "62.5", "8", false),
                DummySet(3, "60 × 7", "62.5", "7", false)
            )
        ),
        DummyExercise(
            name = "Romanian Deadlift",
            muscleGroup = "Hamstrings • Hinge",
            restSeconds = 120,
            sets = listOf(
                DummySet(1, "70 × 10", "72.5", "10", false),
                DummySet(2, "70 × 10", "72.5", "10", false),
                DummySet(3, "70 × 9", "72.5", "9", false)
            )
        ),
        DummyExercise(
            name = "Seated Cable Row",
            muscleGroup = "Back • Mid",
            restSeconds = 90,
            sets = listOf(
                DummySet(1, "50 × 10", "52.5", "10", false),
                DummySet(2, "50 × 10", "52.5", "10", false),
                DummySet(3, "50 × 9", "52.5", "9", false)
            )
        )
    ),
    "Full Body B" to listOf(
        DummyExercise(
            name = "Barbell Back Squat",
            muscleGroup = "Legs • Compound",
            restSeconds = 120,
            sets = listOf(
                DummySet(1, "80 × 8", "82.5", "8", false),
                DummySet(2, "80 × 8", "82.5", "8", false),
                DummySet(3, "80 × 7", "82.5", "7", false)
            )
        ),
        DummyExercise(
            name = "Incline Dumbbell Press",
            muscleGroup = "Chest • Upper",
            restSeconds = 90,
            sets = listOf(
                DummySet(1, "24 × 10", "26", "10", false),
                DummySet(2, "24 × 9", "26", "9", false),
                DummySet(3, "24 × 8", "26", "8", false)
            )
        ),
        DummyExercise(
            name = "Lat Pulldown",
            muscleGroup = "Back • Width",
            restSeconds = 90,
            sets = listOf(
                DummySet(1, "55 × 10", "57.5", "10", false),
                DummySet(2, "55 × 10", "57.5", "10", false),
                DummySet(3, "55 × 9", "57.5", "9", false)
            )
        )
    ),
    "Full Body C" to listOf(
        DummyExercise(
            name = "Overhead Press",
            muscleGroup = "Shoulders • Compound",
            restSeconds = 120,
            sets = listOf(
                DummySet(1, "40 × 8", "42.5", "8", false),
                DummySet(2, "40 × 8", "42.5", "8", false),
                DummySet(3, "40 × 6", "42.5", "6", false)
            )
        ),
        DummyExercise(
            name = "Walking Lunges",
            muscleGroup = "Legs • Unilateral",
            restSeconds = 90,
            sets = listOf(
                DummySet(1, "16 × 10", "18", "10", false),
                DummySet(2, "16 × 10", "18", "10", false),
                DummySet(3, "16 × 10", "18", "10", false)
            )
        ),
        DummyExercise(
            name = "Dumbbell Bicep Curl",
            muscleGroup = "Arms • Isolation",
            restSeconds = 60,
            sets = listOf(
                DummySet(1, "10 × 12", "12.5", "10", false),
                DummySet(2, "10 × 12", "12.5", "10", false),
                DummySet(3, "10 × 10", "12.5", "10", false)
            )
        )
    )
)

val initialWeek = listOf(
    DummyDayStatus("mon", "M", "Monday", "Lift", SessionType.LIFT, "Full Body A", isCompleted = true, isToday = false, isPast = true, pastSummary = "Volume: 4,820 kg • 9 sets logged"),
    DummyDayStatus("tue", "T", "Tuesday", "Run", SessionType.RUN, "Easy Run", isCompleted = true, isToday = false, isPast = true, pastSummary = "Distance: 5.4 km • Avg Pace: 05:24 /km"),
    DummyDayStatus("wed", "W", "Wednesday", "Lift", SessionType.LIFT, "Full Body B", isCompleted = false, isToday = true, isPast = false),
    DummyDayStatus("thu", "T", "Thursday", "Run", SessionType.RUN, "Easy Run", isCompleted = false, isToday = false, isPast = false, targetDistanceKm = "5.0", targetPace = "05:20 /km"),
    DummyDayStatus("fri", "F", "Friday", "Lift", SessionType.LIFT, "Full Body C", isCompleted = false, isToday = false, isPast = false),
    DummyDayStatus("sat", "S", "Saturday", "Long", SessionType.RUN, "Long Run", isCompleted = false, isToday = false, isPast = false, targetDistanceKm = "10.0", targetPace = "05:45 /km"),
    DummyDayStatus("sun", "S", "Sunday", "Rest", SessionType.REST, "Rest Day", isCompleted = false, isToday = false, isPast = false)
)