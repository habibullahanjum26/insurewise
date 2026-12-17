package com.insurewise.app

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.insurewise.app.core.common.TelemetryManager
import com.insurewise.app.core.datastore.AppPreferencesDataStore
import com.insurewise.app.core.notifications.NotificationHelper
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class InsureWiseApp : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var notificationHelper: NotificationHelper

    @Inject
    lateinit var preferencesDataStore: AppPreferencesDataStore

    @Inject
    lateinit var telemetryManager: TelemetryManager

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        notificationHelper.ensureChannel()
        appScope.launch {
            val prefs = preferencesDataStore.settingsFlow.first()
            telemetryManager.updateConsent(
                analyticsAllowed = prefs.analyticsConsent,
                crashlyticsAllowed = prefs.crashlyticsConsent
            )
        }
    }
}
