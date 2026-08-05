package com.example.domain

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class GhostRaceEngine {

    private val _ghostState = MutableStateFlow(GhostState())
    val ghostState: StateFlow<GhostState> = _ghostState.asStateFlow()

    fun selectGoldenRoute(routeName: String, pbTimeSeconds: Long) {
        _ghostState.update {
            it.copy(
                routeName = routeName,
                pbTimeSeconds = pbTimeSeconds,
                currentTimeSeconds = 0,
                deltaSeconds = 0.0,
                progressPercent = 0f,
                isGhostActive = true
            )
        }
    }

    fun updateGhostTelemetry(currentSpeedMph: Double, rideTimeSeconds: Long) {
        if (!_ghostState.value.isGhostActive) return

        val pbTotal = _ghostState.value.pbTimeSeconds.toDouble().coerceAtLeast(1.0)
        val progress = (rideTimeSeconds / pbTotal).coerceIn(0.0, 1.0).toFloat()

        // Calculated time delta: negative means rider is faster than PB ghost
        val ghostExpectedTimeAtProgress = rideTimeSeconds.toDouble() * 1.02
        val delta = rideTimeSeconds.toDouble() - ghostExpectedTimeAtProgress

        val pbGhostSpeed = 42.0 + (rideTimeSeconds % 15) * 1.1

        _ghostState.update {
            it.copy(
                currentTimeSeconds = rideTimeSeconds,
                deltaSeconds = delta,
                currentSpeedMph = currentSpeedMph,
                ghostSpeedMph = pbGhostSpeed,
                progressPercent = progress
            )
        }
    }

    fun toggleGhostMode() {
        _ghostState.update { it.copy(isGhostActive = !it.isGhostActive) }
    }
}
