package com.insurewise.app.feature.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.insurewise.app.core.common.CountryConfig
import com.insurewise.app.core.common.CountryConfigs
import com.insurewise.app.core.datastore.AppPreferencesDataStore
import com.insurewise.app.domain.model.InsuranceProfileType
import com.insurewise.app.domain.model.UserProfile
import com.insurewise.app.domain.repository.UserProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OnboardingUiState(
    val selectedCountryCode: String = "US",
    val vehicleLabel: String = "",
    val vehicleYear: String = "",
    val annualMileageBand: String = "",
    val selectedProfileType: InsuranceProfileType = InsuranceProfileType.FIRST_TIME_BUYER,
    val isSaving: Boolean = false
) {
    val countryConfig: CountryConfig
        get() = CountryConfigs.byCode(selectedCountryCode)
}

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val userProfileRepository: UserProfileRepository,
    private val preferencesDataStore: AppPreferencesDataStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    fun selectCountry(code: String) {
        _uiState.update { it.copy(selectedCountryCode = code) }
    }

    fun updateVehicleLabel(value: String) {
        _uiState.update { it.copy(vehicleLabel = value) }
    }

    fun updateVehicleYear(value: String) {
        _uiState.update { it.copy(vehicleYear = value.filter { ch -> ch.isDigit() }.take(4)) }
    }

    fun updateMileageBand(value: String) {
        _uiState.update { it.copy(annualMileageBand = value) }
    }

    fun selectProfileType(type: InsuranceProfileType) {
        _uiState.update { it.copy(selectedProfileType = type) }
    }

    fun completeOnboarding(onDone: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            val state = _uiState.value
            userProfileRepository.saveUserProfile(
                UserProfile(
                    selectedCountryCode = state.selectedCountryCode,
                    insuranceProfileType = state.selectedProfileType,
                    vehicleLabel = state.vehicleLabel.trim(),
                    vehicleYear = state.vehicleYear.trim(),
                    annualMileageBand = state.annualMileageBand.trim()
                )
            )
            preferencesDataStore.setOnboardingCompleted(true)
            _uiState.update { it.copy(isSaving = false) }
            onDone()
        }
    }

    fun skipOnboarding(onDone: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            val current = userProfileRepository.getUserProfile()
            userProfileRepository.saveUserProfile(current)
            preferencesDataStore.setOnboardingCompleted(true)
            _uiState.update { it.copy(isSaving = false) }
            onDone()
        }
    }
}
