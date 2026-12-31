package com.example

import com.example.review.InAppReviewAndShareManager

import androidx.activity.result.contract.ActivityResultContracts
import com.example.update.InAppUpdateController
import com.example.update.InAppUpdateHost

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ApexDatabase
import com.example.data.ApexRepository
import com.example.data.GuardianContactEntity
import com.example.data.MaintenanceComponentEntity
import com.example.data.ServiceRecordEntity
import com.example.domain.AdMobManager
import com.example.domain.CrashDetector
import com.example.domain.GhostRaceEngine
import com.example.domain.LocationTelemetryManager
import com.example.domain.SmartEngagementEngine
import com.example.domain.WeatherRepository
import com.example.service.TelemetryForegroundService
import com.example.ui.components.AdMobOverlayManager
import com.example.ui.components.EngagementDialogManager
import com.example.ui.components.SosCountdownModal
import com.example.ui.navigation.ApexBottomBar
import com.example.ui.navigation.Screen
import com.example.ui.screens.LiveHudScreen
import com.example.ui.screens.MapRoutesScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.SmartEngagementScreen
import com.example.ui.screens.SosGuardianScreen
import com.example.ui.screens.isOnboardingFinished
import com.example.ui.theme.ApexTheme
import com.example.ui.theme.TotalBlack
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private lateinit var inAppReviewAndShareManager: InAppReviewAndShareManager

    private lateinit var inAppUpdateController: InAppUpdateController

    private val inAppUpdateLauncher = registerForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        inAppUpdateController.handleActivityResult(result.resultCode)
    }


    private lateinit var repository: ApexRepository
    private lateinit var telemetryManager: LocationTelemetryManager
    private lateinit var crashDetector: CrashDetector
    private lateinit var smartEngagementEngine: SmartEngagementEngine
    private lateinit var adMobManager: AdMobManager
    private val ghostRaceEngine = GhostRaceEngine()
    private val weatherRepository = WeatherRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        inAppReviewAndShareManager = InAppReviewAndShareManager(this).also {
            it.recordAppLaunch()
        }
        inAppUpdateController = InAppUpdateController(this).also {
            it.attach(inAppUpdateLauncher)
        }
        inAppUpdateController.checkForUpdates(manual = false, autoLaunchFlow = true)
        enableEdgeToEdge()

        val db = ApexDatabase.getDatabase(applicationContext)
        repository = ApexRepository(db.apexDao())

        telemetryManager = LocationTelemetryManager(applicationContext)
        crashDetector = CrashDetector(applicationContext)
        smartEngagementEngine = SmartEngagementEngine(applicationContext)
        adMobManager = AdMobManager(applicationContext)

        com.example.ui.theme.AppThemeManager.loadThemeMode(applicationContext)

        setContent {
            InAppUpdateHost(controller = inAppUpdateController) {

            ApexTheme {
                ApexApp(
                    repository = repository,
                    telemetryManager = telemetryManager,
                    crashDetector = crashDetector,
                    ghostRaceEngine = ghostRaceEngine,
                    weatherRepository = weatherRepository,
                    smartEngagementEngine = smartEngagementEngine,
                    adMobManager = adMobManager
                )
            }
        
            }
        }
    }

    override fun onDestroy() {
        if (::inAppUpdateController.isInitialized) inAppUpdateController.onDestroy()
        super.onDestroy()
        telemetryManager.unregisterSensors()
        crashDetector.unregisterSensors()
    }

    override fun onStart() {
        super.onStart()
        if (::inAppUpdateController.isInitialized) inAppUpdateController.onStart()
    }

    override fun onResume() {
        super.onResume()
        if (::inAppUpdateController.isInitialized) inAppUpdateController.resumeStalledUpdateIfNeeded()
    }

    override fun onStop() {
        if (::inAppUpdateController.isInitialized) inAppUpdateController.onStop()
        super.onStop()
    }
}

