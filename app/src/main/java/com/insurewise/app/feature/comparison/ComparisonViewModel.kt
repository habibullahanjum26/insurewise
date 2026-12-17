package com.insurewise.app.feature.comparison

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.insurewise.app.core.common.CountryConfigs
import com.insurewise.app.domain.model.ComparisonWeights
import com.insurewise.app.domain.model.CoverageKey
import com.insurewise.app.domain.model.PolicyComparisonResult
import com.insurewise.app.domain.model.PolicyCoverageItem
import com.insurewise.app.domain.model.PolicyInput
import com.insurewise.app.domain.model.SavedComparison
import com.insurewise.app.domain.repository.PolicyRepository
import com.insurewise.app.domain.repository.UserProfileRepository
import com.insurewise.app.domain.usecase.ComparePoliciesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ComparisonUiState(
    val policies: List<PolicyInput> = emptyList(),
    val selectedPolicyIds: Set<Long> = emptySet(),
    val weights: ComparisonWeights = ComparisonWeights(),
    val comparisonResult: PolicyComparisonResult? = null,
    val savedComparisons: List<SavedComparison> = emptyList(),
    val currencySymbol: String = "$",
    val statusMessage: String? = null
)

@HiltViewModel
class ComparisonViewModel @Inject constructor(
    private val policyRepository: PolicyRepository,
    private val userProfileRepository: UserProfileRepository,
    private val comparePoliciesUseCase: ComparePoliciesUseCase
) : ViewModel() {

    private val selectedIds = MutableStateFlow<Set<Long>>(emptySet())
    private val weights = MutableStateFlow(ComparisonWeights())
    private val statusMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<ComparisonUiState> = combine(
        policyRepository.observePolicies(),
        policyRepository.observeComparisons(),
        userProfileRepository.observeUserProfile(),
        selectedIds,
        combine(weights, statusMessage) { w, msg -> w to msg }
    ) { policies, savedComparisons, profile, selected, (w, msg) ->
        val effectiveSelected = if (selected.isEmpty() && policies.size >= 2) {
            policies.take(3).map { it.id }.toSet()
        } else {
            selected.filter { id -> policies.any { it.id == id } }.toSet()
        }
        val chosenPolicies = policies.filter { effectiveSelected.contains(it.id) }
        val result = if (chosenPolicies.size >= 2) {
            comparePoliciesUseCase(chosenPolicies, w).getOrNull()
        } else null

        ComparisonUiState(
            policies = policies,
            selectedPolicyIds = effectiveSelected,
            weights = w,
            comparisonResult = result,
            savedComparisons = savedComparisons,
            currencySymbol = CountryConfigs.byCode(profile.selectedCountryCode).currencySymbol,
            statusMessage = msg
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ComparisonUiState()
    )

    fun togglePolicySelection(policyId: Long) {
        selectedIds.update { current ->
            val base = if (current.isEmpty()) uiState.value.selectedPolicyIds else current
            if (base.contains(policyId)) base - policyId else base + policyId
        }
    }

    fun updateWeights(newWeights: ComparisonWeights) {
        weights.value = newWeights
    }

    fun savePolicy(policy: PolicyInput, onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            if (policy.insurerName.isBlank() || policy.policyName.isBlank()) {
                statusMessage.value = "Insurer name and policy name are required."
                return@launch
            }
            val id = policyRepository.savePolicy(policy)
            selectedIds.update { current -> current + id }
            statusMessage.value = "Policy saved locally."
            onSaved()
        }
    }

    suspend fun loadPolicy(policyId: Long): PolicyInput? = policyRepository.getPolicy(policyId)

    fun deletePolicy(policyId: Long) {
        viewModelScope.launch {
            policyRepository.deletePolicy(policyId)
            selectedIds.update { it - policyId }
            statusMessage.value = "Policy removed."
        }
    }

    fun saveCurrentComparison(title: String) {
        val result = uiState.value.comparisonResult ?: return
        viewModelScope.launch {
            val cleanTitle = title.trim().ifBlank {
                result.policies.joinToString(" vs ") { it.insurerName }.take(48)
            }
            policyRepository.saveComparison(
                SavedComparison(
                    title = cleanTitle,
                    policyIds = result.policies.map { it.id },
                    weights = result.weights,
                    summaryNotes = "${result.policies.size} policies compared"
                )
            )
            statusMessage.value = "Comparison saved for later review."
        }
    }

    fun loadSavedComparison(saved: SavedComparison) {
        selectedIds.value = saved.policyIds.toSet()
        weights.value = saved.weights
        statusMessage.value = "Loaded comparison: ${saved.title}"
    }

    fun deleteSavedComparison(id: Long) {
        viewModelScope.launch {
            policyRepository.deleteComparison(id)
        }
    }

    fun addSamplePoliciesForExploration() {
        viewModelScope.launch {
            val symbol = uiState.value.currencySymbol
            val id1 = policyRepository.savePolicy(
                PolicyInput(
                    insurerName = "Atlas Motor",
                    policyName = "Essential Value",
                    premiumAmount = 1080.0,
                    isAnnualPremium = true,
                    deductibleAmount = 1000.0,
                    durationMonths = 12,
                    currencySymbol = symbol,
                    exclusionsText = "Commercial delivery; Unlisted household drivers; Track use",
                    notes = "Sample entry — replace with your actual insurer quote.",
                    coverages = listOf(
                        PolicyCoverageItem(CoverageKey.LIABILITY, isIncluded = true, limitAmount = 50000.0),
                        PolicyCoverageItem(CoverageKey.COLLISION, isIncluded = true, limitAmount = 25000.0),
                        PolicyCoverageItem(CoverageKey.COMPREHENSIVE, isIncluded = true, limitAmount = 25000.0),
                        PolicyCoverageItem(CoverageKey.PERSONAL_INJURY, isIncluded = true, limitAmount = 5000.0),
                        PolicyCoverageItem(CoverageKey.UNINSURED_MOTORIST, isIncluded = false),
                        PolicyCoverageItem(CoverageKey.ROADSIDE, isIncluded = false),
                        PolicyCoverageItem(CoverageKey.RENTAL, isIncluded = false),
                        PolicyCoverageItem(CoverageKey.GLASS, isIncluded = true)
                    )
                )
            )
            val id2 = policyRepository.savePolicy(
                PolicyInput(
                    insurerName = "Harbor Shield",
                    policyName = "Balanced Guard",
                    premiumAmount = 1290.0,
                    isAnnualPremium = true,
                    deductibleAmount = 500.0,
                    durationMonths = 12,
                    currencySymbol = symbol,
                    exclusionsText = "Paid rideshare without endorsement; Intentional acts",
                    notes = "Sample entry — replace with your actual insurer quote.",
                    coverages = listOf(
                        PolicyCoverageItem(CoverageKey.LIABILITY, isIncluded = true, limitAmount = 150000.0),
                        PolicyCoverageItem(CoverageKey.COLLISION, isIncluded = true, limitAmount = 35000.0),
                        PolicyCoverageItem(CoverageKey.COMPREHENSIVE, isIncluded = true, limitAmount = 35000.0),
                        PolicyCoverageItem(CoverageKey.PERSONAL_INJURY, isIncluded = true, limitAmount = 15000.0),
                        PolicyCoverageItem(CoverageKey.UNINSURED_MOTORIST, isIncluded = true, limitAmount = 50000.0),
                        PolicyCoverageItem(CoverageKey.ROADSIDE, isIncluded = true),
                        PolicyCoverageItem(CoverageKey.RENTAL, isIncluded = true, limitAmount = 900.0),
                        PolicyCoverageItem(CoverageKey.GLASS, isIncluded = true)
                    )
                )
            )
            selectedIds.value = setOf(id1, id2)
            statusMessage.value = "Added 2 example policies to explore side-by-side comparison."
        }
    }

    fun clearStatusMessage() {
        statusMessage.value = null
    }
}
