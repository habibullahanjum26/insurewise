package com.insurewise.app.domain.usecase

import com.insurewise.app.core.common.CountryConfigs
import com.insurewise.app.domain.model.BudgetAnalysis
import com.insurewise.app.domain.model.BudgetInput
import com.insurewise.app.domain.model.ComparisonWeights
import com.insurewise.app.domain.model.CoverageKey
import com.insurewise.app.domain.model.DeductibleCalculationInput
import com.insurewise.app.domain.model.DeductibleCalculationResult
import com.insurewise.app.domain.model.PolicyComparisonResult
import com.insurewise.app.domain.model.PolicyDifference
import com.insurewise.app.domain.model.PolicyEvaluation
import com.insurewise.app.domain.model.PolicyInput
import com.insurewise.app.domain.model.PremiumCalculationInput
import com.insurewise.app.domain.model.PremiumCalculationResult
import javax.inject.Inject
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

class CalculatePremiumUseCase @Inject constructor() {
    operator fun invoke(input: PremiumCalculationInput): Result<PremiumCalculationResult> {
        if (input.baseAmount < 0.0 || input.feesAmount < 0.0) {
            return Result.failure(IllegalArgumentException("Amounts cannot be negative."))
        }
        if (input.durationMonths !in 1..60) {
            return Result.failure(IllegalArgumentException("Duration must be between 1 and 60 months."))
        }
        if (input.taxPercent < 0.0 || input.taxPercent > 100.0) {
            return Result.failure(IllegalArgumentException("Tax percentage must be between 0 and 100."))
        }
        if (input.discountPercent < 0.0 || input.discountPercent > 100.0) {
            return Result.failure(IllegalArgumentException("Discount percentage must be between 0 and 100."))
        }

        val annualizedBase = if (input.isAnnualInput) input.baseAmount else input.baseAmount * 12.0
        val proratedBase = annualizedBase * (input.durationMonths / 12.0)
        val discountAmount = proratedBase * (input.discountPercent / 100.0)
        val discountedBase = max(0.0, proratedBase - discountAmount)
        val subtotalBeforeTax = discountedBase + input.feesAmount
        val taxAmount = subtotalBeforeTax * (input.taxPercent / 100.0)
        val totalCost = subtotalBeforeTax + taxAmount
        val monthlyEquivalent = totalCost / input.durationMonths
        val annualEquivalent = monthlyEquivalent * 12.0

        return Result.success(
            PremiumCalculationResult(
                input = input,
                proratedBase = proratedBase,
                discountAmount = discountAmount,
                taxAmount = taxAmount,
                totalCost = totalCost,
                monthlyEquivalent = monthlyEquivalent,
                annualEquivalent = annualEquivalent
            )
        )
    }
}

class CalculateDeductibleUseCase @Inject constructor() {
    operator fun invoke(input: DeductibleCalculationInput): Result<DeductibleCalculationResult> {
        if (input.repairCost < 0.0 || input.coverageLimit < 0.0 || input.deductibleAmount < 0.0) {
            return Result.failure(IllegalArgumentException("Repair cost, limit, and deductible cannot be negative."))
        }

        val eligible = min(input.repairCost, input.coverageLimit)
        val insurerPayment = max(0.0, eligible - input.deductibleAmount)
        val customerPayment = input.repairCost - insurerPayment
        val uncoveredAboveLimit = max(0.0, input.repairCost - input.coverageLimit)

        return Result.success(
            DeductibleCalculationResult(
                input = input,
                eligibleAmount = eligible,
                insurerPayment = insurerPayment,
                customerPayment = customerPayment,
                uncoveredAboveLimit = uncoveredAboveLimit
            )
        )
    }
}

class AnalyzeBudgetUseCase @Inject constructor() {
    operator fun invoke(input: BudgetInput): Result<BudgetAnalysis> {
        if (
            input.monthlyPremium < 0.0 ||
            input.monthlyFuelCost < 0.0 ||
            input.monthlyMaintenanceCost < 0.0 ||
            input.monthlyParkingTollsCost < 0.0 ||
            input.targetInsuranceBudget < 0.0 ||
            (input.monthlyIncome != null && input.monthlyIncome < 0.0)
        ) {
            return Result.failure(IllegalArgumentException("Budget values cannot be negative."))
        }

        val totalMonthlyVehicleCost = input.monthlyPremium +
            input.monthlyFuelCost +
            input.monthlyMaintenanceCost +
            input.monthlyParkingTollsCost

        val budgetVariance = input.targetInsuranceBudget - input.monthlyPremium
        val isWithinBudget = input.monthlyPremium <= input.targetInsuranceBudget
        val insuranceShareOfVehicleCostPercent = if (totalMonthlyVehicleCost > 0.0) {
            (input.monthlyPremium / totalMonthlyVehicleCost) * 100.0
        } else {
            0.0
        }

        val income = input.monthlyIncome?.takeIf { it > 0.0 }
        val insuranceShareOfIncomePercent = income?.let { (input.monthlyPremium / it) * 100.0 }
        val vehicleShareOfIncomePercent = income?.let { (totalMonthlyVehicleCost / it) * 100.0 }

        return Result.success(
            BudgetAnalysis(
                input = input,
                totalMonthlyVehicleCost = totalMonthlyVehicleCost,
                annualInsuranceCost = input.monthlyPremium * 12.0,
                annualTotalVehicleCost = totalMonthlyVehicleCost * 12.0,
                budgetVariance = budgetVariance,
                isWithinBudget = isWithinBudget,
                insuranceShareOfVehicleCostPercent = insuranceShareOfVehicleCostPercent,
                insuranceShareOfIncomePercent = insuranceShareOfIncomePercent,
                vehicleShareOfIncomePercent = vehicleShareOfIncomePercent
            )
        )
    }
}

