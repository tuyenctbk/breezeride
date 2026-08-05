package com.example.domain

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.data.MaintenanceComponentEntity
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

enum class UpdateSeverity {
    NONE,
    OPTIONAL,
    CRITICAL
}

data class EngagementState(
    val totalRidesCount: Int = 0,
    val totalDistanceMiles: Double = 0.0,
    val maxLeanAngleEver: Int = 0,
    val ghostPbCount: Int = 0,
    val hasRated: Boolean = false,
    val neverRateAgain: Boolean = false,
    val lastRatePromptTimeMs: Long = 0L,
    val ratePromptCount: Int = 0,
    val lastSharePromptTimeMs: Long = 0L,
    val lastUpdateCheckTimeMs: Long = 0L,
    val currentVersion: String = "1.0",
    val currentVersionCode: Int = 1,
    val remoteLatestVersion: String = "1.0",
    val remoteLatestVersionCode: Int = 1,
    val remoteUpdateSeverity: UpdateSeverity = UpdateSeverity.NONE,
    val remoteReleaseNotes: String = "• Enhanced WindSense telemetry calibration\n• Emergency SOS false-positive filtering",
    val dismissedUpdateVersion: String = ""
)

sealed class ActiveSuggestion {
    data class RateApp(
        val triggerReason: String,
        val delightScore: Int, // 1 to 100
        val rideDistance: Double,
        val maxLean: Int
    ) : ActiveSuggestion()

    data class ShareAchievement(
        val title: String,
        val description: String,
        val metricHighlight: String,
        val shareText: String
    ) : ActiveSuggestion()

    data class SuggestUpdate(
        val version: String,
        val versionCode: Int,
        val severity: UpdateSeverity,
        val releaseNotes: String
    ) : ActiveSuggestion()

    data class MaintenanceAlert(
        val componentId: Long,
        val componentName: String,
        val category: String,
        val remainingMiles: Double,
        val targetIntervalMiles: Double,
        val currentOdometerMiles: Double,
        val notes: String,
        val isOverdue: Boolean
    ) : ActiveSuggestion()
}

