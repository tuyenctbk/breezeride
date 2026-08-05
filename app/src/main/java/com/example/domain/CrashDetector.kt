package com.example.domain

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.sqrt

class CrashDetector(private val context: Context) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private val _crashState = MutableStateFlow(CrashSensorState())
    val crashState: StateFlow<CrashSensorState> = _crashState.asStateFlow()

    private var countdownJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Default)

    init {
        registerSensors()
    }

    fun registerSensors() {
        accelerometer?.let {
            sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
        }
    }

    fun unregisterSensors() {
        sensorManager?.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null || !_crashState.value.isMonitoring) return
        if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
            val x = event.values[0]
            val y = event.values[1]
            val z = event.values[2]

            // Calculate total acceleration magnitude in g (1g = 9.81 m/s²)
            val totalAccelMs2 = sqrt((x * x + y * y + z * z).toDouble())
            val currentG = totalAccelMs2 / 9.81

            _crashState.update { state ->
                val newPeak = maxOf(state.maxPeakGForce, currentG)
                val isSpike = currentG >= state.gForceImpactThreshold

                if (isSpike && !state.isImpactDetected && !state.isSosCountdownActive) {
                    triggerImpactDetected(currentG)
                }

                state.copy(
                    currentGForce = currentG,
                    maxPeakGForce = newPeak
                )
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    fun triggerImpactDetected(gForce: Double = 4.2) {
        _crashState.update {
            it.copy(
                isImpactDetected = true,
                maxPeakGForce = maxOf(it.maxPeakGForce, gForce),
                isPostImpactStillness = true,
                isSosCountdownActive = true,
                countdownRemainingSeconds = 30,
                sosDispatched = false
            )
        }

        vibrateAlertPattern()
        startCountdown()
    }

    private fun startCountdown() {
        countdownJob?.cancel()
        countdownJob = scope.launch {
            while (_crashState.value.isSosCountdownActive && _crashState.value.countdownRemainingSeconds > 0) {
                delay(1000)
                _crashState.update { state ->
                    val nextSec = state.countdownRemainingSeconds - 1
                    if (nextSec <= 0) {
                        dispatchSosSms()
                        state.copy(
                            countdownRemainingSeconds = 0,
                            isSosCountdownActive = false,
                            sosDispatched = true
                        )
                    } else {
                        state.copy(countdownRemainingSeconds = nextSec)
                    }
                }
            }
        }
    }

    fun cancelSosAlarm() {
        countdownJob?.cancel()
        _crashState.update {
            it.copy(
                isImpactDetected = false,
                isPostImpactStillness = false,
                isSosCountdownActive = false,
                countdownRemainingSeconds = 30,
                sosDispatched = false
            )
        }
    }

    fun dispatchSosSms() {
        _crashState.update {
            it.copy(
                isSosCountdownActive = false,
                sosDispatched = true
            )
        }
        vibrateAlertPattern()
    }

    private fun vibrateAlertPattern() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vibratorManager?.defaultVibrator?.vibrate(VibrationEffect.createOneShot(1000, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                vibrator?.vibrate(1000)
            }
        } catch (e: Exception) {
            // Ignore if vibration permissions or hardware unavailable
        }
    }

    fun toggleMonitoring() {
        _crashState.update { it.copy(isMonitoring = !it.isMonitoring) }
    }

    fun updateGForceThreshold(newThreshold: Double) {
        _crashState.update { it.copy(gForceImpactThreshold = newThreshold) }
    }
}
