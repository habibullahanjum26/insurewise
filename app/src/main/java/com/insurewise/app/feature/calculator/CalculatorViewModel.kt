package com.insurewise.app.feature.calculator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.insurewise.app.core.common.CountryConfigs
import com.insurewise.app.domain.model.BudgetAnalysis
import com.insurewise.app.domain.model.BudgetInput
import com.insurewise.app.domain.model.DeductibleCalculationInput
import com.insurewise.app.domain.model.DeductibleCalculationResult
import com.insurewise.app.domain.model.PremiumCalculationInput
import com.insurewise.app.domain.model.PremiumCalculationResult
import com.insurewise.app.domain.repository.CalculatorRepository
import com.insurewise.app.domain.repository.UserProfileRepository
import com.insurewise.app.domain.usecase.AnalyzeBudgetUseCase
import com.insurewise.app.domain.usecase.CalculateDeductibleUseCase
import com.insurewise.app.domain.usecase.CalculatePremiumUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CalculatorUiState(
    val currencySymbol: String = "$",
    val deductibleTerm: String = "Deductible",
    val premiumResult: PremiumCalculationResult? = null,
    val premiumError: String? = null,
    val premiumHistory: List<PremiumCalculationResult> = emptyList(),
    val deductibleResult: DeductibleCalculationResult? = null,
    val deductibleError: String? = null,
    val deductibleHistory: List<DeductibleCalculationResult> = emptyList(),
    val savedBudget: BudgetInput? = null,
    val budgetAnalysis: BudgetAnalysis? = null,
    val budgetError: String? = null
)

@HiltViewModel
class CalculatorViewModel @Inject constructor(
    private val calculatorRepository: CalculatorRepository,
    userProfileRepository: UserProfileRepository,
    private val calculatePremiumUseCase: CalculatePremiumUseCase,
    private val calculateDeductibleUseCase: CalculateDeductibleUseCase,
    private val analyzeBudgetUseCase: AnalyzeBudgetUseCase
) : ViewModel() {

    private val localResults = MutableStateFlow(LocalCalcState())

    private data class LocalCalcState(
        val premiumResult: PremiumCalculationResult? = null,
        val premiumError: String? = null,
        val deductibleResult: DeductibleCalculationResult? = null,
        val deductibleError: String? = null,
        val budgetAnalysis: BudgetAnalysis? = null,
        val budgetError: String? = null
    )

    val uiState: StateFlow<CalculatorUiState> = combine(
        userProfileRepository.observeUserProfile(),
        calculatorRepository.observePremiumHistory(),
        calculatorRepository.observeDeductibleHistory(),
        calculatorRepository.observeBudget(),
        localResults
    ) { profile, premiumHist, deductibleHist, savedBudget, local ->
        val country = CountryConfigs.byCode(profile.selectedCountryCode)
        val initialBudgetAnalysis = local.budgetAnalysis ?: savedBudget?.let {
            analyzeBudgetUseCase(it).getOrNull()
        }
        CalculatorUiState(
            currencySymbol = country.currencySymbol,
            deductibleTerm = country.deductibleTerm,
            premiumResult = local.premiumResult,
            premiumError = local.premiumError,
            premiumHistory = premiumHist,
            deductibleResult = local.deductibleResult,
            deductibleError = local.deductibleError,
            deductibleHistory = deductibleHist,
            savedBudget = savedBudget,
            budgetAnalysis = initialBudgetAnalysis,
            budgetError = local.budgetError
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CalculatorUiState()
    )

    fun calculatePremium(input: PremiumCalculationInput, saveToHistory: Boolean) {
        val outcome = calculatePremiumUseCase(input)
        outcome.onSuccess { res ->
            localResults.value = localResults.value.copy(
                premiumResult = res,
                premiumError = null
            )
            if (saveToHistory) {
                viewModelScope.launch { calculatorRepository.savePremiumCalculation(res) }
            }
        }.onFailure { err ->
            localResults.value = localResults.value.copy(
                premiumError = err.message ?: "Check your numbers and try again."
            )
        }
    }

    fun deletePremiumHistoryItem(id: Long) {
        viewModelScope.launch { calculatorRepository.deletePremiumCalculation(id) }
    }

    fun calculateDeductible(input: DeductibleCalculationInput, saveToHistory: Boolean) {
        val outcome = calculateDeductibleUseCase(input)
        outcome.onSuccess { res ->
            localResults.value = localResults.value.copy(
                deductibleResult = res,
                deductibleError = null
            )
            if (saveToHistory) {
                viewModelScope.launch { calculatorRepository.saveDeductibleCalculation(res) }
            }
        }.onFailure { err ->
            localResults.value = localResults.value.copy(
                deductibleError = err.message ?: "Check your numbers and try again."
            )
        }
    }

    fun deleteDeductibleHistoryItem(id: Long) {
        viewModelScope.launch { calculatorRepository.deleteDeductibleCalculation(id) }
    }

    fun analyzeAndSaveBudget(input: BudgetInput, save: Boolean) {
        val outcome = analyzeBudgetUseCase(input)
        outcome.onSuccess { analysis ->
            localResults.value = localResults.value.copy(
                budgetAnalysis = analysis,
                budgetError = null
            )
            if (save) {
                viewModelScope.launch { calculatorRepository.saveBudget(input) }
            }
        }.onFailure { err ->
            localResults.value = localResults.value.copy(
                budgetError = err.message ?: "Check your budget numbers."
            )
        }
    }
}
