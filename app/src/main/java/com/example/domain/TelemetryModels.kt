package com.example.domain

enum class RideMode(val label: String, val metValue: Double, val desc: String) {
    COMMUTE_WORK_SCHOOL("School & Work Commute", 4.5, "Save CO2 & boost daily energy"),
    LEISURE_EXPLORER("Leisure Countryside Tour", 3.5, "Scenic routes, relaxation & sightseeing"),
    LITE_EXERCISE("Lite Cardio Exercise", 6.5, "Heart rate elevation & active fitness"),
    DAILY_COMMUTE("Daily Leisure Spin", 4.0, "Casual mindfulness & outdoor fresh air")
}

data class GpsCoordinate(
    val latitude: Double,
    val longitude: Double,
    val altitudeMeters: Double = 0.0,
    val speedMph: Double = 0.0,
    val timestampMillis: Long = System.currentTimeMillis()
)

data class TelemetryState(
    val isRecording: Boolean = false,
    val currentSpeedMph: Double = 0.0,
    val maxSpeedMph: Double = 0.0,
    val avgSpeedMph: Double = 0.0,
    val rpm: Int = 1100, // Calculated/Simulated Engine RPM or pedal cadence
    val currentGear: String = "N", // N, 1, 2, 3, 4, 5, 6
    val currentLeanAngle: Int = 0, // Gentle leans for hobbyists
    val maxLeanAngleLeft: Int = 0,
    val maxLeanAngleRight: Int = 0,
    val rideTimeSeconds: Long = 0,
    val distanceMiles: Double = 0.0,
    val elevationFt: Int = 850,
    val odometerMiles: Double = 12940.0,
    val currentGForce: Double = 1.0,
    val maxGForce: Double = 1.0,
    val activeRouteName: String = "Countryside Orchard Parkway",
    val nextTurnInstruction: String = "In 300 ft: Sharp Left to Country Orchard",
    val distanceToTurnFt: Int = 300,
    val twistyProfile: String = "Scenic Flat Paths (BRouter)", // Twisty Curves, Fast Scenic, Highway
    val trackCoordinates: List<GpsCoordinate> = emptyList(),
    
    // New Hobbyist, Commuter & Health Metrics
    val currentRideMode: RideMode = RideMode.COMMUTE_WORK_SCHOOL,
    val caloriesBurned: Double = 0.0,
    val co2SavedKg: Double = 0.0,
    val activeMinutes: Int = 0,
    val heartRateBpm: Int = 76,
    val heartRateZone: String = "Relaxed Zone",
    val useMetric: Boolean = false
)

data class WindSenseState(
    val temperatureF: Int = 72,
    val conditionText: String = "Clear & Dry",
    val windSpeedMph: Int = 8,
    val windDirectionDegrees: Int = 240, // 240° SW
    val windDirectionCardinal: String = "SW",
    val crosswindSeverity: String = "Low Crosswind", // Low, Moderate, High Warning
    val bikerRatingScore: Int = 98, // 0 to 100
    val bikerRatingText: String = "Optimal Biking Weather"
)

data class GhostState(
    val isGhostActive: Boolean = false,
    val routeName: String = "Countryside Orchard Parkway",
    val pbTimeSeconds: Long = 642, // Target pace time
    val currentTimeSeconds: Long = 0,
    val deltaSeconds: Double = -3.4, // Speed pacing difference vs companion target
    val ghostSpeedMph: Double = 15.0, // Leisure pace speed
    val currentSpeedMph: Double = 16.5,
    val pbAvgSpeedMph: Double = 14.8,
    val progressPercent: Float = 0.35f
)

data class CrashSensorState(
    val isMonitoring: Boolean = true,
    val currentGForce: Double = 1.02,
    val maxPeakGForce: Double = 1.15,
    val gForceImpactThreshold: Double = 4.0,
    val isImpactDetected: Boolean = false,
    val isPostImpactStillness: Boolean = false,
    val isSosCountdownActive: Boolean = false,
    val countdownRemainingSeconds: Int = 30,
    val sosDispatched: Boolean = false
)