class ComparePoliciesUseCase @Inject constructor() {
    operator fun invoke(
        policies: List<PolicyInput>,
        weights: ComparisonWeights
    ): Result<PolicyComparisonResult> {
        if (policies.size < 2) {
            return Result.failure(IllegalArgumentException("Select or add at least 2 policies to compare."))
        }

        val differences = mutableListOf<PolicyDifference>()

        // 1. Annualized Cost comparison
        val annualCosts = policies.map { it.annualEquivalent }
        if (annualCosts.distinct().size > 1) {
            differences.add(
                PolicyDifference(
                    attribute = "Annualized Premium",
                    valuesByPolicyId = policies.associate {
                        it.id to "${CountryConfigs.formatMoney(it.annualEquivalent, it.currencySymbol)}/yr (${CountryConfigs.formatMoney(it.monthlyEquivalent, it.currencySymbol)}/mo)"
                    },
                    note = "Normalized to 12 months. Lower upfront cost does not mean better protection if limits are lower or deductibles are higher."
                )
            )
        }

        // 2. Deductible comparison
        val deductibles = policies.map { it.deductibleAmount }
        if (deductibles.distinct().size > 1) {
            differences.add(
                PolicyDifference(
                    attribute = "Deductible / Excess",
                    valuesByPolicyId = policies.associate { policy ->
                        policy.id to (policy.deductibleAmount?.let {
                            CountryConfigs.formatMoney(it, policy.currencySymbol)
                        } ?: "Missing")
                    },
                    note = "Amount you pay out of pocket on covered own-damage claims before insurer payout begins."
                )
            )
        }

        // 3. Duration comparison
        if (policies.map { it.durationMonths }.distinct().size > 1) {
            differences.add(
                PolicyDifference(
                    attribute = "Policy Term",
                    valuesByPolicyId = policies.associate { it.id to "${it.durationMonths} months" },
                    note = "Shorter terms may re-price sooner; annual terms lock rate longer."
                )
            )
        }

        // 4. Coverage items comparison
        CoverageKey.entries.forEach { key ->
            val rendered = policies.associate { policy ->
                val cov = policy.coverageFor(key)
                val label = when {
                    cov == null || cov.isIncluded == null -> "Not entered"
                    cov.isIncluded == false -> "Not included"
                    cov.limitAmount != null -> "Included (${CountryConfigs.formatMoney(cov.limitAmount, policy.currencySymbol)})"
                    else -> "Included (limit unspecified)"
                }
                policy.id to label
            }
            if (rendered.values.distinct().size > 1) {
                differences.add(
                    PolicyDifference(
                        attribute = key.defaultLabel,
                        valuesByPolicyId = rendered,
                        note = "Verify exact sub-limits, waiting periods, and per-incident caps in the policy wording."
                    )
                )
            }
        }

        // 5. Exclusions
        val exclusionsToReview = policies.associate { policy ->
            val items = policy.exclusionsText
                .split("\n", ";", ",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .ifEmpty { listOf("No exclusions recorded yet — review full policy wording before deciding.") }
            policy.id to items
        }

        // 6. Priority-weighted alignment score + trade-offs (never "best" or "safest" by price)
        val minCost = annualCosts.minOrNull() ?: 0.0
        val maxCost = annualCosts.maxOrNull() ?: 0.0
        val liabilityLimits = policies.map { it.coverageFor(CoverageKey.LIABILITY)?.limitAmount ?: 0.0 }
        val maxLiability = liabilityLimits.maxOrNull() ?: 0.0
        val maxDeductible = deductibles.filterNotNull().maxOrNull() ?: 0.0

        val totalWeight = max(
            1,
            weights.costWeight + weights.liabilityWeight + weights.deductibleWeight + weights.extrasWeight
        )

        val evaluations = policies.map { policy ->
            val costScore = if (maxCost > minCost) {
                1.0 - ((policy.annualEquivalent - minCost) / (maxCost - minCost))
            } else 1.0

            val liabilityCov = policy.coverageFor(CoverageKey.LIABILITY)
            val liabilityScore = when {
                liabilityCov?.isIncluded != true -> 0.0
                maxLiability > 0.0 && (liabilityCov.limitAmount ?: 0.0) > 0.0 ->
                    ((liabilityCov.limitAmount ?: 0.0) / maxLiability).coerceIn(0.0, 1.0)
                else -> 0.5
            }

            val deductibleScore = when (val ded = policy.deductibleAmount) {
                null -> 0.3
                else -> if (maxDeductible > 0.0) (1.0 - (ded / maxDeductible)).coerceIn(0.1, 1.0) else 1.0
            }

            val extraKeys = listOf(
                CoverageKey.COLLISION,
                CoverageKey.COMPREHENSIVE,
                CoverageKey.PERSONAL_INJURY,
                CoverageKey.UNINSURED_MOTORIST,
                CoverageKey.ROADSIDE,
                CoverageKey.RENTAL,
                CoverageKey.GLASS
            )
            val includedExtras = extraKeys.count { policy.coverageFor(it)?.isIncluded == true }
            val extrasScore = includedExtras.toDouble() / extraKeys.size

            val weighted = (
                costScore * weights.costWeight +
                    liabilityScore * weights.liabilityWeight +
                    deductibleScore * weights.deductibleWeight +
                    extrasScore * weights.extrasWeight
                ) / totalWeight

            val scorePercent = (weighted * 100.0).roundToInt().coerceIn(0, 100)

            val missing = buildList {
                if (policy.deductibleAmount == null) add("Deductible / excess amount")
                if (policy.exclusionsText.isBlank()) add("Policy exclusions")
                CoverageKey.entries.forEach { key ->
                    val cov = policy.coverageFor(key)
                    if (cov == null || cov.isIncluded == null) {
                        add("${key.defaultLabel} status")
                    } else if (cov.isIncluded && cov.limitAmount == null &&
                        (key == CoverageKey.LIABILITY || key == CoverageKey.COLLISION || key == CoverageKey.COMPREHENSIVE)
                    ) {
                        add("${key.defaultLabel} limit")
                    }
                }
            }

            val strengths = buildList {
                if (policy.annualEquivalent == minCost && annualCosts.distinct().size > 1) {
                    add("Lowest annualized premium among compared quotes")
                }
                if (liabilityCov?.isIncluded == true && (liabilityCov.limitAmount ?: 0.0) == maxLiability && maxLiability > 0.0) {
                    add("Highest entered liability limit")
                }
                if (policy.deductibleAmount != null && policy.deductibleAmount == deductibles.filterNotNull().minOrNull()) {
                    add("Lowest out-of-pocket deductible on covered claims")
                }
                if (includedExtras >= 5) {
                    add("Includes $includedExtras of 7 optional protection categories")
                }
            }.ifEmpty { listOf("Balanced mid-tier entry across entered attributes") }

            val tradeOffs = buildList {
                if (policy.annualEquivalent == minCost && includedExtras < 4) {
                    add("Lower price comes with fewer extra protections — check out-of-pocket exposure for theft, weather, or uninsured drivers.")
                }
                if ((policy.deductibleAmount ?: 0.0) > (deductibles.filterNotNull().minOrNull() ?: 0.0)) {
                    val diff = (policy.deductibleAmount ?: 0.0) - (deductibles.filterNotNull().minOrNull() ?: 0.0)
                    add("Higher deductible increases per-claim out-of-pocket cost by ${CountryConfigs.formatMoney(diff, policy.currencySymbol)}.")
                }
                if (policy.coverageFor(CoverageKey.UNINSURED_MOTORIST)?.isIncluded == false) {
                    add("Excludes uninsured motorist protection — confirm local requirements and personal risk.")
                }
                if (policy.coverageFor(CoverageKey.RENTAL)?.isIncluded == false || policy.coverageFor(CoverageKey.ROADSIDE)?.isIncluded == false) {
                    add("Missing rental or roadside assistance could mean extra out-of-pocket costs during repairs.")
                }
                if (missing.isNotEmpty()) {
                    add("${missing.size} coverage or limit detail(s) are still unconfirmed.")
                }
            }.ifEmpty { listOf("Review exact policy wording and sub-limits before binding.") }

            PolicyEvaluation(
                policyId = policy.id,
                policyTitle = "${policy.insurerName} — ${policy.policyName}".trim(' ', '—'),
                weightedAlignmentScore = scorePercent,
                annualCost = policy.annualEquivalent,
                monthlyCost = policy.monthlyEquivalent,
                strengths = strengths,
                tradeOffs = tradeOffs,
                missingFields = missing
            )
        }

        return Result.success(
            PolicyComparisonResult(
                policies = policies,
                weights = weights,
                differences = differences,
                exclusionsToReview = exclusionsToReview,
                evaluations = evaluations,
                guidanceNote = "Alignment scores reflect your personal priority weights only. InsureWise never declares a cheapest or safest policy — always weigh coverage limits, deductibles, and exclusions in the official policy wording."
            )
        )
    }
}
