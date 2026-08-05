package com.example.data

import kotlinx.coroutines.flow.Flow

class ApexRepository(private val dao: ApexDao) {

    // Ride Logs
    val allRideLogs: Flow<List<RideLogEntity>> = dao.getAllRideLogs()

    suspend fun saveRideLog(rideLog: RideLogEntity): Long = dao.insertRideLog(rideLog)
    suspend fun deleteRideLog(id: Long) = dao.deleteRideLog(id)

    // Maintenance Components
    val allMaintenanceComponents: Flow<List<MaintenanceComponentEntity>> = dao.getAllMaintenanceComponents()

    suspend fun saveMaintenanceComponent(component: MaintenanceComponentEntity): Long =
        dao.insertMaintenanceComponent(component)

    suspend fun updateMaintenanceComponent(component: MaintenanceComponentEntity) =
        dao.updateMaintenanceComponent(component)

    suspend fun deleteMaintenanceComponent(id: Long) = dao.deleteMaintenanceComponent(id)

    // Service Records
    val allServiceRecords: Flow<List<ServiceRecordEntity>> = dao.getAllServiceRecords()

    fun getRecordsForComponent(componentId: Long): Flow<List<ServiceRecordEntity>> =
        dao.getServiceRecordsForComponent(componentId)

    suspend fun addServiceRecord(record: ServiceRecordEntity): Long = dao.insertServiceRecord(record)

    // Golden Routes
    val allGoldenRoutes: Flow<List<GoldenRouteEntity>> = dao.getAllGoldenRoutes()

    suspend fun saveGoldenRoute(route: GoldenRouteEntity): Long = dao.insertGoldenRoute(route)
    suspend fun updateGoldenRoute(route: GoldenRouteEntity) = dao.updateGoldenRoute(route)
    suspend fun deleteGoldenRoute(id: Long) = dao.deleteGoldenRoute(id)

    // Offline Map Regions
    val allMapRegions: Flow<List<OfflineMapRegionEntity>> = dao.getAllMapRegions()

    suspend fun saveMapRegion(region: OfflineMapRegionEntity) = dao.insertMapRegion(region)
    suspend fun updateRegionDownloadState(id: Long, isDownloaded: Boolean) =
        dao.updateMapRegionDownloadState(id, isDownloaded, System.currentTimeMillis())

    // Guardian Contact
    val guardianContact: Flow<GuardianContactEntity?> = dao.getGuardianContact()
    suspend fun getGuardianContactSync(): GuardianContactEntity? = dao.getGuardianContactSync()
    suspend fun saveGuardianContact(contact: GuardianContactEntity) = dao.saveGuardianContact(contact)
}
