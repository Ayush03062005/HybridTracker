package com.example.hybridtracker.service

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.location.Location
import android.os.Build
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import com.example.hybridtracker.MainActivity
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GeoPoint(
    val latitude: Double,
    val longitude: Double,
    val altitude: Double
)

data class RunTrackingState(
    val isTracking: Boolean = false,
    val isPaused: Boolean = false,
    val hasGpsSignal: Boolean = false,
    val elapsedSeconds: Int = 0,
    val distanceMeters: Double = 0.0,
    val elevationGainMeters: Double = 0.0,
    val routePoints: List<GeoPoint> = emptyList()
) {
    val distanceKm: Double get() = distanceMeters / 1000.0
    val avgPacePerKm: String
        get() {
            if (distanceKm < 0.05 || elapsedSeconds == 0) return "--:--"
            val secPerKm = (elapsedSeconds / distanceKm).toInt()
            return "%02d:%02d".format(secPerKm / 60, secPerKm % 60)
        }
}

class RunTrackingService : Service() {

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var timerJob: Job? = null
    private var lastLocation: Location? = null

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            val location = result.lastLocation ?: return
            _state.update { it.copy(hasGpsSignal = true) }

            val current = _state.value
            if (!current.isTracking || current.isPaused) return

            // Ignore very inaccurate GPS jumps (> 25m accuracy radius)
            if (location.hasAccuracy() && location.accuracy > 25f) return

            var addedDistance = 0.0
            var addedElevation = 0.0

            lastLocation?.let { prev ->
                val d = prev.distanceTo(location).toDouble()
                if (d >= 2.0) { // Filter tiny standing jitter
                    addedDistance = d
                    val elevDiff = location.altitude - prev.altitude
                    if (elevDiff > 0.5 && elevDiff < 20.0) {
                        addedElevation = elevDiff
                    }
                    lastLocation = location
                }
            } ?: run {
                lastLocation = location
            }

            if (addedDistance > 0.0 || current.routePoints.isEmpty()) {
                val point = GeoPoint(location.latitude, location.longitude, location.altitude)
                _state.update {
                    it.copy(
                        distanceMeters = it.distanceMeters + addedDistance,
                        elevationGainMeters = it.elevationGainMeters + addedElevation,
                        routePoints = it.routePoints + point
                    )
                }
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> startRun()
            ACTION_PAUSE -> pauseRun()
            ACTION_RESUME -> resumeRun()
            ACTION_STOP -> stopRun()
        }
        return START_NOT_STICKY
    }

    @SuppressLint("MissingPermission")
    private fun startRun() {
        lastLocation = null
        _state.value = RunTrackingState(isTracking = true, isPaused = false)
        startForeground(NOTIFICATION_ID, buildNotification())

        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 3000L)
            .setMinUpdateDistanceMeters(2f)
            .build()

        fusedLocationClient.requestLocationUpdates(
            request,
            locationCallback,
            Looper.getMainLooper()
        )
        startClock()
    }

    private fun pauseRun() {
        timerJob?.cancel()
        _state.update { it.copy(isPaused = true) }
        updateNotification()
    }

    private fun resumeRun() {
        lastLocation = null // Prevent drawing a straight jump line from where you paused
        _state.update { it.copy(isPaused = false) }
        startClock()
    }

    private fun stopRun() {
        timerJob?.cancel()
        fusedLocationClient.removeLocationUpdates(locationCallback)
        _state.update { it.copy(isTracking = false, isPaused = false) }
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun startClock() {
        timerJob?.cancel()
        timerJob = serviceScope.launch {
            while (_state.value.isTracking && !_state.value.isPaused) {
                delay(1000L)
                _state.update { it.copy(elapsedSeconds = it.elapsedSeconds + 1) }
                updateNotification()
            }
        }
    }

    private fun buildNotification(): Notification {
        val s = _state.value
        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val status = if (s.isPaused) "Paused" else "Running"
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("$status • %.2f km".format(s.distanceKm))
            .setContentText("Time: ${formatClock(s.elapsedSeconds)}  •  Pace: ${s.avgPacePerKm} /km")
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setOnlyAlertOnce(true)
            .setOngoing(true)
            .setContentIntent(pendingIntent)
            .build()
    }

    private fun updateNotification() {
        val manager = getSystemService(NotificationManager::class.java)
        manager.notify(NOTIFICATION_ID, buildNotification())
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Live Run Tracking",
                NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun formatClock(totalSeconds: Int): String =
        "%02d:%02d".format(totalSeconds / 60, totalSeconds % 60)

    override fun onDestroy() {
        timerJob?.cancel()
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        const val CHANNEL_ID = "run_tracking_channel"
        const val NOTIFICATION_ID = 1002
        const val ACTION_START = "ACTION_START_RUN"
        const val ACTION_PAUSE = "ACTION_PAUSE_RUN"
        const val ACTION_RESUME = "ACTION_RESUME_RUN"
        const val ACTION_STOP = "ACTION_STOP_RUN"

        private val _state = MutableStateFlow(RunTrackingState())
        val state: StateFlow<RunTrackingState> = _state.asStateFlow()

        fun start(context: Context) {
            val intent = Intent(context, RunTrackingService::class.java).apply { action = ACTION_START }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun pause(context: Context) {
            context.startService(Intent(context, RunTrackingService::class.java).apply { action = ACTION_PAUSE })
        }

        fun resume(context: Context) {
            context.startService(Intent(context, RunTrackingService::class.java).apply { action = ACTION_RESUME })
        }

        fun stop(context: Context) {
            context.startService(Intent(context, RunTrackingService::class.java).apply { action = ACTION_STOP })
        }
    }
}