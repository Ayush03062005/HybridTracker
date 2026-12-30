package com.example.hybridtracker.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.hybridtracker.data.local.*
import com.example.hybridtracker.service.RestTimerService
import com.example.hybridtracker.ui.screens.DummyDayStatus
import com.example.hybridtracker.ui.screens.DummyExercise
import com.example.hybridtracker.ui.screens.DummySet
import com.example.hybridtracker.ui.screens.SessionType
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate

class HybridViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = HybridDatabase.getInstance(application).hybridDao()

    private val _activeSplit = MutableStateFlow("Full Body A")
    private val _prMessage = MutableStateFlow<String?>(null)

    private var latestWeekEntities: List<WeeklyScheduleEntity> = emptyList()
    private var latestExercisesWithSets: List<ExerciseWithSets> = emptyList()

    val workoutLogs: StateFlow<List<WorkoutLogEntity>> = dao.observeWorkoutLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val runLogs: StateFlow<List<RunLogEntity>> = dao.observeRunLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val uiState: StateFlow<HybridUiState> = combine(
        dao.observeWeek(),
        dao.observeAllExercisesWithSets(),
        _activeSplit,
        RestTimerService.remainingSeconds,
        RestTimerService.isRunning
    ) { weekEntities, exercisesWithSets, activeSplit, restSeconds, timerRunning ->
        latestWeekEntities = weekEntities
        latestExercisesWithSets = exercisesWithSets

        val todayIndex = LocalDate.now().dayOfWeek.value - 1 // Mon=0 ... Sun=6

        val weekUi = weekEntities.map { e ->
            DummyDayStatus(
                id = e.id,
                dayLetter = e.dayLetter,
                dayName = e.dayName,
                label = e.label,
                sessionType = e.sessionType,
                workoutTitle = e.workoutTitle,
                isCompleted = e.isCompleted,
                isToday = e.sortOrder == todayIndex,
                isPast = e.sortOrder < todayIndex,
                isOverridden = e.isOverridden,
                targetDistanceKm = e.targetDistanceKm,
                targetPace = e.targetPace,
                pastSummary = e.pastSummary
            )
        }

        val groupedWorkouts = exercisesWithSets.groupBy { it.exercise.splitName }
            .mapValues { (_, items) ->
                items.map { item ->
                    DummyExercise(
                        name = item.exercise.name,
                        muscleGroup = item.exercise.muscleGroup,
                        restSeconds = item.exercise.restSeconds,
                        sets = item.sets.sortedBy { it.setNumber }.map { s ->
                            DummySet(
                                setNumber = s.setNumber,
                                previous = s.previous,
                                kg = s.kg,
                                reps = s.reps,
                                isDone = s.isDone
                            )
                        }
                    )
                }
            }

        HybridUiState(
            week = weekUi,
            workoutsBySplit = groupedWorkouts,
            activeSplit = activeSplit,
            remainingRestSeconds = restSeconds,
            isRestTimerRunning = timerRunning,
            prMessage = _prMessage.value
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HybridUiState()
    )

    init {
        viewModelScope.launch {
            DatabaseSeeder.seedIfEmpty(dao)
        }
    }

    fun selectSplit(split: String) {
        _activeSplit.value = split
    }

    fun saveCompletedRun(
        distanceKm: Double,
        elapsedSeconds: Int,
        avgPacePerKm: String,
        elevationGainM: Double
    ) {
        if (elapsedSeconds < 5) return
        viewModelScope.launch {
            dao.insertRunLog(
                RunLogEntity(
                    dateMillis = System.currentTimeMillis(),
                    distanceKm = distanceKm,
                    elapsedSeconds = elapsedSeconds,
                    avgPacePerKm = avgPacePerKm,
                    elevationGainM = elevationGainM
                )
            )
        }
    }

    fun updateDaySchedule(
        dayId: String,
        newType: SessionType,
        newTitle: String,
        isOverride: Boolean,
        targetDistanceKm: String,
        targetPace: String
    ) {
        val current = latestWeekEntities.firstOrNull { it.id == dayId } ?: return
        val todayIndex = LocalDate.now().dayOfWeek.value - 1
        viewModelScope.launch {
            dao.updateDay(
                current.copy(
                    sessionType = newType,
                    workoutTitle = newTitle,
                    label = when (newType) {
                        SessionType.RUN -> if (newTitle == "Long Run") "Long" else "Run"
                        else -> newType.label
                    },
                    isOverridden = isOverride,
                    targetDistanceKm = targetDistanceKm,
                    targetPace = targetPace
                )
            )
            if (current.sortOrder == todayIndex && newType == SessionType.LIFT) {
                _activeSplit.value = newTitle
            }
        }
    }

    fun addExerciseToSplit(
        split: String,
        name: String,
        muscleGroup: String,
        setsCount: Int,
        restSeconds: Int
    ) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return

        viewModelScope.launch {
            val nextOrder = latestExercisesWithSets.count { it.exercise.splitName == split }
            val exId = dao.insertExercise(
                ExerciseTemplateEntity(
                    splitName = split,
                    name = cleanName,
                    muscleGroup = muscleGroup.trim().ifEmpty { "Custom" },
                    restSeconds = restSeconds.coerceAtLeast(15),
                    sortOrder = nextOrder
                )
            )
            val sets = List(setsCount.coerceIn(1, 10)) { idx ->
                SetTemplateEntity(
                    exerciseId = exId,
                    setNumber = idx + 1,
                    previous = "-",
                    kg = "0",
                    reps = "10",
                    isDone = false
                )
            }
            dao.insertSets(sets)
        }
    }

    fun removeExerciseFromSplit(split: String, exerciseIndex: Int) {
        val splitItems = latestExercisesWithSets.filter { it.exercise.splitName == split }
        val target = splitItems.getOrNull(exerciseIndex) ?: return
        viewModelScope.launch {
            dao.deleteExercise(target.exercise)
        }
    }

    fun toggleSet(exerciseIndex: Int, setIndex: Int) {
        val splitItems = latestExercisesWithSets.filter { it.exercise.splitName == _activeSplit.value }
        val item = splitItems.getOrNull(exerciseIndex) ?: return
        val targetSet = item.sets.sortedBy { it.setNumber }.getOrNull(setIndex) ?: return
        val nowDone = !targetSet.isDone

        viewModelScope.launch {
            dao.updateSet(targetSet.copy(isDone = nowDone))
        }
        if (nowDone) {
            startRestTimer(item.exercise.restSeconds, item.exercise.name)
        }
    }

    fun addSet(exerciseIndex: Int) {
        val splitItems = latestExercisesWithSets.filter { it.exercise.splitName == _activeSplit.value }
        val item = splitItems.getOrNull(exerciseIndex) ?: return
        val sortedSets = item.sets.sortedBy { it.setNumber }
        val last = sortedSets.lastOrNull()

        viewModelScope.launch {
            dao.insertSet(
                SetTemplateEntity(
                    exerciseId = item.exercise.id,
                    setNumber = sortedSets.size + 1,
                    previous = last?.previous ?: "-",
                    kg = last?.kg ?: "0",
                    reps = last?.reps ?: "10",
                    isDone = false
                )
            )
        }
    }

    fun removeSet(exerciseIndex: Int) {
        val splitItems = latestExercisesWithSets.filter { it.exercise.splitName == _activeSplit.value }
        val item = splitItems.getOrNull(exerciseIndex) ?: return
        val sortedSets = item.sets.sortedBy { it.setNumber }
        if (sortedSets.size <= 1) return

        viewModelScope.launch {
            dao.deleteSet(sortedSets.last())
        }
    }

    fun dismissRestTimer() {
        RestTimerService.stop(getApplication())
    }

    private fun startRestTimer(seconds: Int, exerciseName: String) {
        RestTimerService.start(getApplication(), seconds, exerciseName)
    }
}