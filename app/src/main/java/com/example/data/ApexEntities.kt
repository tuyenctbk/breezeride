package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ride_logs")
data class RideLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val startTimeMillis: Long,
    val durationSeconds: Long,
    val distanceMiles: Double,
    val maxSpeedMph: Double,
    val avgSpeedMph: Double,
    val maxLeanAngle: Int,
    val totalElevationGainFt: Int,
    val gpxPointsJson: String, // Stored as JSON string
    val isGoldenRoute: Boolean = false
)

@Entity(tableName = "maintenance_components")
data class MaintenanceComponentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String, // Chain, Front Tire, Rear Tire, Engine Oil, Brake Pads, Air Filter, Spark Plugs
    val category: String, // Drive, Engine, Tires, Brakes, Transmission
    val lastServiceOdometerMiles: Double,
    val serviceIntervalMiles: Double,
    val notes: String = "",
    val lastServiceDateMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "service_records")
data class ServiceRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val componentId: Long,
    val componentName: String,
    val odometerMiles: Double,
    val dateMillis: Long,
    val description: String,
    val costDollars: Double
)

@Entity(tableName = "golden_routes")
data class GoldenRouteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val routeName: String,
    val regionName: String, // e.g. "Tail of the Dragon", "Mulholland Highway", "Pacific Coast Hwy"
    val bestTimeSeconds: Long,
    val distanceMiles: Double,
    val gpxDataJson: String,
    val dateRecordedMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "offline_map_regions")
data class OfflineMapRegionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val regionName: String,
    val stateCode: String,
    val rd5FileName: String,
    val sizeMb: Int,
    val isDownloaded: Boolean = false,
    val downloadDateMillis: Long = 0
)

@Entity(tableName = "guardian_contacts")
data class GuardianContactEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "Guardian Emergency Contact",
    val phoneNumber: String = "+15550192834",
    val isSosEnabled: Boolean = true,
    val countdownSeconds: Int = 30,
    val gForceImpactThreshold: Double = 4.0
)
