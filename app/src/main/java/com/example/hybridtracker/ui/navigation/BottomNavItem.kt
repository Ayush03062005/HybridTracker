package com.example.hybridtracker.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.DirectionsRun
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    data object Today : BottomNavItem("today", "Today", Icons.Outlined.Home)
    data object Lift : BottomNavItem("lift", "Lift", Icons.Outlined.FitnessCenter)
    data object Run : BottomNavItem("run", "Run", Icons.Outlined.DirectionsRun)
    data object Stats : BottomNavItem("stats", "Stats", Icons.Outlined.BarChart)

    companion object {
        val items = listOf(Today, Lift, Run, Stats)
    }
}