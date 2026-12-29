package com.example.hybridtracker.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
private fun PlaceholderLayout(title: String, metric: String, subtitle: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = title, style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = metric,
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = subtitle, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun TodayScreen() = PlaceholderLayout("Today", "Mon • Upper Body", "Scheduled workout hub")

@Composable
fun LiftScreen() = PlaceholderLayout("Lift", "00:90", "Sets, reps & rest timer")

@Composable
fun RunScreen() = PlaceholderLayout("Run", "05:12 /km", "GPS pace & live timer")

@Composable
fun StatsScreen() = PlaceholderLayout("Stats", "12,450 kg", "Weekly volume & distance")