package com.example.hybridtracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.hybridtracker.ui.navigation.BottomNavItem
import com.example.hybridtracker.ui.screens.LiftScreen
import com.example.hybridtracker.ui.screens.RunScreen
import com.example.hybridtracker.ui.screens.StatsScreen
import com.example.hybridtracker.ui.screens.TodayScreen
import com.example.hybridtracker.ui.state.HybridViewModel
import com.example.hybridtracker.ui.theme.HybridTrackerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HybridTrackerTheme {
                HybridTrackerApp()
            }
        }
    }
}

@Composable
fun HybridTrackerApp(
    viewModel: HybridViewModel = viewModel()
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val notificationPermissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { /* User granted or denied */ }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            val granted = androidx.core.content.ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val workoutLogs by viewModel.workoutLogs.collectAsStateWithLifecycle()
    val runLogs by viewModel.runLogs.collectAsStateWithLifecycle()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                BottomNavItem.items.forEach { item ->
                    val isSelected = currentRoute == item.route
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = BottomNavItem.Today.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(BottomNavItem.Today.route) {
                TodayScreen(
                    week = uiState.week,
                    workoutsBySplit = uiState.workoutsBySplit,
                    weeklyVolumeKg = uiState.weeklyVolumeKg,
                    weeklyDistanceKm = uiState.weeklyDistanceKm,
                    onUpdateDay = viewModel::updateDaySchedule,
                    onAddExercise = viewModel::addExerciseToSplit,
                    onRemoveExercise = viewModel::removeExerciseFromSplit,
                    onStartWorkout = {
                        navController.navigate(BottomNavItem.Lift.route)
                    }
                )
            }
            composable(BottomNavItem.Lift.route) {
                LiftScreen(
                    activeSplit = uiState.activeSplit,
                    workoutsBySplit = uiState.workoutsBySplit,
                    remainingSeconds = uiState.remainingRestSeconds,
                    isTimerRunning = uiState.isRestTimerRunning,
                    onSelectSplit = viewModel::selectSplit,
                    onToggleSet = viewModel::toggleSet,
                    onAddSet = viewModel::addSet,
                    onRemoveSet = viewModel::removeSet,
                    onDismissTimer = viewModel::dismissRestTimer
                )
            }
            composable(BottomNavItem.Run.route) {
                RunScreen(onFinishRun = viewModel::saveCompletedRun)
            }
            composable(BottomNavItem.Stats.route) {
                StatsScreen(
                    workoutLogs = workoutLogs,
                    runLogs = runLogs
                )
            }
        }
    }
}