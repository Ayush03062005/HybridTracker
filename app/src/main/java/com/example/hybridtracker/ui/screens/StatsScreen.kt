package com.example.hybridtracker.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.hybridtracker.data.local.RunLogEntity
import com.example.hybridtracker.data.local.WorkoutLogEntity

private data class WeeklyChartPoint(
    val label: String,
    val value: Float
)

@Composable
fun StatsScreen(
    workoutLogs: List<WorkoutLogEntity>,
    runLogs: List<RunLogEntity>
) {
    var selectedRange by remember { mutableStateOf("6W") }
    val ranges = listOf("4W", "6W", "3M")

    val maxItems = when (selectedRange) {
        "4W" -> 4
        "3M" -> 12
        else -> 6
    }

    val filteredLifts = remember(workoutLogs, maxItems) { workoutLogs.takeLast(maxItems) }
    val filteredRuns = remember(runLogs, maxItems) { runLogs.takeLast(maxItems) }

    val volumeData = remember(filteredLifts) {
        filteredLifts.mapIndexed { idx, log ->
            WeeklyChartPoint("W${idx + 1}", log.totalVolumeKg.toFloat())
        }
    }

    val runDistanceData = remember(filteredRuns) {
        filteredRuns.mapIndexed { idx, log ->
            WeeklyChartPoint("W${idx + 1}", log.distanceKm.toFloat())
        }
    }

    val latestVolume = filteredLifts.lastOrNull()?.totalVolumeKg ?: 0.0
    val latestDistance = filteredRuns.lastOrNull()?.distanceKm ?: 0.0
    val latestPace = filteredRuns.lastOrNull()?.avgPacePerKm ?: "--:--"
    val streakWeeks = if (workoutLogs.isEmpty() && runLogs.isEmpty()) 0 else workoutLogs.size

    val paceSplits = remember(filteredRuns) {
        filteredRuns
            .filter { it.distanceKm > 0.0 && it.avgPacePerKm != "--:--" }
            .takeLast(5)
            .mapIndexed { idx, run ->
                WeeklyChartPoint("R${idx + 1}", parsePaceToMinutes(run.avgPacePerKm))
            }
    }

    val volumeChangeBadge = remember(volumeData) {
        if (volumeData.size >= 2 && volumeData.first().value > 0f) {
            val pct = (((volumeData.last().value - volumeData.first().value) / volumeData.first().value) * 100).toInt()
            if (pct >= 0) "+$pct%" else "$pct%"
        } else {
            "--"
        }
    }

    val accentColor = MaterialTheme.colorScheme.primary

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Header + Range Switcher
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "ANALYTICS",
                        style = MaterialTheme.typography.bodySmall,
                        color = accentColor
                    )
                    Text(
                        text = "Progress & Stats",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                Row(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(10.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ranges.forEach { range ->
                        val isSelected = range == selectedRange
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) accentColor else Color.Transparent,
                            modifier = Modifier.clickable { selectedRange = range }
                        ) {
                            Text(
                                text = range,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // Top 3-Column Summary Strip
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 18.dp, horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatSummaryItem(value = "%,.0f".format(latestVolume), label = "VOL (KG)")
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(28.dp)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    )
                    StatSummaryItem(value = "%.1f".format(latestDistance), label = "DIST (KM)")
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(28.dp)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    )
                    StatSummaryItem(value = "$streakWeeks wks", label = "STREAK")
                }
            }
        }

        // Chart 1: Lifting Volume Line Chart
        item {
            ChartCard(
                title = "Lifting Volume",
                subtitle = "Progressive overload trend (kg)",
                badgeText = volumeChangeBadge
            ) {
                if (volumeData.isEmpty()) {
                    EmptyChartState(message = "No workouts logged yet. Complete a lift session to see your trend.")
                } else {
                    VolumeLineChart(
                        data = volumeData,
                        accentColor = accentColor,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                    )
                }
            }
        }

        // Chart 2: Weekly Distance Bar Chart
        item {
            ChartCard(
                title = "Running Distance",
                subtitle = "Weekly mileage buildup (km)",
                badgeText = "%.1f km".format(latestDistance)
            ) {
                if (runDistanceData.isEmpty()) {
                    EmptyChartState(message = "No runs logged yet. Hit Start Run to track your first session.")
                } else {
                    DistanceBarChart(
                        data = runDistanceData,
                        accentColor = accentColor,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                    )
                }
            }
        }

        // Chart 3: Latest Run Pace Splits
        item {
            ChartCard(
                title = "Last Run Splits",
                subtitle = "Average pace per kilometre (min/km)",
                badgeText = "$latestPace /km"
            ) {
                if (paceSplits.isEmpty()) {
                    EmptyChartState(message = "Finish a run to view your pace breakdown.")
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        val maxPace = paceSplits.maxOf { it.value }
                        paceSplits.forEach { split ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = split.label,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.width(42.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(10.dp)
                                        .background(
                                            MaterialTheme.colorScheme.background,
                                            RoundedCornerShape(5.dp)
                                        )
                                ) {
                                    val fraction = (split.value / maxPace).coerceIn(0.2f, 1f)
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(fraction)
                                            .fillMaxHeight()
                                            .background(accentColor, RoundedCornerShape(5.dp))
                                    )
                                }
                                Text(
                                    text = formatPace(split.value),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.width(42.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatSummaryItem(value: String, label: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ChartCard(
    title: String,
    subtitle: String,
    badgeText: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            content()
        }
    }
}

@Composable
private fun EmptyChartState(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .background(MaterialTheme.colorScheme.background, RoundedCornerShape(12.dp))
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun VolumeLineChart(
    data: List<WeeklyChartPoint>,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            if (data.size < 2) return@Canvas
            val minVal = data.minOf { it.value } * 0.9f
            val maxVal = data.maxOf { it.value } * 1.05f
            val range = (maxVal - minVal).coerceAtLeast(1f)
            val padX = 12.dp.toPx()
            val padY = 12.dp.toPx()
            val chartW = size.width - padX * 2
            val chartH = size.height - padY * 2

            // Subtle horizontal gridlines
            val gridColor = Color(0xFF282830)
            for (i in 0..2) {
                val y = padY + chartH * (i / 2f)
                drawLine(gridColor, Offset(padX, y), Offset(size.width - padX, y), strokeWidth = 2f)
            }

            val points = data.mapIndexed { index, pt ->
                val x = padX + chartW * (index.toFloat() / (data.size - 1))
                val y = padY + chartH * (1f - (pt.value - minVal) / range)
                Offset(x, y)
            }

            // Fill gradient under curve
            val fillPath = Path().apply {
                moveTo(points.first().x, size.height)
                points.forEach { lineTo(it.x, it.y) }
                lineTo(points.last().x, size.height)
                close()
            }
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(accentColor.copy(alpha = 0.25f), Color.Transparent)
                )
            )

            // Main line
            val linePath = Path().apply {
                moveTo(points.first().x, points.first().y)
                points.drop(1).forEach { lineTo(it.x, it.y) }
            }
            drawPath(
                path = linePath,
                color = accentColor,
                style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Dots
            points.forEachIndexed { idx, p ->
                val isLast = idx == points.lastIndex
                drawCircle(
                    color = if (isLast) accentColor else Color(0xFF1C1C21),
                    radius = if (isLast) 9f else 7f,
                    center = p
                )
                drawCircle(
                    color = accentColor,
                    radius = if (isLast) 14f else 7f,
                    center = p,
                    style = Stroke(width = if (isLast) 3f else 4f)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            data.forEach { pt ->
                Text(
                    text = pt.label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun DistanceBarChart(
    data: List<WeeklyChartPoint>,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            if (data.isEmpty()) return@Canvas
            val maxVal = data.maxOf { it.value }.coerceAtLeast(1f)
            val barCount = data.size
            val slotW = size.width / barCount
            val barW = (slotW * 0.48f).coerceAtMost(36.dp.toPx())

            data.forEachIndexed { idx, pt ->
                val barH = (pt.value / maxVal) * (size.height - 12.dp.toPx())
                val x = idx * slotW + (slotW - barW) / 2f
                val y = size.height - barH
                val isLast = idx == data.lastIndex

                drawRoundRect(
                    color = if (isLast) accentColor else accentColor.copy(alpha = 0.35f),
                    topLeft = Offset(x, y),
                    size = Size(barW, barH),
                    cornerRadius = CornerRadius(10f, 10f)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            data.forEach { pt ->
                Text(
                    text = pt.label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun formatPace(decimalMinutes: Float): String {
    val mins = decimalMinutes.toInt()
    val secs = ((decimalMinutes - mins) * 60).toInt()
    return "%02d:%02d".format(mins, secs)
}

private fun parsePaceToMinutes(pace: String): Float {
    val parts = pace.split(":")
    if (parts.size != 2) return 0f
    val mins = parts[0].toFloatOrNull() ?: return 0f
    val secs = parts[1].toFloatOrNull() ?: return 0f
    return mins + (secs / 60f)
}