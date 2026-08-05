package com.example.domain

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.roundToInt

class LocationTelemetryManager(context: Context) : SensorEventListener {

    companion object {
        @Volatile
        var activeInstance: LocationTelemetryManager? = null
    }

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val gyroscope = sensorManager?.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

    private val _telemetryState = MutableStateFlow(TelemetryState())
    val telemetryState: StateFlow<TelemetryState> = _telemetryState.asStateFlow()

    private var rideJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Default)

    private var currentPitch: Float = 0f
    private var currentRoll: Float = 0f
    private var lastGpsLocation: android.location.Location? = null

    init {
        activeInstance = this
        registerSensors()
    }

    private fun registerSensors() {
        accelerometer?.let {
            sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
        gyroscope?.let {
            sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    fun unregisterSensors() {
        sensorManager?.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null) return
        if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
            val ax = event.values[0]
            val ay = event.values[1]
            val az = event.values[2]

            // Calculate roll angle (lean angle when mounted in motorcycle orientation)
            val rollRad = atan2(ax.toDouble(), az.toDouble())
            val rollDeg = Math.toDegrees(rollRad).roundToInt()

            // Constrain lean angle to reasonable bike limits (-60° to +60°)
            val clampedLean = rollDeg.coerceIn(-60, 60)

            _telemetryState.update { state ->
                val newMaxLeft = if (clampedLean < 0) maxOf(state.maxLeanAngleLeft, abs(clampedLean)) else state.maxLeanAngleLeft
                val newMaxRight = if (clampedLean > 0) maxOf(state.maxLeanAngleRight, clampedLean) else state.maxLeanAngleRight
                state.copy(
                    currentLeanAngle = if (state.isRecording) clampedLean else state.currentLeanAngle,
                    maxLeanAngleLeft = newMaxLeft,
                    maxLeanAngleRight = newMaxRight
                )
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    fun toggleRideRecording() {
        val current = _telemetryState.value.isRecording
        if (current) {
            stopRideRecording()
        } else {
            startRideRecording()
        }
    }

    fun startRideRecording() {
        if (_telemetryState.value.isRecording) return

        _telemetryState.update {
            it.copy(
                isRecording = true,
                rideTimeSeconds = 0,
                distanceMiles = 0.0,
                maxSpeedMph = 0.0,
                avgSpeedMph = 0.0,
                maxLeanAngleLeft = 0,
                maxLeanAngleRight = 0,
                trackCoordinates = emptyList(),
                caloriesBurned = 0.0,
                co2SavedKg = 0.0,
                activeMinutes = 0,
                heartRateBpm = 76,
                heartRateZone = "Relaxed Zone"
            )
        }

        rideJob?.cancel()
        rideJob = scope.launch {
            var simStep = 0
            while (_telemetryState.value.isRecording) {
                delay(1000)
                simStep++

                val currentMode = _telemetryState.value.currentRideMode
                
                // Simulated dynamic speed (10 - 24 mph) suitable for casual, school/work commute, or countryside leisure riding
                val targetSpeed = when (currentMode) {
                    RideMode.COMMUTE_WORK_SCHOOL -> {
                        // Regular city/suburb riding, stopping at red lights occasionally
                        if (simStep % 40 < 5) 0.0 // Stopped at light
                        else 12.0 + (simStep % 8) * 1.2
                    }
                    RideMode.LEISURE_EXPLORER -> {
                        // Slow, relaxed, enjoying scenery
                        9.5 + (simStep % 10) * 0.4
                    }
                    RideMode.LITE_EXERCISE -> {
                        // Faster, pushing limits slightly for fitness
                        15.0 + (simStep % 6) * 1.5
                    }
                    RideMode.DAILY_COMMUTE -> {
                        11.0 + (simStep % 12) * 0.8
                    }
                }

                // Smooth simulated lean angles for hobbyists (very safe, 2° to 18°)
                val simulatedLean = if (targetSpeed > 2.0) {
                    when {
                        simStep % 15 < 4 -> -8 - (simStep % 3) // Mild left turn
                        simStep % 15 < 8 -> 6 + (simStep % 4)   // Mild right turn
                        else -> 0
                    }
                } else {
                    0
                }

                _telemetryState.update { state ->
                    val newTime = state.rideTimeSeconds + 1
                    val newDist = state.distanceMiles + (targetSpeed / 3600.0)
                    val newMaxSpeed = maxOf(state.maxSpeedMph, targetSpeed)
                    val newAvgSpeed = if (newTime > 0) (newDist / (newTime / 3600.0)) else 0.0
                    
                    // In hobbyist mode, "gear" can represent standard cassette gear on commuter bikes,
                    // or simulated automatic CVT hub/internal gear hubs (IGH) 1 to 5.
                    val gear = when {
                        targetSpeed < 1.0 -> "N"
                        targetSpeed < 8.0 -> "1"
                        targetSpeed < 12.0 -> "2"
                        targetSpeed < 16.0 -> "3"
                        targetSpeed < 20.0 -> "4"
                        else -> "5"
                    }
                    
                    // Cadence (RPM): Bicyclists measure in cadence rpm (optimal is 75 - 95 RPM)
                    val rpm = if (targetSpeed > 1.0) {
                        (72 + (targetSpeed * 1.5) % 25).roundToInt()
                    } else {
                        0
                    }

                    // Dynamically calculate heart rate based on mode intensity and speed
                    val baseHr = when (currentMode) {
                        RideMode.COMMUTE_WORK_SCHOOL -> 90
                        RideMode.LEISURE_EXPLORER -> 82
                        RideMode.LITE_EXERCISE -> 120
                        RideMode.DAILY_COMMUTE -> 88
                    }
                    val speedModifier = (targetSpeed * 1.8).roundToInt()
                    val hr = (baseHr + speedModifier).coerceIn(65, 165)
                    
                    val hrZone = when {
                        hr < 90 -> "Warm Up / Cool"
                        hr < 115 -> "Fat Burn Zone"
                        hr < 140 -> "Aerobic Fitness"
                        else -> "Peak / Cardiorespiratory"
                    }

                    // Calories calculation based on MET values (MET * 70kg * hours)
                    val MET = currentMode.metValue
                    val burnRateKcalPerSec = (MET * 70.0) / 3600.0
                    val cal = state.caloriesBurned + burnRateKcalPerSec

                    // Carbon offset estimation: 0.402 kg CO2 saved per mile compared to driving a car
                    val co2 = newDist * 0.402

                    // Active minutes (whenever HR is above Fat Burn threshold, i.e., > 95 BPM)
                    val activeMins = if (hr >= 95) (newTime / 60).toInt() else state.activeMinutes

                    val newCoord = GpsCoordinate(
                        latitude = 34.0522 + (newDist * 0.012),
                        longitude = -118.2437 + (newDist * 0.008),
                        altitudeMeters = 260.0 + (simStep % 40) * 1.5,
                        speedMph = targetSpeed
                    )

                    val updatedMaxLeft = maxOf(state.maxLeanAngleLeft, if (simulatedLean < 0) abs(simulatedLean) else 0)
                    val updatedMaxRight = maxOf(state.maxLeanAngleRight, if (simulatedLean > 0) simulatedLean else 0)

                    state.copy(
                        rideTimeSeconds = newTime,
                        distanceMiles = newDist,
                        currentSpeedMph = targetSpeed,
                        maxSpeedMph = newMaxSpeed,
                        avgSpeedMph = newAvgSpeed,
                        currentGear = gear,
                        rpm = rpm,
                        currentLeanAngle = if (state.currentLeanAngle == 0) simulatedLean else state.currentLeanAngle,
                        maxLeanAngleLeft = updatedMaxLeft,
                        maxLeanAngleRight = updatedMaxRight,
                        elevationFt = (850 + (simStep % 30) * 8),
                        distanceToTurnFt = ((500 - (simStep % 15) * 35)).coerceAtLeast(40),
                        trackCoordinates = state.trackCoordinates + newCoord,
                        
                        caloriesBurned = cal,
                        co2SavedKg = co2,
                        activeMinutes = activeMins,
                        heartRateBpm = hr,
                        heartRateZone = hrZone
                    )
                }
            }
        }
    }

    fun stopRideRecording() {
        rideJob?.cancel()
        _telemetryState.update { it.copy(isRecording = false) }
    }

    fun updateRideMode(mode: RideMode) {
        _telemetryState.update { it.copy(currentRideMode = mode) }
    }

    fun updateTwistyProfile(profileName: String) {
        _telemetryState.update { it.copy(twistyProfile = profileName) }
    }

    fun updateActiveRouteName(routeName: String) {
        _telemetryState.update { it.copy(activeRouteName = routeName) }
    }

    fun toggleUnitSystem() {
        _telemetryState.update { it.copy(useMetric = !it.useMetric) }
    }

    /**
     * Process real background location updates from FusedLocationProviderClient
     * Called by TelemetryForegroundService even when screen is off
     */
    fun onGpsLocationUpdated(location: android.location.Location) {
        if (!_telemetryState.value.isRecording) return

        val speedMph = if (location.hasSpeed()) (location.speed * 2.23694) else 0.0
        val distDeltaMiles = lastGpsLocation?.let { prev ->
            val meters = prev.distanceTo(location)
            if (meters > 0.5) (meters / 1609.344) else 0.0
        } ?: 0.0

        lastGpsLocation = location

        _telemetryState.update { state ->
            val newDist = state.distanceMiles + distDeltaMiles
            val newMaxSpeed = maxOf(state.maxSpeedMph, speedMph)
            val newAvgSpeed = if (state.rideTimeSeconds > 0) (newDist / (state.rideTimeSeconds / 3600.0)) else 0.0
            val newCoord = GpsCoordinate(
                latitude = location.latitude,
                longitude = location.longitude,
                altitudeMeters = location.altitude,
                speedMph = speedMph
            )

            state.copy(
                distanceMiles = newDist,
                currentSpeedMph = if (speedMph > 0.1) speedMph else state.currentSpeedMph,
                maxSpeedMph = newMaxSpeed,
                avgSpeedMph = newAvgSpeed,
                elevationFt = (location.altitude * 3.28084).toInt(),
                trackCoordinates = state.trackCoordinates + newCoord
            )
        }
    }
}
