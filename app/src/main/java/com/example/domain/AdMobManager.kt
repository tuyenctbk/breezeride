package com.example.domain

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AdMobConfigState(
    val enableBannerAds: Boolean = true,
    val enableInterstitialAds: Boolean = true,
    val enableRewardedAds: Boolean = true,
    val minRideTimeForAdSec: Int = 180,
    val interstitialCooldownSec: Int = 300,
    val sponsorshipRewardName: String = "HD Offline Maps & Telemetry Export",
    val isPremiumUnlocked: Boolean = false,
    val premiumUnlockedUntilMs: Long = 0L,
    val totalAdsWatched: Int = 0,
    val lastInterstitialShownMs: Long = 0L
)

sealed class ActiveAdOverlay {
    data class InterstitialAd(
        val rideDurationSec: Long,
        val distanceMiles: Double,
        val sponsorTitle: String,
        val sponsorMessage: String
    ) : ActiveAdOverlay()

    data class RewardedAd(
        val rewardName: String,
        val durationSec: Int = 15
    ) : ActiveAdOverlay()
}

class AdMobManager(private val context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("apexhud_admob_prefs", Context.MODE_PRIVATE)

    private var firebaseAnalytics: FirebaseAnalytics? = try {
        FirebaseAnalytics.getInstance(context)
    } catch (e: Exception) {
        null
    }

    private var remoteConfig: FirebaseRemoteConfig? = try {
        FirebaseRemoteConfig.getInstance().apply {
            val configSettings = FirebaseRemoteConfigSettings.Builder()
                .setMinimumFetchIntervalInSeconds(3600)
                .build()
            setConfigSettingsAsync(configSettings)
            setDefaultsAsync(
                mapOf(
                    "enable_banner_ads" to true,
                    "enable_interstitial_ads" to true,
                    "enable_rewarded_ads" to true,
                    "min_ride_time_for_ad_sec" to 180,
                    "interstitial_cooldown_sec" to 300,
                    "sponsorship_reward_name" to "HD Offline Maps & Telemetry Export"
                )
            )
        }
    } catch (e: Exception) {
        null
    }

    private val _configState = MutableStateFlow(loadConfig())
    val configState: StateFlow<AdMobConfigState> = _configState.asStateFlow()

    private val _activeAdOverlay = MutableStateFlow<ActiveAdOverlay?>(null)
    val activeAdOverlay: StateFlow<ActiveAdOverlay?> = _activeAdOverlay.asStateFlow()

    private val _adToastMessage = MutableStateFlow<String?>(null)
    val adToastMessage: StateFlow<String?> = _adToastMessage.asStateFlow()

    init {
        fetchRemoteConfig()
    }

    private fun loadConfig(): AdMobConfigState {
        val premiumUntil = prefs.getLong("premiumUnlockedUntilMs", 0L)
        val now = System.currentTimeMillis()
        val isPremium = premiumUntil > now

        return AdMobConfigState(
            enableBannerAds = prefs.getBoolean("enableBannerAds", true),
            enableInterstitialAds = prefs.getBoolean("enableInterstitialAds", true),
            enableRewardedAds = prefs.getBoolean("enableRewardedAds", true),
            minRideTimeForAdSec = prefs.getInt("minRideTimeForAdSec", 180),
            interstitialCooldownSec = prefs.getInt("interstitialCooldownSec", 300),
            sponsorshipRewardName = prefs.getString("sponsorshipRewardName", "HD Offline Maps & Telemetry Export") ?: "HD Offline Maps & Telemetry Export",
            isPremiumUnlocked = isPremium,
            premiumUnlockedUntilMs = premiumUntil,
            totalAdsWatched = prefs.getInt("totalAdsWatched", 0),
            lastInterstitialShownMs = prefs.getLong("lastInterstitialShownMs", 0L)
        )
    }

    private fun saveConfig(state: AdMobConfigState) {
        _configState.value = state
        prefs.edit()
            .putBoolean("enableBannerAds", state.enableBannerAds)
            .putBoolean("enableInterstitialAds", state.enableInterstitialAds)
            .putBoolean("enableRewardedAds", state.enableRewardedAds)
            .putInt("minRideTimeForAdSec", state.minRideTimeForAdSec)
            .putInt("interstitialCooldownSec", state.interstitialCooldownSec)
            .putString("sponsorshipRewardName", state.sponsorshipRewardName)
            .putLong("premiumUnlockedUntilMs", state.premiumUnlockedUntilMs)
            .putInt("totalAdsWatched", state.totalAdsWatched)
            .putLong("lastInterstitialShownMs", state.lastInterstitialShownMs)
            .apply()
    }

    fun fetchRemoteConfig() {
        remoteConfig?.fetchAndActivate()?.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val rc = remoteConfig ?: return@addOnCompleteListener
                val updated = _configState.value.copy(
                    enableBannerAds = rc.getBoolean("enable_banner_ads"),
                    enableInterstitialAds = rc.getBoolean("enable_interstitial_ads"),
                    enableRewardedAds = rc.getBoolean("enable_rewarded_ads"),
                    minRideTimeForAdSec = rc.getLong("min_ride_time_for_ad_sec").toInt(),
                    interstitialCooldownSec = rc.getLong("interstitial_cooldown_sec").toInt(),
                    sponsorshipRewardName = rc.getString("sponsorship_reward_name")
                )
                saveConfig(updated)
                logAnalyticsEvent("remote_config_fetched", Bundle().apply {
                    putBoolean("enable_banner_ads", updated.enableBannerAds)
                    putBoolean("enable_interstitial_ads", updated.enableInterstitialAds)
                })
            }
        }
    }

    /**
     * UX FIRST Interstitial Trigger:
     * Show ONLY after ride completion, ONLY if ride >= min length, ONLY if cooldown passed,
     * and NEVER during active riding or emergency SOS!
     */
    fun evaluatePostRideInterstitial(
        rideDurationSec: Long,
        distanceMiles: Double,
        isRidingActive: Boolean,
        isSosActive: Boolean
    ) {
        val curr = _configState.value

        // Safety Principle #1: Never show ads if riding or in SOS emergency!
        if (isRidingActive || isSosActive) return

        // Safety Principle #2: Premium riders watch zero ads!
        if (curr.isPremiumUnlocked) return

        // Check Remote Config Toggle
        if (!curr.enableInterstitialAds) return

        // Check Min Ride Time
        if (rideDurationSec < curr.minRideTimeForAdSec) return

        // Check Cooldown
        val now = System.currentTimeMillis()
        val secSinceLast = (now - curr.lastInterstitialShownMs) / 1000
        if (curr.lastInterstitialShownMs != 0L && secSinceLast < curr.interstitialCooldownSec) return

        // Trigger Interstitial Overlay
        _activeAdOverlay.value = ActiveAdOverlay.InterstitialAd(
            rideDurationSec = rideDurationSec,
            distanceMiles = distanceMiles,
            sponsorTitle = "Telemetry Performance Sponsor",
            sponsorMessage = "BreezeRide telemetry is free thanks to cycling equipment sponsors."
        )

        saveConfig(curr.copy(lastInterstitialShownMs = now))
        logAnalyticsEvent("interstitial_ad_shown", Bundle().apply {
            putLong("ride_duration_sec", rideDurationSec)
            putDouble("distance_miles", distanceMiles)
        })
    }

    /**
     * UX FIRST Rewarded Ad Trigger:
     * Rider explicitly opts in to watch a sponsor video to earn 24 Hours of Premium Offline Map & Telemetry Access!
     */
    fun promptRewardedAd() {
        val curr = _configState.value

        if (!curr.enableRewardedAds) {
            _adToastMessage.value = "Rewarded ads are currently disabled via Remote Config."
            return
        }

        _activeAdOverlay.value = ActiveAdOverlay.RewardedAd(
            rewardName = curr.sponsorshipRewardName,
            durationSec = 15
        )
    }

    fun completeRewardedAd() {
        val curr = _configState.value
        val twentyFourHoursMs = 24 * 60 * 60 * 1000L
        val newUnlockTime = System.currentTimeMillis() + twentyFourHoursMs

        val updated = curr.copy(
            isPremiumUnlocked = true,
            premiumUnlockedUntilMs = newUnlockTime,
            totalAdsWatched = curr.totalAdsWatched + 1
        )
        saveConfig(updated)
        _activeAdOverlay.value = null
        _adToastMessage.value = "🎉 REWARD UNLOCKED: 24 Hours of Premium Telemetry & Offline Maps!"

        logAnalyticsEvent("rewarded_ad_completed", Bundle().apply {
            putString("reward_name", curr.sponsorshipRewardName)
        })
    }

    fun dismissAdOverlay() {
        _activeAdOverlay.value = null
    }

    fun updateRemoteConfigSimulated(
        enableBanner: Boolean,
        enableInterstitial: Boolean,
        enableRewarded: Boolean,
        minRideSec: Int,
        cooldownSec: Int
    ) {
        val updated = _configState.value.copy(
            enableBannerAds = enableBanner,
            enableInterstitialAds = enableInterstitial,
            enableRewardedAds = enableRewarded,
            minRideTimeForAdSec = minRideSec,
            interstitialCooldownSec = cooldownSec
        )
        saveConfig(updated)
        _adToastMessage.value = "Remote Config updated successfully!"
    }

    fun clearAdToast() {
        _adToastMessage.value = null
    }

    fun logAnalyticsEvent(eventName: String, params: Bundle? = null) {
        try {
            firebaseAnalytics?.logEvent(eventName, params)
        } catch (e: Exception) {
            // Graceful fallback
        }
    }
}
