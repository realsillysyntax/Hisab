package com.zakiahasan.hisab.monetization

import android.app.Activity
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

/**
 * Abstraction over rewarded ad loading and presentation so production AdMob SDK calls
 * and Robolectric tests share identical reward verification and idempotency semantics.
 */
interface RewardedAdController {
    val availability: StateFlow<AdAvailabilityStatus>
    val lastError: StateFlow<String?>
    val isTestMode: Boolean
    fun initializeAndPreload()
    fun showRewardedAd(
        activity: Activity?,
        itemType: RewardItemType,
        itemId: String,
        onOutcome: (eventId: String, earned: Boolean, errorMessage: String?) -> Unit,
    )
}

/**
 * Google AdMob Rewarded Ad integration using official Google test unit IDs during development.
 * - Never auto-launches ads.
 * - Never grants rewards on load failure or early dismissal.
 * - Generates a unique eventId per impression for idempotent unlock recording.
 *
 * Production credentials should be supplied via AI Studio Secrets / build config before release
 * and never committed to source control.
 */
class AdMobRewardedAdManager(
    context: Context,
    private val adUnitId: String = TEST_REWARDED_AD_UNIT_ID,
) : RewardedAdController {
    private val appContext = context.applicationContext
    private val _availability = MutableStateFlow(AdAvailabilityStatus.IDLE)
    override val availability: StateFlow<AdAvailabilityStatus> = _availability.asStateFlow()

    private val _lastError = MutableStateFlow<String?>(null)
    override val lastError: StateFlow<String?> = _lastError.asStateFlow()

    override val isTestMode: Boolean
        get() = adUnitId == TEST_REWARDED_AD_UNIT_ID

    private var initialized = false
    private var loadedAd: RewardedAd? = null
    private var isLoading = false

    private fun hasNetworkConnection(): Boolean = runCatching {
        val cm = appContext.getSystemService(ConnectivityManager::class.java) ?: return@runCatching false
        val network = cm.activeNetwork ?: return@runCatching false
        val caps = cm.getNetworkCapabilities(network) ?: return@runCatching false
        caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }.getOrDefault(false)

    override fun initializeAndPreload() {
        if (isLoading || loadedAd != null) return
        if (!hasNetworkConnection()) {
            _availability.value = AdAvailabilityStatus.UNAVAILABLE
            _lastError.value = "No internet connection. Connect to load optional rewarded ads."
            return
        }
        isLoading = true
        _availability.value = AdAvailabilityStatus.LOADING
        _lastError.value = null

        runCatching {
            if (!initialized) {
                MobileAds.initialize(appContext) {}
                initialized = true
            }
            val request = AdRequest.Builder().build()
            RewardedAd.load(
                appContext,
                adUnitId,
                request,
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        isLoading = false
                        loadedAd = ad
                        _availability.value = AdAvailabilityStatus.READY
                        _lastError.value = null
                    }

                    override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                        isLoading = false
                        loadedAd = null
                        _availability.value = AdAvailabilityStatus.UNAVAILABLE
                        _lastError.value = loadAdError.message.ifBlank { "Ad unavailable right now. Please try again later." }
                    }
                },
            )
        }.onFailure { err ->
            isLoading = false
            loadedAd = null
            _availability.value = AdAvailabilityStatus.ERROR
            _lastError.value = err.localizedMessage ?: "Ad SDK failed to initialize."
        }
    }

    override fun showRewardedAd(
        activity: Activity?,
        itemType: RewardItemType,
        itemId: String,
        onOutcome: (eventId: String, earned: Boolean, errorMessage: String?) -> Unit,
    ) {
        val eventId = "rw_${itemType.key}_${itemId}_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        val ad = loadedAd
        if (activity == null || activity.isFinishing || activity.isDestroyed) {
            onOutcome(eventId, false, "Unable to present ad right now.")
            return
        }
        if (ad == null) {
            _availability.value = if (hasNetworkConnection()) AdAvailabilityStatus.LOADING else AdAvailabilityStatus.UNAVAILABLE
            initializeAndPreload()
            onOutcome(
                eventId,
                false,
                if (hasNetworkConnection()) "Ad is still loading. Try again in a moment."
                else "No internet connection. Connect to watch an optional rewarded ad.",
            )
            return
        }

        var earnedReward = false
        var callbackDispatched = false

        fun dispatchOnce(earned: Boolean, err: String? = null) {
            if (callbackDispatched) return
            callbackDispatched = true
            onOutcome(eventId, earned, err)
        }

        _availability.value = AdAvailabilityStatus.SHOWING
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                loadedAd = null
                _availability.value = AdAvailabilityStatus.IDLE
                dispatchOnce(earned = earnedReward, err = if (earnedReward) null else "Ad closed before reward completed.")
                initializeAndPreload()
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                loadedAd = null
                _availability.value = AdAvailabilityStatus.ERROR
                _lastError.value = adError.message
                dispatchOnce(earned = false, err = adError.message.ifBlank { "Ad failed to display." })
                initializeAndPreload()
            }
        }

        runCatching {
            ad.show(activity) { _ ->
                // Strictly granted only inside the verified AdMob SDK reward callback
                earnedReward = true
            }
        }.onFailure { err ->
            loadedAd = null
            _availability.value = AdAvailabilityStatus.ERROR
            _lastError.value = err.localizedMessage
            dispatchOnce(earned = false, err = err.localizedMessage ?: "Failed to show ad.")
        }
    }

    companion object {
        // Official Google AdMob Android Rewarded Video Test Unit ID (safe for dev/testing)
        const val TEST_REWARDED_AD_UNIT_ID = "ca-app-pub-3940256099942544/5224354917"
    }
}
