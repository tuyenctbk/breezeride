package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        RideLogEntity::class,
        MaintenanceComponentEntity::class,
        ServiceRecordEntity::class,
        GoldenRouteEntity::class,
        OfflineMapRegionEntity::class,
        GuardianContactEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ApexDatabase : RoomDatabase() {

    abstract fun apexDao(): ApexDao

    companion object {
        @Volatile
        private var INSTANCE: ApexDatabase? = null

        fun getDatabase(context: Context): ApexDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ApexDatabase::class.java,
                    "apex_biker_db"
                )
                    .addCallback(DatabaseCallback())
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populateDatabase(database.apexDao())
                    }
                }
            }

            suspend fun populateDatabase(dao: ApexDao) {
                // Seed Maintenance Components
                dao.insertMaintenanceComponent(
                    MaintenanceComponentEntity(
                        name = "Drive Chain",
                        category = "Drive",
                        lastServiceOdometerMiles = 12400.0,
                        serviceIntervalMiles = 600.0,
                        notes = "Clean and lube every 600 mi or after rain. Check tension 30-40mm slack."
                    )
                )
                dao.insertMaintenanceComponent(
                    MaintenanceComponentEntity(
                        name = "Engine Oil & Filter",
                        category = "Engine",
                        lastServiceOdometerMiles = 10200.0,
                        serviceIntervalMiles = 3000.0,
                        notes = "Synthetic 10W-40 4T Motorcycle Oil + OEM filter."
                    )
                )
                dao.insertMaintenanceComponent(
                    MaintenanceComponentEntity(
                        name = "Front Tire (Pirelli Diablo)",
                        category = "Tires",
                        lastServiceOdometerMiles = 11000.0,
                        serviceIntervalMiles = 5000.0,
                        notes = "Target Cold Pressure: 36 PSI. Tread depth minimum 2.0mm."
                    )
                )
                dao.insertMaintenanceComponent(
                    MaintenanceComponentEntity(
                        name = "Rear Tire (Pirelli Diablo)",
                        category = "Tires",
                        lastServiceOdometerMiles = 11000.0,
                        serviceIntervalMiles = 4000.0,
                        notes = "Target Cold Pressure: 42 PSI. Watch for flat center profile."
                    )
                )
                dao.insertMaintenanceComponent(
                    MaintenanceComponentEntity(
                        name = "Front/Rear Brake Fluid",
                        category = "Brakes",
                        lastServiceOdometerMiles = 8500.0,
                        serviceIntervalMiles = 6000.0,
                        notes = "Flush DOT 4 synthetic brake fluid annually."
                    )
                )
                dao.insertMaintenanceComponent(
                    MaintenanceComponentEntity(
                        name = "Air Filter Element",
                        category = "Engine",
                        lastServiceOdometerMiles = 9000.0,
                        serviceIntervalMiles = 8000.0,
                        notes = "Inspect & blow clean with compressed air or replace OEM paper element."
                    )
                )

                // Seed Guardian Contact
                dao.saveGuardianContact(
                    GuardianContactEntity(
                        id = 1,
                        name = "Emergency Guardian",
                        phoneNumber = "+1 (555) 019-2834",
                        isSosEnabled = true,
                        countdownSeconds = 30,
                        gForceImpactThreshold = 4.0
                    )
                )

                // Seed Offline Map Regions (.rd5 BRouter offline tiles)
                dao.insertMapRegion(
                    OfflineMapRegionEntity(
                        regionName = "California & Pacific Coast",
                        stateCode = "CA",
                        rd5FileName = "California.rd5",
                        sizeMb = 482,
                        isDownloaded = true,
                        downloadDateMillis = System.currentTimeMillis() - 86400000L * 7
                    )
                )
                dao.insertMapRegion(
                    OfflineMapRegionEntity(
                        regionName = "North Carolina & Blue Ridge (Tail of the Dragon)",
                        stateCode = "NC/TN",
                        rd5FileName = "Appalachia.rd5",
                        sizeMb = 310,
                        isDownloaded = true,
                        downloadDateMillis = System.currentTimeMillis() - 86400000L * 3
                    )
                )
                dao.insertMapRegion(
                    OfflineMapRegionEntity(
                        regionName = "Colorado Rockies Mountain Passes",
                        stateCode = "CO",
                        rd5FileName = "Colorado.rd5",
                        sizeMb = 295,
                        isDownloaded = false
                    )
                )
                dao.insertMapRegion(
                    OfflineMapRegionEntity(
                        regionName = "Texas Hill Country Twisty Loops",
                        stateCode = "TX",
                        rd5FileName = "Texas_Hill.rd5",
                        sizeMb = 220,
                        isDownloaded = false
                    )
                )

                // Seed Golden Routes for Ghost Racing
                dao.insertGoldenRoute(
                    GoldenRouteEntity(
                        routeName = "Tail of the Dragon (Deals Gap)",
                        regionName = "NC-129 Deals Gap",
                        bestTimeSeconds = 642, // 10 min 42 sec
                        distanceMiles = 11.0,
                        gpxDataJson = "[]",
                        dateRecordedMillis = System.currentTimeMillis() - 86400000L * 12
                    )
                )
                dao.insertGoldenRoute(
                    GoldenRouteEntity(
                        routeName = "Mulholland Snake Pass",
                        regionName = "Malibu CA",
                        bestTimeSeconds = 315, // 5 min 15 sec
                        distanceMiles = 4.8,
                        gpxDataJson = "[]",
                        dateRecordedMillis = System.currentTimeMillis() - 86400000L * 5
                    )
                )
                dao.insertGoldenRoute(
                    GoldenRouteEntity(
                        routeName = "PCH Big Sur Curve Loop",
                        regionName = "Highway 1 CA",
                        bestTimeSeconds = 1180, // 19 min 40 sec
                        distanceMiles = 22.4,
                        gpxDataJson = "[]",
                        dateRecordedMillis = System.currentTimeMillis() - 86400000L * 20
                    )
                )
            }
        }
    }
}