@Composable
fun ApexApp(
    repository: ApexRepository,
    telemetryManager: LocationTelemetryManager,
    crashDetector: CrashDetector,
    ghostRaceEngine: GhostRaceEngine,
    weatherRepository: WeatherRepository,
    smartEngagementEngine: SmartEngagementEngine,
    adMobManager: AdMobManager
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var showOnboarding by remember { mutableStateOf(!isOnboardingFinished(context)) }
    var currentScreen by remember { mutableStateOf<Screen>(Screen.LiveHud) }

    val telemetryState by telemetryManager.telemetryState.collectAsStateWithLifecycle()
    val crashState by crashDetector.crashState.collectAsStateWithLifecycle()
    val ghostState by ghostRaceEngine.ghostState.collectAsStateWithLifecycle()
    val windSenseState by weatherRepository.windSenseState.collectAsStateWithLifecycle()

    val activeSuggestion by smartEngagementEngine.activeSuggestion.collectAsStateWithLifecycle()
    val toastMessage by smartEngagementEngine.toastMessage.collectAsStateWithLifecycle()

    val activeAdOverlay by adMobManager.activeAdOverlay.collectAsStateWithLifecycle()
    val adToastMessage by adMobManager.adToastMessage.collectAsStateWithLifecycle()

    val mapRegions by repository.allMapRegions.collectAsStateWithLifecycle(initialValue = emptyList())
    val goldenRoutes by repository.allGoldenRoutes.collectAsStateWithLifecycle(initialValue = emptyList())
    val maintenanceComponents by repository.allMaintenanceComponents.collectAsStateWithLifecycle(initialValue = emptyList())
    val guardianContact by repository.guardianContact.collectAsStateWithLifecycle(
        initialValue = GuardianContactEntity()
    )

    val currentGuardian = guardianContact ?: GuardianContactEntity()
    val currentOdometer = 12850.0 + telemetryState.distanceMiles

    LaunchedEffect(currentGuardian.gForceImpactThreshold) {
        crashDetector.updateGForceThreshold(currentGuardian.gForceImpactThreshold)
    }

    // Distance-based Bike Maintenance Notification Check Trigger
    LaunchedEffect(telemetryState.distanceMiles, maintenanceComponents) {
        if (maintenanceComponents.isNotEmpty()) {
            smartEngagementEngine.checkMaintenanceIntervals(maintenanceComponents, currentOdometer)
        }
    }

    val handleServiceComponent: (Long) -> Unit = { componentId ->
        val odometerAtService = 12850.0 + telemetryState.distanceMiles
        scope.launch {
            val comp = maintenanceComponents.find { it.id == componentId }
            if (comp != null) {
                val updatedComp = comp.copy(lastServiceOdometerMiles = odometerAtService)
                repository.updateMaintenanceComponent(updatedComp)
                repository.addServiceRecord(
                    ServiceRecordEntity(
                        componentId = componentId,
                        componentName = comp.name,
                        odometerMiles = odometerAtService,
                        dateMillis = System.currentTimeMillis(),
                        description = "Serviced and reset interval at ${odometerAtService.toInt()} mi",
                        costDollars = 0.0
                    )
                )
                Toast.makeText(context, "✅ Serviced ${comp.name}! Reset interval at ${odometerAtService.toInt()} mi.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Sync Telemetry Foreground Service with Ride Recording state
    LaunchedEffect(telemetryState.isRecording, telemetryState.currentSpeedMph, telemetryState.currentLeanAngle) {
        if (telemetryState.isRecording) {
            val displaySpeed = if (telemetryState.useMetric) telemetryState.currentSpeedMph * 1.60934 else telemetryState.currentSpeedMph
            TelemetryForegroundService.startService(
                context = context,
                speed = displaySpeed,
                leanAngle = telemetryState.currentLeanAngle,
                isRecording = true
            )
        } else {
            TelemetryForegroundService.stopService(context)
        }
    }

    LaunchedEffect(toastMessage) {
        toastMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            smartEngagementEngine.clearToast()
        }
    }

    LaunchedEffect(adToastMessage) {
        adToastMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            adMobManager.clearAdToast()
        }
    }

    // Sync telemetry to ghost engine
    DisposableEffect(telemetryState.currentSpeedMph, telemetryState.rideTimeSeconds) {
        ghostRaceEngine.updateGhostTelemetry(telemetryState.currentSpeedMph, telemetryState.rideTimeSeconds)
        onDispose {}
    }

    if (showOnboarding) {
        OnboardingScreen(
            onOnboardingFinished = { showOnboarding = false }
        )
    } else {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = TotalBlack,
            bottomBar = {
                ApexBottomBar(
                    currentRoute = currentScreen.route,
                    onNavigate = { screen -> currentScreen = screen }
                )
            }
        ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentScreen) {
                Screen.LiveHud -> {
                    LiveHudScreen(
                        telemetryState = telemetryState,
                        windSenseState = windSenseState,
                        ghostState = ghostState,
                        onToggleRecording = {
                            if (telemetryState.isRecording) {
                                smartEngagementEngine.onRideCompleted(
                                    distanceMiles = telemetryState.distanceMiles,
                                    maxLeanAngle = maxOf(telemetryState.maxLeanAngleLeft, telemetryState.maxLeanAngleRight),
                                    maxSpeedMph = telemetryState.maxSpeedMph,
                                    avgSpeedMph = telemetryState.avgSpeedMph
                                )

                                adMobManager.evaluatePostRideInterstitial(
                                    rideDurationSec = telemetryState.rideTimeSeconds,
                                    distanceMiles = telemetryState.distanceMiles,
                                    isRidingActive = false,
                                    isSosActive = crashState.isSosCountdownActive
                                )
                            }
                            telemetryManager.toggleRideRecording()
                        },
                        onRideModeSelected = { mode -> telemetryManager.updateRideMode(mode) },
                        onToggleUnits = { telemetryManager.toggleUnitSystem() },
                        maintenanceComponents = maintenanceComponents,
                        currentOdometer = currentOdometer,
                        onServiceComponent = handleServiceComponent
                    )
                }

                Screen.MapRoutes -> {
                    MapRoutesScreen(
                        regions = mapRegions,
                        activeProfile = telemetryState.twistyProfile,
                        onSelectProfile = { prof -> telemetryManager.updateTwistyProfile(prof) },
                        onToggleDownloadRegion = { region ->
                            scope.launch {
                                repository.updateRegionDownloadState(region.id, !region.isDownloaded)
                            }
                        },
                        goldenRoutes = goldenRoutes,
                        activeRouteName = telemetryState.activeRouteName,
                        onSelectRoute = { route ->
                            ghostRaceEngine.selectGoldenRoute(route.routeName, route.bestTimeSeconds)
                            telemetryManager.updateActiveRouteName(route.routeName)
                        },
                        useMetric = telemetryState.useMetric
                    )
                }

                Screen.SosGuardian -> {
                    SosGuardianScreen(
                        crashState = crashState,
                        guardianContact = currentGuardian,
                        onSaveGuardianContact = { contact ->
                            scope.launch { repository.saveGuardianContact(contact) }
                        },
                        onToggleMonitoring = { crashDetector.toggleMonitoring() },
                        onSimulateCrash = { crashDetector.triggerImpactDetected(5.4) }
                    )
                }

                Screen.Engagement -> {
                    SmartEngagementScreen(
                        engine = smartEngagementEngine,
                        adMobManager = adMobManager,
                        maintenanceComponents = maintenanceComponents,
                        onServiceComponent = handleServiceComponent,
                        currentOdometer = currentOdometer
                    )
                }
            }

            // Crash Emergency SOS Countdown Modal Overlay
            SosCountdownModal(
                isVisible = crashState.isSosCountdownActive || crashState.sosDispatched,
                countdownSeconds = crashState.countdownRemainingSeconds,
                guardianName = currentGuardian.name,
                guardianPhone = currentGuardian.phoneNumber,
                isDispatched = crashState.sosDispatched,
                onCancel = { crashDetector.cancelSosAlarm() },
                onForceDispatch = { crashDetector.dispatchSosSms() }
            )

            // Smart Engagement Suggestions Overlay (Rate 5 Stars, Share Achievement, Update Patch, Maintenance Alert)
            EngagementDialogManager(
                activeSuggestion = activeSuggestion,
                onSubmitRating = { stars, feedback -> smartEngagementEngine.submitRating(stars, feedback) },
                onExecuteShare = { text -> smartEngagementEngine.executeShare(text) },
                onDismissSuggestion = { dontAskAgain -> smartEngagementEngine.dismissSuggestion(dontAskAgain) },
                onServiceComponent = handleServiceComponent
            )

            // AdMob Interstitial and Rewarded Ads Overlay (UX First)
            AdMobOverlayManager(
                activeAdOverlay = activeAdOverlay,
                onCompleteRewarded = { adMobManager.completeRewardedAd() },
                onDismissOverlay = { adMobManager.dismissAdOverlay() }
            )
        }
    }
}
}
