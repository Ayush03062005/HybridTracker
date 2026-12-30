package com.example.hybridtracker.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.hybridtracker.service.RunTrackingService

@Composable
fun RunScreen(
    onFinishRun: (distanceKm: Double, elapsedSeconds: Int, avgPacePerKm: String, elevationGainM: Double) -> Unit = { _, _, _, _ -> }
) {
    val context = LocalContext.current
    val state by RunTrackingService.state.collectAsStateWithLifecycle()
    val accentColor = MaterialTheme.colorScheme.primary

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (fineGranted || coarseGranted) {
            RunTrackingService.start(context)
        }
    }

    fun startWithPermissionCheck() {
        val hasFine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (hasFine) {
            RunTrackingService.start(context)
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top ~55%: Live Route Map Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.55f)
                .background(Color(0xFF141418))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val gridColor = Color(0xFF23232A)
                val step = 64.dp.toPx()
                var gx = 0f
                while (gx < size.width) {
                    drawLine(gridColor, Offset(gx, 0f), Offset(gx, size.height), strokeWidth = 2f)
                    gx += step
                }
                var gy = 0f
                while (gy < size.height) {
                    drawLine(gridColor, Offset(0f, gy), Offset(size.width, gy), strokeWidth = 2f)
                    gy += step
                }

                val pts = state.routePoints
                if (pts.size >= 2) {
                    val minLat = pts.minOf { it.latitude }
                    val maxLat = pts.maxOf { it.latitude }
                    val minLng = pts.minOf { it.longitude }
                    val maxLng = pts.maxOf { it.longitude }
                    val latRange = (maxLat - minLat).coerceAtLeast(0.0002)
                    val lngRange = (maxLng - minLng).coerceAtLeast(0.0002)
                    val pad = 48.dp.toPx()
                    val drawW = size.width - pad * 2
                    val drawH = size.height - pad * 2

                    fun toOffset(lat: Double, lng: Double): Offset {
                        val x = pad + ((lng - minLng) / lngRange).toFloat() * drawW
                        val y = pad + (1f - ((lat - minLat) / latRange).toFloat()) * drawH
                        return Offset(x, y)
                    }

                    val path = Path().apply {
                        val first = toOffset(pts.first().latitude, pts.first().longitude)
                        moveTo(first.x, first.y)
                        pts.drop(1).forEach { p ->
                            val o = toOffset(p.latitude, p.longitude)
                            lineTo(o.x, o.y)
                        }
                    }
                    drawPath(
                        path = path,
                        color = accentColor,
                        style = Stroke(width = 10f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                    val lastOffset = toOffset(pts.last().latitude, pts.last().longitude)
                    drawCircle(accentColor.copy(alpha = 0.28f), radius = 26f, center = lastOffset)
                    drawCircle(accentColor, radius = 10f, center = lastOffset)
                } else {
                    // Centered waiting dot before movement starts
                    val center = Offset(size.width / 2f, size.height / 2f)
                    drawCircle(accentColor.copy(alpha = 0.22f), radius = 28f, center = center)
                    drawCircle(accentColor, radius = 10f, center = center)
                }
            }

            // Floating Map Status Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
                ) {
                    Text(
                        text = if (state.hasGpsSignal) "● GPS Ready" else "● Searching GPS",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (state.hasGpsSignal) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
                ) {
                    Text(
                        text = "+${state.elevationGainMeters.toInt()}m elev",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Bottom ~45%: Live Metrics + Controls
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.45f)
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = formatClock(state.elapsedSeconds),
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "ELAPSED TIME",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "%.2f".format(state.distanceKm),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text("KM", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = state.avgPacePerKm,
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text("AVG PACE /KM", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            // State-Driven Run Controls (Strava / NRC style)
            when {
                // 1. Ready to start
                !state.isTracking -> {
                    Button(
                        onClick = { startWithPermissionCheck() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accentColor,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(Icons.Outlined.PlayArrow, contentDescription = "Start Run")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Start Run",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // 2. Actively running
                !state.isPaused -> {
                    Button(
                        onClick = { RunTrackingService.pause(context) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        )
                    ) {
                        Icon(Icons.Outlined.Pause, contentDescription = "Pause Run")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Pause",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // 3. Paused: Resume or Finish
                else -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { RunTrackingService.resume(context) },
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accentColor,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Icon(Icons.Outlined.PlayArrow, contentDescription = "Resume")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Resume",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                onFinishRun(
                                    state.distanceKm,
                                    state.elapsedSeconds,
                                    state.avgPacePerKm,
                                    state.elevationGainMeters
                                )
                                RunTrackingService.stop(context)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp),
                            shape = RoundedCornerShape(16.dp)
                        ){
                            Icon(
                                Icons.Outlined.Stop,
                                contentDescription = "Finish",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Finish",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatClock(totalSeconds: Int): String =
    "%02d:%02d".format(totalSeconds / 60, totalSeconds % 60)