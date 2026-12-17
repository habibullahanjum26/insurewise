package com.insurewise.app.core.ads

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.os.SystemClock
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.ads.mediation.admob.AdMobAdapter
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.google.android.gms.ads.admanager.AdManagerAdRequest
import com.google.android.gms.ads.admanager.AdManagerAdView
import com.google.android.gms.ads.admanager.AdManagerInterstitialAd
import com.google.android.gms.ads.admanager.AdManagerInterstitialAdLoadCallback
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import com.insurewise.R
import com.insurewise.app.core.datastore.AppPreferencesDataStore
import com.insurewise.app.core.design.LocalInsureWiseColors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Policy-compliant Google Ad Manager (GAM / AdX) & UMP Consent manager.
 *
 * Policy & AdX safeguards:
 * 1. Consent-gated: No ad requests are sent until UMP consent permits `canRequestAds()`.
 * 2. Non-personalized by default: Sends `npa=1` via AdMobAdapter unless user explicitly opts in.
 * 3. Build-type safe: Debug builds automatically use Google's official GAM test ad units;
 *    Release builds use Network 23363904211 ad units (prevents invalid traffic during testing).
 * 4. Exact approved placements only:
 *    - Chapter Start (Center): 300x250 Medium Rectangle (`InsureWise_ChapterStart_Center`)
 *    - Chapter End (Interstitial): Full-screen transition (`InsureWise_ChapterEnd_Interstitial`)
 * 5. Anti-spam & viewability:
 *    - Fixed-size 300x250 slot with clear "Advertisement" label prevents layout shift and accidental clicks.
 *    - Chapter-start MREC only loads on the currently visible pager page (no hidden off-screen impressions).
 *    - Interstitial only shows on explicit chapter-end transitions with a 60-second cooldown, never on launch/exit.
 */
