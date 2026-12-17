package com.insurewise.app.core.common

import android.content.Context
import android.os.Bundle
import com.google.firebase.FirebaseApp
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Consent-gated telemetry manager.
 * Analytics and Crashlytics stay disabled by default until the user grants explicit consent,
 * and calls are safely no-op if Firebase has not been configured with a google-services.json.
 * Never logs sensitive user inputs (income, policy numbers, claim narratives, or document titles).
 */
@Singleton
class TelemetryManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    @Volatile
    private var analyticsConsented: Boolean = false

    @Volatile
    private var crashlyticsConsented: Boolean = false

    private val isFirebaseInitialized: Boolean
        get() = try {
            FirebaseApp.getApps(context).isNotEmpty()
        } catch (_: Throwable) {
            false
        }

    fun updateConsent(analyticsAllowed: Boolean, crashlyticsAllowed: Boolean) {
        analyticsConsented = analyticsAllowed
        crashlyticsConsented = crashlyticsAllowed
        if (!isFirebaseInitialized) return
        try {
            FirebaseAnalytics.getInstance(context).setAnalyticsCollectionEnabled(analyticsAllowed)
        } catch (_: Throwable) {
        }
        try {
            FirebaseCrashlytics.getInstance().isCrashlyticsCollectionEnabled = crashlyticsAllowed
        } catch (_: Throwable) {
        }
    }

    fun logScreenView(screenName: String) {
        if (!analyticsConsented || !isFirebaseInitialized) return
        try {
            val bundle = Bundle().apply {
                putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName)
            }
            FirebaseAnalytics.getInstance(context).logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, bundle)
        } catch (_: Throwable) {
        }
    }

    fun logEvent(eventName: String, category: String? = null) {
        if (!analyticsConsented || !isFirebaseInitialized) return
        try {
            val bundle = Bundle().apply {
                if (category != null) putString("category", category)
            }
            FirebaseAnalytics.getInstance(context).logEvent(eventName, bundle)
        } catch (_: Throwable) {
        }
    }

    fun recordNonFatal(tag: String, throwable: Throwable) {
        if (!crashlyticsConsented || !isFirebaseInitialized) return
        try {
            FirebaseCrashlytics.getInstance().apply {
                setCustomKey("component", tag)
                recordException(throwable)
            }
        } catch (_: Throwable) {
        }
    }
}
