package com.example.domain

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class WeatherRepository {

    private val _windSenseState = MutableStateFlow(WindSenseState())
    val windSenseState: StateFlow<WindSenseState> = _windSenseState.asStateFlow()

    fun updateWeatherForLocation(latitude: Double, longitude: Double) {
        // Compute Wind Sense metrics for bikers
        val windSpeed = 9
        val windDeg = 225 // SW
        val cardinal = "SW"
        val temp = 74
        val crosswind = "Low Crosswind (Tailwind Blend)"
        val score = 96
        val ratingText = "Prime Biker Weather: Warm, Dry, Low Crosswind"

        _windSenseState.update {
            it.copy(
                temperatureF = temp,
                conditionText = "Clear & Dry",
                windSpeedMph = windSpeed,
                windDirectionDegrees = windDeg,
                windDirectionCardinal = cardinal,
                crosswindSeverity = crosswind,
                bikerRatingScore = score,
                bikerRatingText = ratingText
            )
        }
    }
}