class SmartEngagementEngine(private val context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("apex_engagement_prefs", Context.MODE_PRIVATE)

    private var remoteConfig: FirebaseRemoteConfig? = try {
        FirebaseRemoteConfig.getInstance().apply {
            val configSettings = FirebaseRemoteConfigSettings.Builder()
                .setMinimumFetchIntervalInSeconds(3600)
                .build()
            setConfigSettingsAsync(configSettings)
            setDefaultsAsync(
                mapOf(
                    "latest_app_version" to "1.0",
                    "latest_app_version_code" to 1L,
                    "update_severity" to "NONE",
                    "update_release_notes" to "• Performance optimizations\n• Telemetry & map offline updates"
                )
            )
        }
    } catch (e: Exception) {
        null
    }

    private fun getAppVersionInfo(): Pair<String, Int> {
        return try {
            val pInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            val versionName = pInfo.versionName ?: "1.0"
            @Suppress("DEPRECATION")
            val versionCode = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                pInfo.longVersionCode.toInt()
            } else {
                pInfo.versionCode
            }
            Pair(versionName, if (versionCode <= 0) 1 else versionCode)
        } catch (e: Exception) {
            Pair("1.0", 1)
        }
    }

    private val _state = MutableStateFlow(loadState())
    val state: StateFlow<EngagementState> = _state.asStateFlow()

    private val _activeSuggestion = MutableStateFlow<ActiveSuggestion?>(null)
    val activeSuggestion: StateFlow<ActiveSuggestion?> = _activeSuggestion.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    init {
        // Automatically check for updates on startup
        checkForUpdates(forceCheck = false)
    }

    private fun loadState(): EngagementState {
        val (installedVersionName, installedVersionCode) = getAppVersionInfo()
        val savedRemoteCode = prefs.getInt("remoteLatestVersionCode", installedVersionCode)
        val savedRemoteName = prefs.getString("remoteLatestVersion", installedVersionName) ?: installedVersionName

        return EngagementState(
            totalRidesCount = prefs.getInt("totalRidesCount", 0),
            totalDistanceMiles = prefs.getFloat("totalDistanceMiles", 0f).toDouble(),
            maxLeanAngleEver = prefs.getInt("maxLeanAngleEver", 0),
            ghostPbCount = prefs.getInt("ghostPbCount", 0),
            hasRated = prefs.getBoolean("hasRated", false),
            neverRateAgain = prefs.getBoolean("neverRateAgain", false),
            lastRatePromptTimeMs = prefs.getLong("lastRatePromptTimeMs", 0L),
            ratePromptCount = prefs.getInt("ratePromptCount", 0),
            lastSharePromptTimeMs = prefs.getLong("lastSharePromptTimeMs", 0L),
            lastUpdateCheckTimeMs = prefs.getLong("lastUpdateCheckTimeMs", 0L),
            currentVersion = installedVersionName,
            currentVersionCode = installedVersionCode,
            remoteLatestVersion = savedRemoteName,
            remoteLatestVersionCode = savedRemoteCode,
            remoteUpdateSeverity = try {
                UpdateSeverity.valueOf(prefs.getString("remoteUpdateSeverity", UpdateSeverity.NONE.name) ?: UpdateSeverity.NONE.name)
            } catch (e: Exception) { UpdateSeverity.NONE },
            remoteReleaseNotes = prefs.getString("remoteReleaseNotes", "• Performance optimizations\n• Telemetry & map offline updates") ?: "",
            dismissedUpdateVersion = prefs.getString("dismissedUpdateVersion", "") ?: ""
        )
    }

    private fun saveState(newState: EngagementState) {
        _state.value = newState
        prefs.edit()
            .putInt("totalRidesCount", newState.totalRidesCount)
            .putFloat("totalDistanceMiles", newState.totalDistanceMiles.toFloat())
            .putInt("maxLeanAngleEver", newState.maxLeanAngleEver)
            .putInt("ghostPbCount", newState.ghostPbCount)
            .putBoolean("hasRated", newState.hasRated)
            .putBoolean("neverRateAgain", newState.neverRateAgain)
            .putLong("lastRatePromptTimeMs", newState.lastRatePromptTimeMs)
            .putInt("ratePromptCount", newState.ratePromptCount)
            .putLong("lastSharePromptTimeMs", newState.lastSharePromptTimeMs)
            .putLong("lastUpdateCheckTimeMs", newState.lastUpdateCheckTimeMs)
            .putString("remoteLatestVersion", newState.remoteLatestVersion)
            .putInt("remoteLatestVersionCode", newState.remoteLatestVersionCode)
            .putString("remoteUpdateSeverity", newState.remoteUpdateSeverity.name)
            .putString("remoteReleaseNotes", newState.remoteReleaseNotes)
            .putString("dismissedUpdateVersion", newState.dismissedUpdateVersion)
            .apply()
    }

    /**
     * Smart Algorithm: Triggered upon completing a telemetry ride
     */
    fun onRideCompleted(
        distanceMiles: Double,
        maxLeanAngle: Int,
        maxSpeedMph: Double,
        avgSpeedMph: Double
    ) {
        val curr = _state.value
        val newTotalRides = curr.totalRidesCount + 1
        val newTotalDistance = curr.totalDistanceMiles + distanceMiles
        val newMaxLean = maxOf(curr.maxLeanAngleEver, maxLeanAngle)

        val updated = curr.copy(
            totalRidesCount = newTotalRides,
            totalDistanceMiles = newTotalDistance,
            maxLeanAngleEver = newMaxLean
        )
        saveState(updated)

        // Evaluate Delight Score for Rating Suggestion
        val now = System.currentTimeMillis()
        val daysSinceLastRatePrompt = (now - curr.lastRatePromptTimeMs) / (1000 * 60 * 60 * 24)

        var delightScore = 0
        if (maxLeanAngle >= 30) delightScore += 40
        else if (maxLeanAngle >= 20) delightScore += 20

        if (distanceMiles >= 5.0) delightScore += 30
        else if (distanceMiles >= 1.5) delightScore += 15

        if (newTotalRides in listOf(3, 10, 25, 50)) delightScore += 35

        // Condition check for Rating Suggestion:
        // 1. Rider has NOT rated yet
        // 2. Rider has NOT chosen 'Never Ask Again'
        // 3. Less than 3 lifetime rate prompts
        // 4. Cool-off period met (>= 7 days since last prompt)
        // 5. High delight score (>= 45)
        val isRateEligible = !curr.hasRated &&
                !curr.neverRateAgain &&
                curr.ratePromptCount < 3 &&
                (daysSinceLastRatePrompt >= 7 || curr.lastRatePromptTimeMs == 0L) &&
                delightScore >= 45

        if (isRateEligible) {
            val reason = when {
                maxLeanAngle >= 30 -> "Deep Lean Angle ($maxLeanAngle°) achieved!"
                distanceMiles >= 5.0 -> "Great ride logged (${String.format(Locale.US, "%.1f", distanceMiles)} miles)!"
                else -> "Milestone Ride #$newTotalRides completed!"
            }

            _activeSuggestion.value = ActiveSuggestion.RateApp(
                triggerReason = reason,
                delightScore = delightScore,
                rideDistance = distanceMiles,
                maxLean = maxLeanAngle
            )
            val promptUpdated = updated.copy(
                lastRatePromptTimeMs = now,
                ratePromptCount = curr.ratePromptCount + 1
            )
            saveState(promptUpdated)
            return
        }

        // Evaluate Share App Suggestion if Rate was not triggered
        val daysSinceLastShare = (now - curr.lastSharePromptTimeMs) / (1000 * 60 * 60 * 24)
        val isShareEligible = (daysSinceLastShare >= 5 || curr.lastSharePromptTimeMs == 0L) &&
                (maxLeanAngle >= 32 || distanceMiles >= 10.0 || maxSpeedMph >= 70.0)

        if (isShareEligible) {
            val title = "Share Your Ride Mastery!"
            val highlight = if (maxLeanAngle >= 32) "$maxLeanAngle° Lean Angle" else "${String.format(Locale.US, "%.1f", distanceMiles)} MI Distance"
            val shareText = "🚴 BreezeRide Telemetry Update: Just hit $highlight on my ride! Distance: ${String.format(Locale.US, "%.1f", distanceMiles)} mi | Max Speed: ${maxSpeedMph.toInt()} MPH. Tracked with BreezeRide!"

            _activeSuggestion.value = ActiveSuggestion.ShareAchievement(
                title = title,
                description = "You achieved an impressive telemetry stat! Share it with fellow riders.",
                metricHighlight = highlight,
                shareText = shareText
            )
            saveState(updated.copy(lastSharePromptTimeMs = now))
        }
    }

    /**
     * Smart Algorithm: Triggered when rider beats a Ghost Race Personal Best
     */
    fun onGhostRaceFinished(isNewPB: Boolean, routeName: String, deltaSeconds: Double) {
        if (!isNewPB) return

        val curr = _state.value
        val newPbCount = curr.ghostPbCount + 1
        val updated = curr.copy(ghostPbCount = newPbCount)
        saveState(updated)

        val now = System.currentTimeMillis()
        val daysSinceLastShare = (now - curr.lastSharePromptTimeMs) / (1000 * 60 * 60 * 24)

        // Ghost Race PB is a peak share moment!
        if (daysSinceLastShare >= 2 || curr.lastSharePromptTimeMs == 0L) {
            val deltaStr = String.format(Locale.US, "%.2f", Math.abs(deltaSeconds))
            val highlight = "-${deltaStr}s PB on $routeName"
            val shareText = "⚡ Pace Coach Record! I just shaved $deltaStr seconds off my PB on $routeName with BreezeRide! 🏁"

            _activeSuggestion.value = ActiveSuggestion.ShareAchievement(
                title = "New Ghost Record Set!",
                description = "You beat your previous ghost time by $deltaStr seconds!",
                metricHighlight = highlight,
                shareText = shareText
            )
            saveState(updated.copy(lastSharePromptTimeMs = now))
        }
    }

    /**
     * Smart Algorithm: Checks remote or cached app version updates via Firebase Remote Config
     */
    fun checkForUpdates(forceCheck: Boolean = false) {
        val curr = _state.value
        val now = System.currentTimeMillis()

        // Rate-limit update checks to once every 12 hours unless forceCheck is true
        val hoursSinceCheck = (now - curr.lastUpdateCheckTimeMs) / (1000 * 60 * 60)
        if (!forceCheck && hoursSinceCheck < 12 && curr.lastUpdateCheckTimeMs != 0L) {
            evaluateUpdateSuggestion(curr)
            return
        }

        val config = remoteConfig
        if (config != null) {
            config.fetchAndActivate().addOnCompleteListener { task ->
                val remoteCodeFromConfig = if (task.isSuccessful) {
                    val code = config.getLong("latest_app_version_code").toInt()
                    if (code > 0) code else config.getLong("latest_version_code").toInt()
                } else 0

                val remoteNameFromConfig = if (task.isSuccessful) {
                    val name = config.getString("latest_app_version")
                    if (name.isNotEmpty()) name else config.getString("latest_version_name")
                } else ""

                val severityFromConfig = if (task.isSuccessful) {
                    val sevStr = config.getString("update_severity").uppercase(Locale.ROOT)
                    try {
                        UpdateSeverity.valueOf(sevStr)
                    } catch (e: Exception) {
                        if (remoteCodeFromConfig > curr.currentVersionCode) UpdateSeverity.OPTIONAL else UpdateSeverity.NONE
                    }
                } else UpdateSeverity.NONE

                val notesFromConfig = if (task.isSuccessful) {
                    config.getString("update_release_notes").ifEmpty {
                        "• Performance optimizations\n• Telemetry & map offline updates"
                    }
                } else ""

                val updatedCode = if (remoteCodeFromConfig > 0) remoteCodeFromConfig else curr.remoteLatestVersionCode
                val updatedName = if (remoteNameFromConfig.isNotEmpty()) remoteNameFromConfig else curr.remoteLatestVersion
                val updatedSeverity = if (task.isSuccessful) severityFromConfig else curr.remoteUpdateSeverity
                val updatedNotes = if (notesFromConfig.isNotEmpty()) notesFromConfig else curr.remoteReleaseNotes

                val updated = _state.value.copy(
                    lastUpdateCheckTimeMs = now,
                    remoteLatestVersion = updatedName,
                    remoteLatestVersionCode = updatedCode,
                    remoteUpdateSeverity = updatedSeverity,
                    remoteReleaseNotes = updatedNotes
                )
                saveState(updated)
                evaluateUpdateSuggestion(updated)
            }
        } else {
            val updated = curr.copy(lastUpdateCheckTimeMs = now)
            saveState(updated)
            evaluateUpdateSuggestion(updated)
        }
    }

    private fun evaluateUpdateSuggestion(curr: EngagementState) {
        val isLaterVersion = isRemoteVersionLater(
            currentCode = curr.currentVersionCode,
            currentVersionName = curr.currentVersion,
            remoteCode = curr.remoteLatestVersionCode,
            remoteVersionName = curr.remoteLatestVersion
        )

        if (isLaterVersion && curr.remoteUpdateSeverity != UpdateSeverity.NONE) {
            // Check if user skipped this specific version for an optional update
            if (curr.remoteUpdateSeverity == UpdateSeverity.OPTIONAL &&
                curr.dismissedUpdateVersion == curr.remoteLatestVersion
            ) {
                if (_activeSuggestion.value is ActiveSuggestion.SuggestUpdate) {
                    _activeSuggestion.value = null
                }
                return
            }

            _activeSuggestion.value = ActiveSuggestion.SuggestUpdate(
                version = curr.remoteLatestVersion,
                versionCode = curr.remoteLatestVersionCode,
                severity = curr.remoteUpdateSeverity,
                releaseNotes = curr.remoteReleaseNotes
            )
        } else {
            // Requirement: Update dialog ONLY if there is a later version
            if (_activeSuggestion.value is ActiveSuggestion.SuggestUpdate) {
                _activeSuggestion.value = null
            }
        }
    }

    private fun isRemoteVersionLater(
        currentCode: Int,
        currentVersionName: String,
        remoteCode: Int,
        remoteVersionName: String
    ): Boolean {
        // 1. Primary check: version code comparison
        if (remoteCode > currentCode) return true
        if (remoteCode > 0 && remoteCode < currentCode) return false

        // 2. Fallback: Semantic version comparison (e.g., "1.1.0" > "1.0.0")
        return compareSemVer(remoteVersionName, currentVersionName) > 0
    }

    private fun compareSemVer(v1: String, v2: String): Int {
        val parts1 = v1.split(".").mapNotNull { it.filter { c -> c.isDigit() }.toIntOrNull() }
        val parts2 = v2.split(".").mapNotNull { it.filter { c -> c.isDigit() }.toIntOrNull() }
        val maxLen = maxOf(parts1.size, parts2.size)
        for (i in 0 until maxLen) {
            val p1 = parts1.getOrElse(i) { 0 }
            val p2 = parts2.getOrElse(i) { 0 }
            if (p1 != p2) return p1.compareTo(p2)
        }
        return 0
    }

    /**
     * Rating Submission Handler
     */
    fun submitRating(stars: Int, feedbackText: String?) {
        val curr = _state.value
        saveState(curr.copy(hasRated = true))
        _activeSuggestion.value = null

        if (stars >= 4) {
            // Open Play Store intent (or browser link)
            try {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=${context.packageName}")).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            } catch (e: Exception) {
                val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=com.breezeride.telemetry")).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(browserIntent)
            }
            _toastMessage.value = "Thank you for rating BreezeRide 5 Stars! 🚴"
        } else {
            // Log internal rider feedback gracefully
            _toastMessage.value = "Thank you! Your feedback will help us improve BreezeRide."
        }
    }

    /**
     * Share Action Execution
     */
    fun executeShare(shareText: String) {
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, shareText)
            type = "text/plain"
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val chooser = Intent.createChooser(sendIntent, "Share BreezeRide Achievement").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(chooser)
        } catch (e: Exception) {
            _toastMessage.value = "Share intent opened!"
        }
        _activeSuggestion.value = null
    }

    fun dismissSuggestion(dontAskAgain: Boolean = false) {
        val current = _activeSuggestion.value
        if (current is ActiveSuggestion.RateApp && dontAskAgain) {
            saveState(_state.value.copy(neverRateAgain = true))
        } else if (current is ActiveSuggestion.SuggestUpdate) {
            saveState(_state.value.copy(dismissedUpdateVersion = current.version))
        }
        _activeSuggestion.value = null
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    // Testing / Debugging / Manual Triggers for User
    fun triggerManualRatePrompt() {
        _activeSuggestion.value = ActiveSuggestion.RateApp(
            triggerReason = "Manual test of 5-Star Rating Algorithm",
            delightScore = 95,
            rideDistance = 12.4,
            maxLean = 36
        )
    }

    fun triggerManualSharePrompt() {
        _activeSuggestion.value = ActiveSuggestion.ShareAchievement(
            title = "Manual Telemetry Share Test",
            description = "Test of achievement card & social share flow",
            metricHighlight = "42° Lean Angle",
            shareText = "🚴 BreezeRide Telemetry: Recorded amazing 100 rpm cadence!"
        )
    }

    fun triggerManualUpdatePrompt(severity: UpdateSeverity) {
        val nextCode = _state.value.currentVersionCode + 1
        val version = if (severity == UpdateSeverity.CRITICAL) "1.1.0-CRITICAL" else "1.1.0"
        val notes = if (severity == UpdateSeverity.CRITICAL)
            "• CRITICAL: Emergency SOS false-positive algorithm patch\n• Improved Bluetooth sensor reconnect speed\n• Sensor calibration bugfix"
        else
            "• NEW: Lean angle ghost replay telemetry\n• Enhanced offline map rendering\n• Battery performance optimizations"

        simulateRemoteUpdate(version, nextCode, severity, notes)
    }

    fun simulateRemoteUpdate(version: String, versionCode: Int, severity: UpdateSeverity, notes: String) {
        val updated = _state.value.copy(
            remoteLatestVersion = version,
            remoteLatestVersionCode = versionCode,
            remoteUpdateSeverity = severity,
            remoteReleaseNotes = notes,
            dismissedUpdateVersion = ""
        )
        saveState(updated)
        checkForUpdates(forceCheck = true)
    }

    /**
     * Bike Maintenance Notification Trigger Algorithm
     * Analyzes maintenance components against current odometer reading and alerts when due soon or overdue
     */
    fun checkMaintenanceIntervals(components: List<MaintenanceComponentEntity>, currentOdometerMiles: Double) {
        if (components.isEmpty()) return
        var mostUrgentComponent: MaintenanceComponentEntity? = null
        var minRemainingMiles = Double.MAX_VALUE

        for (comp in components) {
            val nextServiceMiles = comp.lastServiceOdometerMiles + comp.serviceIntervalMiles
            val remaining = nextServiceMiles - currentOdometerMiles
            // Alert if remaining <= 100 miles or <= 15% of interval
            val threshold = minOf(100.0, comp.serviceIntervalMiles * 0.15)
            if (remaining <= threshold) {
                if (remaining < minRemainingMiles) {
                    minRemainingMiles = remaining
                    mostUrgentComponent = comp
                }
            }
        }

        mostUrgentComponent?.let { comp ->
            val nextServiceMiles = comp.lastServiceOdometerMiles + comp.serviceIntervalMiles
            val remaining = nextServiceMiles - currentOdometerMiles
            val isOverdue = remaining <= 0

            // 1. Post Android System Notification
            postMaintenanceSystemNotification(comp, remaining, currentOdometerMiles, isOverdue)

            // 2. Set active suggestion overlay modal
            _activeSuggestion.value = ActiveSuggestion.MaintenanceAlert(
                componentId = comp.id,
                componentName = comp.name,
                category = comp.category,
                remainingMiles = remaining,
                targetIntervalMiles = comp.serviceIntervalMiles,
                currentOdometerMiles = currentOdometerMiles,
                notes = comp.notes,
                isOverdue = isOverdue
            )
        }
    }

    private fun postMaintenanceSystemNotification(
        component: MaintenanceComponentEntity,
        remainingMiles: Double,
        currentOdometerMiles: Double,
        isOverdue: Boolean
    ) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val channelId = "breezeride_maintenance_channel"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "BreezeRide Maintenance Notifications",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alerts when bike service maintenance intervals based on distance are approaching"
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(channel)
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = if (isOverdue) "🚨 Maintenance OVERDUE: ${component.name}" else "🔧 Maintenance Due Soon: ${component.name}"
        val remainingText = if (isOverdue) {
            "Overdue by ${kotlin.math.abs(remainingMiles).toInt()} mi! Inspection required (${component.category})."
        } else {
            "Only ${remainingMiles.toInt()} mi remaining until service interval (${component.category})."
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle(title)
            .setContentText(remainingText)
            .setStyle(NotificationCompat.BigTextStyle().bigText("$remainingText\n\nComponent Notes: ${component.notes}"))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(3000 + component.id.toInt(), notification)
    }

    fun triggerManualMaintenanceAlert(
        componentName: String = "Drive Chain",
        category: String = "Drive",
        remainingMiles: Double = 45.0,
        intervalMiles: Double = 600.0,
        notes: String = "Clean and lube every 600 mi or after rain. Check tension 30-40mm slack."
    ) {
        val isOverdue = remainingMiles <= 0
        val comp = MaintenanceComponentEntity(
            id = 99,
            name = componentName,
            category = category,
            lastServiceOdometerMiles = 12400.0,
            serviceIntervalMiles = intervalMiles,
            notes = notes
        )
        postMaintenanceSystemNotification(comp, remainingMiles, 12955.0, isOverdue)

        _activeSuggestion.value = ActiveSuggestion.MaintenanceAlert(
            componentId = 99,
            componentName = componentName,
            category = category,
            remainingMiles = remainingMiles,
            targetIntervalMiles = intervalMiles,
            currentOdometerMiles = 12955.0,
            notes = notes,
            isOverdue = isOverdue
        )
    }

    fun resetEngagementData() {
        prefs.edit().clear().apply()
        _state.value = loadState()
        _activeSuggestion.value = null
        _toastMessage.value = "Engagement algorithm state reset!"
    }
}
