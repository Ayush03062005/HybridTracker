package com.example.hybridtracker.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun LiftScreen() {
    var workoutsBySplit by remember { mutableStateOf(initialLiftWorkouts) }
    val splitKeys = listOf("Full Body A", "Full Body B", "Full Body C")
    val splitLabels = mapOf(
        "Full Body A" to "Mon • A",
        "Full Body B" to "Wed • B",
        "Full Body C" to "Fri • C"
    )
    var activeSplit by remember { mutableStateOf("Full Body B") }

    var remainingSeconds by remember { mutableIntStateOf(0) }
    var isTimerRunning by remember { mutableStateOf(false) }

    LaunchedEffect(isTimerRunning, remainingSeconds) {
        if (isTimerRunning && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds -= 1
        } else if (remainingSeconds == 0) {
            isTimerRunning = false
        }
    }

    val exercises = workoutsBySplit[activeSplit] ?: emptyList()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(
                top = 24.dp,
                bottom = if (isTimerRunning) 96.dp else 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "ACTIVE LIFT",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = activeSplit,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    // Schedule Switcher Pills (Mon / Wed / Fri)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        splitKeys.forEach { split ->
                            val selected = split == activeSplit
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surface,
                                modifier = Modifier.clickable { activeSplit = split }
                            ) {
                                Text(
                                    text = splitLabels[split] ?: split,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            itemsIndexed(exercises) { exerciseIndex, exercise ->
                ExerciseCard(
                    exercise = exercise,
                    onToggleSet = { setIndex ->
                        val updated = exercises.mapIndexed { eIdx, ex ->
                            if (eIdx != exerciseIndex) ex
                            else ex.copy(
                                sets = ex.sets.mapIndexed { sIdx, set ->
                                    if (sIdx != setIndex) set
                                    else {
                                        val nowDone = !set.isDone
                                        if (nowDone) {
                                            remainingSeconds = ex.restSeconds
                                            isTimerRunning = true
                                        }
                                        set.copy(isDone = nowDone)
                                    }
                                }
                            )
                        }
                        workoutsBySplit = workoutsBySplit + (activeSplit to updated)
                    },
                    onAddSet = {
                        val updated = exercises.mapIndexed { eIdx, ex ->
                            if (eIdx != exerciseIndex) ex
                            else {
                                val last = ex.sets.lastOrNull()
                                val newSet = DummySet(
                                    setNumber = ex.sets.size + 1,
                                    previous = last?.previous ?: "-",
                                    kg = last?.kg ?: "0",
                                    reps = last?.reps ?: "10",
                                    isDone = false
                                )
                                ex.copy(sets = ex.sets + newSet)
                            }
                        }
                        workoutsBySplit = workoutsBySplit + (activeSplit to updated)
                    },
                    onRemoveSet = {
                        if (exercise.sets.size > 1) {
                            val updated = exercises.mapIndexed { eIdx, ex ->
                                if (eIdx != exerciseIndex) ex
                                else ex.copy(sets = ex.sets.dropLast(1))
                            }
                            workoutsBySplit = workoutsBySplit + (activeSplit to updated)
                        }
                    }
                )
            }
        }

        AnimatedVisibility(
            visible = isTimerRunning,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it }),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        ) {
            RestTimerBar(
                secondsLeft = remainingSeconds,
                onDismiss = {
                    isTimerRunning = false
                    remainingSeconds = 0
                }
            )
        }
    }
}

@Composable
private fun ExerciseCard(
    exercise: DummyExercise,
    onToggleSet: (Int) -> Unit,
    onAddSet: () -> Unit,
    onRemoveSet: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = exercise.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = exercise.muscleGroup,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Left-aligned Rest & Note Pills
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Outlined.Timer, contentDescription = "Rest", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(16.dp))
                        Text("Rest: ${formatRestLabel(exercise.restSeconds)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Outlined.Description, contentDescription = "Note", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                        Text("Note", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("SET", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(0.8f), textAlign = TextAlign.Center)
                Text("PREV", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1.4f), textAlign = TextAlign.Center)
                Text("KG", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1.2f), textAlign = TextAlign.Center)
                Text("REPS", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1.1f), textAlign = TextAlign.Center)
                Text("✓", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(0.9f), textAlign = TextAlign.Center)
            }

            exercise.sets.forEachIndexed { index, set ->
                SetRow(set = set, onToggle = { onToggleSet(index) })
            }

            // Side-by-side − Remove & + Add Set Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onRemoveSet,
                    enabled = exercise.sets.size > 1,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.height(40.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Text("− Remove", style = MaterialTheme.typography.bodySmall)
                }
                Button(
                    onClick = onAddSet,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    Text("+ Add Set", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun SetRow(set: DummySet, onToggle: () -> Unit) {
    val rowBg = if (set.isDone) MaterialTheme.colorScheme.surfaceVariant
    else MaterialTheme.colorScheme.background

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(rowBg)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("${set.setNumber}", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(0.8f), textAlign = TextAlign.Center)
        Text(set.previous, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1.4f), textAlign = TextAlign.Center)
        Text(set.kg, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1.2f), textAlign = TextAlign.Center)
        Text(set.reps, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1.1f), textAlign = TextAlign.Center)
        Box(
            modifier = Modifier
                .weight(0.9f)
                .clickable { onToggle() },
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (set.isDone) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceVariant
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (set.isDone) {
                    Icon(Icons.Outlined.Check, contentDescription = "Done", tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun RestTimerBar(secondsLeft: Int, onDismiss: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 6.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Outlined.Timer, contentDescription = "Rest Timer", tint = MaterialTheme.colorScheme.primary)
                Text("Rest Timer", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(formatClock(secondsLeft), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Outlined.Close, contentDescription = "Skip rest", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

private fun formatRestLabel(totalSeconds: Int): String {
    return if (totalSeconds < 60) "${totalSeconds}s"
    else {
        val m = totalSeconds / 60
        val s = totalSeconds % 60
        if (s == 0) "${m}m" else "${m}m ${s}s"
    }
}

private fun formatClock(totalSeconds: Int): String = "%02d:%02d".format(totalSeconds / 60, totalSeconds % 60)