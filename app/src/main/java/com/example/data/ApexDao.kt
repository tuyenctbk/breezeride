package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ApexDao {

    // Ride Logs
    @Query("SELECT * FROM ride_logs ORDER BY startTimeMillis DESC")
    fun getAllRideLogs(): Flow<List<RideLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRideLog(rideLog: RideLogEntity): Long

    @Query("DELETE FROM ride_logs WHERE id = :id")
    suspend fun deleteRideLog(id: Long)

    // Maintenance Components
    @Query("SELECT * FROM maintenance_components ORDER BY name ASC")
    fun getAllMaintenanceComponents(): Flow<List<MaintenanceComponentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMaintenanceComponent(component: MaintenanceComponentEntity): Long

    @Update
    suspend fun updateMaintenanceComponent(component: MaintenanceComponentEntity)

    @Query("DELETE FROM maintenance_components WHERE id = :id")
    suspend fun deleteMaintenanceComponent(id: Long)

    // Service Records
    @Query("SELECT * FROM service_records WHERE componentId = :componentId ORDER BY dateMillis DESC")
    fun getServiceRecordsForComponent(componentId: Long): Flow<List<ServiceRecordEntity>>

    @Query("SELECT * FROM service_records ORDER BY dateMillis DESC")
    fun getAllServiceRecords(): Flow<List<ServiceRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServiceRecord(record: ServiceRecordEntity): Long

    // Golden Routes (Ghost Racing)
    @Query("SELECT * FROM golden_routes ORDER BY routeName ASC")
    fun getAllGoldenRoutes(): Flow<List<GoldenRouteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoldenRoute(route: GoldenRouteEntity): Long

    @Update
    suspend fun updateGoldenRoute(route: GoldenRouteEntity)

    @Query("DELETE FROM golden_routes WHERE id = :id")
    suspend fun deleteGoldenRoute(id: Long)

    // Offline Map Regions
    @Query("SELECT * FROM offline_map_regions ORDER BY regionName ASC")
    fun getAllMapRegions(): Flow<List<OfflineMapRegionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMapRegion(region: OfflineMapRegionEntity)

    @Query("UPDATE offline_map_regions SET isDownloaded = :isDownloaded, downloadDateMillis = :dateMillis WHERE id = :id")
    suspend fun updateMapRegionDownloadState(id: Long, isDownloaded: Boolean, dateMillis: Long)

    // Guardian Contact
    @Query("SELECT * FROM guardian_contacts WHERE id = 1 LIMIT 1")
    fun getGuardianContact(): Flow<GuardianContactEntity?>

    @Query("SELECT * FROM guardian_contacts WHERE id = 1 LIMIT 1")
    suspend fun getGuardianContactSync(): GuardianContactEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveGuardianContact(contact: GuardianContactEntity)
}
