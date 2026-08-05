package com.example.service

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.domain.LocationTelemetryManager
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.Granularity
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import java.util.Locale

/**
 * Foreground Service that utilizes FusedLocationProviderClient to track user's bike rides
 * continuously in the background, keeping CPU active via WakeLock and capturing location points
 * even when the screen is turned off or the app is minimized.
 */
class TelemetryForegroundService : Service() {

    companion object {
        const val CHANNEL_ID = "breezeride_live_telemetry_channel"
        const val NOTIFICATION_ID = 1001

        const val ACTION_START = "com.example.ACTION_START_RIDE"
        const val ACTION_STOP = "com.example.ACTION_STOP_RIDE"
        const val ACTION_UPDATE_STATS = "com.example.ACTION_UPDATE_STATS"

        const val EXTRA_SPEED = "extra_speed"
        const val EXTRA_LEAN_ANGLE = "extra_lean_angle"
        const val EXTRA_IS_RECORDING = "extra_is_recording"

        fun startService(context: Context, speed: Double = 0.0, leanAngle: Int = 0, isRecording: Boolean = true) {
            val intent = Intent(context, TelemetryForegroundService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_SPEED, speed)
                putExtra(EXTRA_LEAN_ANGLE, leanAngle)
                putExtra(EXTRA_IS_RECORDING, isRecording)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stopService(context: Context) {
            val intent = Intent(context, TelemetryForegroundService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }

        fun updateNotification(context: Context, speed: Double, leanAngle: Int, isRecording: Boolean) {
            val intent = Intent(context, TelemetryForegroundService::class.java).apply {
                action = ACTION_UPDATE_STATS
                putExtra(EXTRA_SPEED, speed)
                putExtra(EXTRA_LEAN_ANGLE, leanAngle)
                putExtra(EXTRA_IS_RECORDING, isRecording)
            }
            context.startService(intent)
        }
    }

    private var fusedLocationClient: FusedLocationProviderClient? = null
    private var locationCallback: LocationCallback? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private var isTrackingActive = false

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopLocationTracking()
                stopForeground(true)
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_START -> {
                val speed = intent.getDoubleExtra(EXTRA_SPEED, 0.0)
                val leanAngle = intent.getIntExtra(EXTRA_LEAN_ANGLE, 0)
                val isRecording = intent.getBooleanExtra(EXTRA_IS_RECORDING, true)

                val notification = buildNotification(speed, leanAngle, isRecording, "GPS Tracking Active (Screen-Off Protected)")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    startForeground(
                        NOTIFICATION_ID,
                        notification,
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
                    )
                } else {
                    startForeground(NOTIFICATION_ID, notification)
                }

                if (isRecording) {
                    startLocationTracking()
                }
            }
            ACTION_UPDATE_STATS -> {
                val speed = intent.getDoubleExtra(EXTRA_SPEED, 0.0)
                val leanAngle = intent.getIntExtra(EXTRA_LEAN_ANGLE, 0)
                val isRecording = intent.getBooleanExtra(EXTRA_IS_RECORDING, true)

                val notification = buildNotification(speed, leanAngle, isRecording, "GPS Tracking Active (Screen-Off Protected)")
                val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                notificationManager.notify(NOTIFICATION_ID, notification)

                if (isRecording && !isTrackingActive) {
                    startLocationTracking()
                } else if (!isRecording && isTrackingActive) {
                    stopLocationTracking()
                }
            }
        }
        return START_STICKY
    }

    private fun startLocationTracking() {
        if (isTrackingActive) return
        isTrackingActive = true

        // Acquire Partial WakeLock to ensure CPU remains running when screen is off during bike rides
        try {
            val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
            wakeLock = powerManager.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "BreezeRide:RideLocationWakeLock").apply {
                acquire(4 * 60 * 60 * 1000L) // 4 hours maximum timeout safety
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // Configure high-accuracy FusedLocationProviderClient requests for bike rides
        val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 2000L)
            .setMinUpdateIntervalMillis(1000L)
            .setGranularity(Granularity.GRANULARITY_PERMISSION_LEVEL)
            .setWaitForAccurateLocation(false)
            .build()

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                val location = locationResult.lastLocation ?: return

                // Pass live location update to LocationTelemetryManager even when screen is off
                LocationTelemetryManager.activeInstance?.onGpsLocationUpdated(location)

                // Refresh lockscreen / notification stats
                val currentTelemetry = LocationTelemetryManager.activeInstance?.telemetryState?.value
                val currentSpeed = if (location.hasSpeed()) (location.speed * 2.23694) else (currentTelemetry?.currentSpeedMph ?: 0.0)
                val displaySpeed = if (currentTelemetry?.useMetric == true) currentSpeed * 1.60934 else currentSpeed
                val leanAngle = currentTelemetry?.currentLeanAngle ?: 0

                val notification = buildNotification(
                    speed = displaySpeed,
                    leanAngle = leanAngle,
                    isRecording = true,
                    statusDetail = "GPS Fixed • Screen Off Tracking Active 🚲"
                )
                val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                notificationManager.notify(NOTIFICATION_ID, notification)
            }
        }

        try {
            val fineGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
            val coarseGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

            if (fineGranted || coarseGranted) {
                fusedLocationClient?.requestLocationUpdates(
                    locationRequest,
                    locationCallback!!,
                    mainLooper
                )
            }
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
    }

    private fun stopLocationTracking() {
        isTrackingActive = false
        try {
            locationCallback?.let {
                fusedLocationClient?.removeLocationUpdates(it)
            }
            if (wakeLock?.isHeld == true) {
                wakeLock?.release()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun buildNotification(
        speed: Double,
        leanAngle: Int,
        isRecording: Boolean,
        statusDetail: String = "Guardian Active 🛡️"
    ): android.app.Notification {
        val activityIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, activityIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, TelemetryForegroundService::class.java).apply { action = ACTION_STOP }
        val stopPendingIntent = PendingIntent.getService(
            this, 1, stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val unitText = if (LocationTelemetryManager.activeInstance?.telemetryState?.value?.useMetric == true) "km/h" else "mph"
        val speedText = String.format(Locale.US, "%.0f %s", speed, unitText)
        val titleText = if (isRecording) "🚲 BreezeRide Active Bike Ride" else "🚲 BreezeRide Standby"
        val contentText = "Speed: $speedText | Lean: ${kotlin.math.abs(leanAngle)}° | $statusDetail"

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(titleText)
            .setContentText(contentText)
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC) // Visible on Lock Screen
            .addAction(android.R.drawable.ic_media_pause, "STOP RIDE", stopPendingIntent)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "BreezeRide Telemetry & Background Ride Tracker",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Ongoing GPS bike ride tracking in system notification shade & lock screen"
                setSound(null, null)
                enableVibration(false)
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        stopLocationTracking()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