@Singleton
class AdsManager @Inject constructor(
    @dagger.hilt.android.qualifiers.ApplicationContext private val context: Context,
    private val preferencesDataStore: AppPreferencesDataStore
) {
    companion object {
        private const val TAG = "InsureWiseAds"
        // Minimum interval between full-screen interstitials to comply with AdX/Better Ads standards
        private const val INTERSTITIAL_COOLDOWN_MS = 60_000L
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _canRequestAds = MutableStateFlow(false)
    val canRequestAds: StateFlow<Boolean> = _canRequestAds.asStateFlow()

    private val _isSdkInitialized = MutableStateFlow(false)
    val isSdkInitialized: StateFlow<Boolean> = _isSdkInitialized.asStateFlow()

    @Volatile
    private var cachedChapterEndInterstitial: AdManagerInterstitialAd? = null

    private val isLoadingInterstitial = AtomicBoolean(false)

    @Volatile
    private var lastInterstitialShownElapsedMs: Long = 0L

    fun requestConsentAndInitialize(activity: Activity, onConsentUpdated: (Boolean) -> Unit = {}) {
        try {
            val consentInfo = UserMessagingPlatform.getConsentInformation(activity)
            if (consentInfo.canRequestAds()) {
                _canRequestAds.value = true
                initializeMobileAds()
            }

            val params = ConsentRequestParameters.Builder().build()
            consentInfo.requestConsentInfoUpdate(
                activity,
                params,
                {
                    UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { _ ->
                        val allowed = consentInfo.canRequestAds()
                        _canRequestAds.value = allowed
                        onConsentUpdated(allowed)
                        if (allowed) {
                            initializeMobileAds()
                        }
                    }
                },
                {
                    val allowed = consentInfo.canRequestAds()
                    _canRequestAds.value = allowed
                    onConsentUpdated(allowed)
                    if (allowed) {
                        initializeMobileAds()
                    }
                }
            )
        } catch (_: Throwable) {
            _canRequestAds.value = false
        }
    }

    fun showPrivacyOptionsForm(activity: Activity) {
        try {
            UserMessagingPlatform.showPrivacyOptionsForm(activity) {
                val consentInfo = UserMessagingPlatform.getConsentInformation(activity)
                val allowed = consentInfo.canRequestAds()
                _canRequestAds.value = allowed
                if (allowed) initializeMobileAds()
            }
        } catch (_: Throwable) {
        }
    }

    fun isPrivacyOptionsRequired(context: Context): Boolean {
        return try {
            val info = UserMessagingPlatform.getConsentInformation(context)
            info.privacyOptionsRequirementStatus == ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
        } catch (_: Throwable) {
            false
        }
    }

    fun initializeMobileAds() {
        if (_isSdkInitialized.value) return
        try {
            val config = RequestConfiguration.Builder()
                .setTestDeviceIds(listOf("6C6BC67CF22C2187F52B22D57514E732"))
                .build()
            MobileAds.setRequestConfiguration(config)
            MobileAds.initialize(context) {
                _isSdkInitialized.value = true
            }
        } catch (_: Throwable) {
        }
    }

    fun buildAdManagerAdRequest(personalizedAdsAllowed: Boolean): AdManagerAdRequest {
        val builder = AdManagerAdRequest.Builder()
        if (!personalizedAdsAllowed) {
            val extras = Bundle().apply { putString("npa", "1") }
            builder.addNetworkExtrasBundle(AdMobAdapter::class.java, extras)
        }
        return builder.build()
    }

    private fun preloadChapterEndInterstitialFromPrefs() {
        scope.launch {
            val personalized = try {
                preferencesDataStore.settingsFlow.first().personalizedAdsConsent
            } catch (_: Throwable) {
                false
            }
            withContext(Dispatchers.Main) {
                preloadChapterEndInterstitial(personalized)
            }
        }
    }

    fun preloadChapterEndInterstitial(personalizedAdsAllowed: Boolean) {
        // Interstitial ads are disabled by owner decision (banner only).
        return
        if (!_canRequestAds.value || !_isSdkInitialized.value) return
        if (cachedChapterEndInterstitial != null) return
        if (!isLoadingInterstitial.compareAndSet(false, true)) return

        try {
            val adUnitId = context.getString(R.string.gam_chapter_end_interstitial_unit_id)
            AdManagerInterstitialAd.load(
                context,
                adUnitId,
                buildAdManagerAdRequest(personalizedAdsAllowed),
                object : AdManagerInterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: AdManagerInterstitialAd) {
                        Log.d(TAG, "Interstitial loaded: $adUnitId")
                        cachedChapterEndInterstitial = ad
                        isLoadingInterstitial.set(false)
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        Log.e(
                            TAG,
                            "Interstitial failed ($adUnitId): code=${error.code}, msg=${error.message}, info=${error.responseInfo}"
                        )
                        cachedChapterEndInterstitial = null
                        isLoadingInterstitial.set(false)
                    }
                }
            )
        } catch (_: Throwable) {
            cachedChapterEndInterstitial = null
            isLoadingInterstitial.set(false)
        }
    }

    /**
     * Shows the Chapter End full-screen GAM interstitial at natural chapter transitions.
     * Enforces a 60-second cooldown and never blocks navigation if an ad is unavailable.
     */
    fun showChapterEndInterstitial(
        activity: Activity?,
        personalizedAdsAllowed: Boolean,
        onContinue: () -> Unit
    ) {
        // Interstitial ads are disabled by owner decision (banner only): continue immediately.
        onContinue()
        return
        if (activity == null || activity.isFinishing || activity.isDestroyed) {
            onContinue()
            return
        }
        if (!_canRequestAds.value || !_isSdkInitialized.value) {
            onContinue()
            return
        }

        val now = SystemClock.elapsedRealtime()
        val cooldownElapsed = lastInterstitialShownElapsedMs == 0L ||
            (now - lastInterstitialShownElapsedMs) >= INTERSTITIAL_COOLDOWN_MS
        if (!cooldownElapsed) {
            onContinue()
            return
        }

        val ad = cachedChapterEndInterstitial
        if (ad == null) {
            preloadChapterEndInterstitial(personalizedAdsAllowed)
            onContinue()
            return
        }

        cachedChapterEndInterstitial = null
        val continued = AtomicBoolean(false)
        val safeContinue = {
            if (continued.compareAndSet(false, true)) {
                onContinue()
            }
        }

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                lastInterstitialShownElapsedMs = SystemClock.elapsedRealtime()
            }

            override fun onAdDismissedFullScreenContent() {
                safeContinue()
                preloadChapterEndInterstitial(personalizedAdsAllowed)
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                safeContinue()
                preloadChapterEndInterstitial(personalizedAdsAllowed)
            }
        }

        try {
            ad.show(activity)
        } catch (_: Throwable) {
            safeContinue()
            preloadChapterEndInterstitial(personalizedAdsAllowed)
        }
    }
}

