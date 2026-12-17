package com.insurewise.app.feature.settings

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.insurewise.app.core.ads.AdsManager
import com.insurewise.app.core.common.CountryConfig
import com.insurewise.app.core.common.CountryConfigs
import com.insurewise.app.core.common.TelemetryManager
import com.insurewise.app.core.datastore.AppPreferencesDataStore
import com.insurewise.app.core.datastore.AppSettingsSnapshot
import com.insurewise.app.core.datastore.ThemeMode
import com.insurewise.app.domain.model.InsuranceProfileType
import com.insurewise.app.domain.model.UserProfile
import com.insurewise.app.domain.repository.UserProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

data class ProfileSettingsUiState(
    val userProfile: UserProfile = UserProfile(),
    val countryConfig: CountryConfig = CountryConfigs.byCode("US"),
    val settings: AppSettingsSnapshot = AppSettingsSnapshot(),
    val statusMessage: String? = null
)

@HiltViewModel
class ProfileSettingsViewModel @Inject constructor(
    private val userProfileRepository: UserProfileRepository,
    private val preferencesDataStore: AppPreferencesDataStore,
    private val telemetryManager: TelemetryManager,
    private val adsManager: AdsManager
) : ViewModel() {

    private val statusMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<ProfileSettingsUiState> = combine(
        userProfileRepository.observeUserProfile(),
        preferencesDataStore.settingsFlow,
        statusMessage
    ) { profile, settings, msg ->
        ProfileSettingsUiState(
            userProfile = profile,
            countryConfig = CountryConfigs.byCode(profile.selectedCountryCode),
            settings = settings,
            statusMessage = msg
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ProfileSettingsUiState()
    )

    fun updateCountry(code: String) {
        viewModelScope.launch {
            val current = uiState.value.userProfile
            userProfileRepository.saveUserProfile(current.copy(selectedCountryCode = code))
            statusMessage.value = "Updated country to ${CountryConfigs.byCode(code).name}."
        }
    }

    fun updateProfileType(type: InsuranceProfileType) {
        viewModelScope.launch {
            val current = uiState.value.userProfile
            userProfileRepository.saveUserProfile(current.copy(insuranceProfileType = type))
        }
    }

    fun updateVehicleInfo(label: String, year: String, mileageBand: String) {
        viewModelScope.launch {
            val current = uiState.value.userProfile
            userProfileRepository.saveUserProfile(
                current.copy(
                    vehicleLabel = label.trim(),
                    vehicleYear = year.filter { it.isDigit() }.take(4),
                    annualMileageBand = mileageBand.trim()
                )
            )
            statusMessage.value = "Vehicle profile saved locally."
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferencesDataStore.setThemeMode(mode) }
    }

    fun setReaderTextScale(scale: Float) {
        viewModelScope.launch { preferencesDataStore.setReaderTextScale(scale) }
    }

    fun setAnalyticsConsent(granted: Boolean) {
        viewModelScope.launch {
            preferencesDataStore.setAnalyticsConsent(granted)
            telemetryManager.updateConsent(
                analyticsAllowed = granted,
                crashlyticsAllowed = uiState.value.settings.crashlyticsConsent
            )
        }
    }

    fun setCrashlyticsConsent(granted: Boolean) {
        viewModelScope.launch {
            preferencesDataStore.setCrashlyticsConsent(granted)
            telemetryManager.updateConsent(
                analyticsAllowed = uiState.value.settings.analyticsConsent,
                crashlyticsAllowed = granted
            )
        }
    }

    fun setPersonalizedAdsConsent(granted: Boolean) {
        viewModelScope.launch {
            preferencesDataStore.setPersonalizedAdsConsent(granted)
        }
    }

    fun showAdPrivacyOptions(activity: Activity) {
        adsManager.showPrivacyOptionsForm(activity)
    }

    fun clearAllLocalData() {
        viewModelScope.launch {
            userProfileRepository.wipeAllUserData()
            telemetryManager.updateConsent(analyticsAllowed = false, crashlyticsAllowed = false)
            statusMessage.value = "All local data has been erased from this device."
        }
    }

    fun clearStatusMessage() {
        statusMessage.value = null
    }
}
