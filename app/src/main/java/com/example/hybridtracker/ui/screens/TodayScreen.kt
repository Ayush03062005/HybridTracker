package com.example.hybridtracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import android.content.Context
import androidx.compose.ui.platform.LocalContext
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(
    week: List<DummyDayStatus>,
    workoutsBySplit: Map<String, List<DummyExercise>>,
    weeklyVolumeKg: Double,
    weeklyDistanceKm: Double,
    onUpdateDay: (
        dayId: String,
        newType: SessionType,
        newTitle: String,
        isOverride: Boolean,
        targetDistanceKm: String,
        targetPace: String
    ) -> Unit,
    onAddExercise: (
        split: String,
        name: String,
        muscleGroup: String,
        setsCount: Int,
        restSeconds: Int
    ) -> Unit,
    onRemoveExercise: (split: String, exerciseIndex: Int) -> Unit,
    onStartWorkout: () -> Unit = {}
) {
    var selectedDay by remember { mutableStateOf<DummyDayStatus?>(null) }
    var showWeeklyEditor by remember { mutableStateOf(false) }
    var editingTemplateDay by remember { mutableStateOf<DummyDayStatus?>(null) }

    if (week.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
        return
    }

    val today = week.firstOrNull { it.isToday } ?: week.first()
    val todayWorkout = workoutsBySplit[today.workoutTitle] ?: emptyList()
    val exerciseCount = todayWorkout.size
    val totalSets = todayWorkout.sumOf { it.sets.size }
    val context = LocalContext.current
    val currentWeek = remember { getCurrentTrainingWeek(context) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Header
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "${today.dayName.uppercase()} • WEEK $currentWeek",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Today's Session",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        // Option 1 Hero Workout Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = when (today.sessionType) {
                                SessionType.LIFT -> "STRENGTH"
                                SessionType.RUN -> "RUN"
                                SessionType.REST -> "RECOVERY"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "W$currentWeek",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Text(
                        text = today.workoutTitle,
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = MaterialTheme.colorScheme.background,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .padding(vertical = 14.dp, horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        when (today.sessionType) {
                            SessionType.LIFT -> {
                                HeroStatItem(value = "$exerciseCount", label = "EXERCISES")
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .height(28.dp)
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                )
                                HeroStatItem(value = "$totalSets", label = "SETS")
                            }
                            SessionType.RUN -> {
                                HeroStatItem(value = today.targetDistanceKm, label = "KM")
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .height(28.dp)
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                )
                                HeroStatItem(value = today.targetPace, label = "TARGET PACE")
                            }
                            SessionType.REST -> {
                                HeroStatItem(value = "Active", label = "RECOVERY")
                            }
                        }
                    }

                    Button(
                        onClick = onStartWorkout,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Text(
                            text = when (today.sessionType) {
                                SessionType.LIFT -> "Start Workout"
                                SessionType.RUN -> "Start Run"
                                SessionType.REST -> "Log Optional Session"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Clickable Weekly Strip + Edit Weekly Plan trigger
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "This Week",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Edit Weekly Plan",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable { showWeeklyEditor = true }
                    )
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        week.forEach { day ->
                            DayPill(day = day, onClick = { selectedDay = day })
                        }
                    }
                }
            }
        }

        // Hybrid Totals Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricMiniCard(
                    label = "Volume",
                    value = "%,.0f kg".format(weeklyVolumeKg),
                    modifier = Modifier.weight(1f)
                )
                MetricMiniCard(
                    label = "Distance",
                    value = "%.1f km".format(weeklyDistanceKm),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    // Bottom Sheet 1: Tapping a Day Pill (Past Summary OR Upcoming/Today Editor)
    selectedDay?.let { day ->
        ModalBottomSheet(
            onDismissRequest = { selectedDay = null },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            if (day.isPast) {
                PastDaySheetContent(day = day, onClose = { selectedDay = null })
            } else {
                EditDaySheetContent(
                    day = day,
                    workoutsBySplit = workoutsBySplit,
                    onAddExercise = onAddExercise,
                    onRemoveExercise = onRemoveExercise,
                    onSave = { updatedType, updatedTitle, isOverride, dist, pace ->
                        onUpdateDay(day.id, updatedType, updatedTitle, isOverride, dist, pace)
                        selectedDay = null
                    }
                )
            }
        }
    }

    // Bottom Sheet 2: Weekly Template List ("Edit Weekly Plan")
    if (showWeeklyEditor) {
        ModalBottomSheet(
            onDismissRequest = { showWeeklyEditor = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 8.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Edit Weekly Plan",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Tap any day below to customize its routine or edit exercises.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                week.forEach { day ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.background)
                            .clickable {
                                showWeeklyEditor = false
                                editingTemplateDay = day
                            }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = day.dayName,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = day.workoutTitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }

    // Bottom Sheet 3: Editing a Day's Repeating Template (Always editable, even Mon/Tue)
    editingTemplateDay?.let { day ->
        ModalBottomSheet(
            onDismissRequest = { editingTemplateDay = null },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            EditDaySheetContent(
                day = day,
                workoutsBySplit = workoutsBySplit,
                onAddExercise = onAddExercise,
                onRemoveExercise = onRemoveExercise,
                onSave = { updatedType, updatedTitle, isOverride, dist, pace ->
                    onUpdateDay(day.id, updatedType, updatedTitle, isOverride, dist, pace)
                    editingTemplateDay = null
                }
            )
        }
    }
}

@Composable
private fun DayPill(day: DummyDayStatus, onClick: () -> Unit) {
    val bgColor = when {
        day.isToday -> MaterialTheme.colorScheme.primary
        day.isCompleted -> MaterialTheme.colorScheme.surfaceVariant
        else -> MaterialTheme.colorScheme.background
    }
    val textColor = when {
        day.isToday -> MaterialTheme.colorScheme.onPrimary
        day.isCompleted -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.clickable { onClick() }
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(bgColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = day.dayLetter,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
            }
            if (day.isOverridden) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                )
            }
        }
        Text(
            text = day.label,
            style = MaterialTheme.typography.bodySmall,
            color = if (day.isToday) MaterialTheme.colorScheme.onBackground
            else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PastDaySheetContent(day: DummyDayStatus, onClose: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "${day.dayName} • Completed",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = day.workoutTitle,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background, RoundedCornerShape(12.dp))
                .padding(16.dp)
        ) {
            Text(
                text = day.pastSummary.ifEmpty { "Workout logged" },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Button(
            onClick = onClose,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Close")
        }
    }
}

@Composable
private fun EditDaySheetContent(
    day: DummyDayStatus,
    workoutsBySplit: Map<String, List<DummyExercise>>,
    onAddExercise: (split: String, name: String, muscleGroup: String, setsCount: Int, restSeconds: Int) -> Unit,
    onRemoveExercise: (split: String, exerciseIndex: Int) -> Unit,
    onSave: (SessionType, String, Boolean, String, String) -> Unit
) {
    var selectedType by remember { mutableStateOf(day.sessionType) }

    val liftOptions = listOf("Full Body A", "Full Body B", "Full Body C")
    val runOptions = listOf("Easy Run", "Tempo Run", "Long Run")

    var selectedTitle by remember(selectedType) {
        mutableStateOf(
            when (selectedType) {
                SessionType.LIFT -> if (day.workoutTitle in liftOptions) day.workoutTitle else liftOptions.first()
                SessionType.RUN -> if (day.workoutTitle in runOptions) day.workoutTitle else runOptions.first()
                SessionType.REST -> "Rest Day"
            }
        )
    }

    var targetDistance by remember { mutableStateOf(day.targetDistanceKm) }
    var targetPace by remember { mutableStateOf(day.targetPace) }

    var showAddForm by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }
    var newMuscle by remember { mutableStateOf("") }
    var newSets by remember { mutableStateOf("3") }
    var newRestSec by remember { mutableStateOf("90") }

    val previewExercises = workoutsBySplit[selectedTitle] ?: emptyList()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 8.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "${day.dayName} • ${if (selectedType == SessionType.LIFT) selectedTitle else "Planned Session"}",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SessionType.entries.forEach { type ->
                FilterChip(
                    selected = selectedType == type,
                    onClick = { selectedType = type },
                    label = { Text(type.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        }

        when (selectedType) {
            SessionType.LIFT -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    liftOptions.forEach { split ->
                        val isSelected = selectedTitle == split
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.surfaceVariant
                            else MaterialTheme.colorScheme.background,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedTitle = split }
                        ) {
                            Text(
                                text = split.replace("Full Body ", "Full "),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 10.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // Editable Exercises List
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background, RoundedCornerShape(12.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "EXERCISES (${previewExercises.size})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (showAddForm) "Cancel" else "+ Add Exercise",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.clickable { showAddForm = !showAddForm }
                        )
                    }

                    previewExercises.forEachIndexed { idx, ex ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = ex.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${ex.muscleGroup} • ${ex.sets.size} sets",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "✕",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .clickable { onRemoveExercise(selectedTitle, idx) }
                                    .padding(8.dp)
                            )
                        }
                    }

                    if (showAddForm) {
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = newName,
                            onValueChange = { newName = it },
                            label = { Text("Exercise name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = newMuscle,
                            onValueChange = { newMuscle = it },
                            label = { Text("Muscle group (optional)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = newSets,
                                onValueChange = { newSets = it },
                                label = { Text("Sets") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = newRestSec,
                                onValueChange = { newRestSec = it },
                                label = { Text("Rest (s)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Button(
                            onClick = {
                                onAddExercise(
                                    selectedTitle,
                                    newName,
                                    newMuscle,
                                    newSets.toIntOrNull() ?: 3,
                                    newRestSec.toIntOrNull() ?: 90
                                )
                                newName = ""
                                newMuscle = ""
                                showAddForm = false
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Text("Add to $selectedTitle", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            SessionType.RUN -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    runOptions.forEach { run ->
                        val isSelected = selectedTitle == run
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.surfaceVariant
                            else MaterialTheme.colorScheme.background,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedTitle = run }
                        ) {
                            Text(
                                text = run.replace(" Run", ""),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 10.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = targetDistance,
                        onValueChange = { targetDistance = it },
                        label = { Text("Distance (km)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = targetPace,
                        onValueChange = { targetPace = it },
                        label = { Text("Target Pace") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            SessionType.REST -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background, RoundedCornerShape(12.dp))
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Scheduled recovery day. Focus on hydration, sleep, and light mobility.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Button(
            onClick = { onSave(selectedType, selectedTitle, true, targetDistance, targetPace) },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Text("Save for this date only", fontWeight = FontWeight.Bold)
        }

        OutlinedButton(
            onClick = { onSave(selectedType, selectedTitle, false, targetDistance, targetPace) },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Update weekly routine", color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun HeroStatItem(value: String, label: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(text = value, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface)
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun MetricMiniCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = value, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

private fun getCurrentTrainingWeek(context: Context): Int {
    val prefs = context.getSharedPreferences("hybrid_tracker_prefs", Context.MODE_PRIVATE)
    val startKey = "start_epoch_day"
    val todayEpochDay = LocalDate.now().toEpochDay()

    val startEpochDay = if (prefs.contains(startKey)) {
        prefs.getLong(startKey, todayEpochDay)
    } else {
        prefs.edit().putLong(startKey, todayEpochDay).apply()
        todayEpochDay
    }

    val daysElapsed = (todayEpochDay - startEpochDay).coerceAtLeast(0)
    return (daysElapsed / 7).toInt() + 1
}