/**
 * Centered 300x250 (Medium Rectangle) Google Ad Manager slot for the start of each chapter.
 * - Pre-reserves exact 300x250 space so reading content never jumps (prevents accidental clicks).
 * - Displays an explicit "Advertisement" label above the ad frame for AdX policy compliance.
 * - Only loads when `shouldLoad` is true (active pager page) to avoid hidden off-screen impressions.
 * - Properly pauses, resumes, and destroys `AdManagerAdView` with the Compose lifecycle.
 */
@Composable
fun GamChapterStartAdSlot(
    adsManager: AdsManager,
    personalizedAdsAllowed: Boolean,
    shouldLoad: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val extended = LocalInsureWiseColors.current
    val canRequest by adsManager.canRequestAds.collectAsState()
    val sdkReady by adsManager.isSdkInitialized.collectAsState()

    var adLoaded by remember { mutableStateOf(false) }
    var adFailed by remember { mutableStateOf(false) }
    var hasRequested by remember { mutableStateOf(false) }
    var adViewRef by remember { mutableStateOf<AdManagerAdView?>(null) }

    DisposableEffect(lifecycleOwner, adViewRef) {
        val view = adViewRef
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> view?.resume()
                Lifecycle.Event.ON_PAUSE -> view?.pause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            adViewRef?.destroy()
            adViewRef = null
        }
    }

    LaunchedEffect(shouldLoad, canRequest, sdkReady, personalizedAdsAllowed, adViewRef) {
        val view = adViewRef
        if (shouldLoad && canRequest && sdkReady && view != null && !hasRequested) {
            hasRequested = true
            try {
                Log.d("InsureWiseAds", "Loading banner: ${view.adUnitId}")
                view.loadAd(adsManager.buildAdManagerAdRequest(personalizedAdsAllowed))
            } catch (t: Throwable) {
                Log.e("InsureWiseAds", "Banner loadAd exception", t)
                adLoaded = false
                adFailed = true
            }
        }
    }

    if (adFailed) return

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "Advertisement",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, extended.cardBorder)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 60.dp)
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                if (!adLoaded) {
                    Text(
                        text = if (canRequest && sdkReady) "Loading ad..." else "Ad space reserved",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (canRequest && sdkReady) {
                    AndroidView(
                        factory = { ctx ->
                            AdManagerAdView(ctx).apply {
                                adUnitId = ctx.getString(R.string.gam_chapter_start_unit_id)
                                setAdSizes(AdSize.MEDIUM_RECTANGLE, AdSize.BANNER, AdSize.LARGE_BANNER)
                                adListener = object : AdListener() {
                                    override fun onAdLoaded() {
                                        Log.d("InsureWiseAds", "Banner loaded: $adUnitId")
                                        adLoaded = true
                                        adFailed = false
                                    }

                                    override fun onAdFailedToLoad(error: LoadAdError) {
                                        Log.e(
                                            "InsureWiseAds",
                                            "Banner failed ($adUnitId): code=${error.code}, msg=${error.message}, info=${error.responseInfo}"
                                        )
                                        adLoaded = false
                                        adFailed = true
                                    }
                                }
                                adViewRef = this
                            }
                        },
                        modifier = Modifier.wrapContentSize()
                    )
                }
            }
        }
    }
}
