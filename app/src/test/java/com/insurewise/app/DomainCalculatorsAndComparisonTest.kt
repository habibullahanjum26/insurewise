package com.insurewise.app

import com.insurewise.app.domain.model.BudgetInput
import com.insurewise.app.domain.model.ComparisonWeights
import com.insurewise.app.domain.model.CoverageKey
import com.insurewise.app.domain.model.DeductibleCalculationInput
import com.insurewise.app.domain.model.PolicyCoverageItem
import com.insurewise.app.domain.model.PolicyInput
import com.insurewise.app.domain.model.PremiumCalculationInput
import com.insurewise.app.domain.usecase.AnalyzeBudgetUseCase
import com.insurewise.app.domain.usecase.CalculateDeductibleUseCase
import com.insurewise.app.domain.usecase.CalculatePremiumUseCase
import com.insurewise.app.domain.usecase.ComparePoliciesUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DomainCalculatorsAndComparisonTest {

    private val premiumCalc = CalculatePremiumUseCase()
    private val deductibleCalc = CalculateDeductibleUseCase()
    private val budgetAnalyzer = AnalyzeBudgetUseCase()
    private val policyComparator = ComparePoliciesUseCase()

    @Test
    fun `premium calculation with annual input discount fees and tax`() {
        val result = premiumCalc(
            PremiumCalculationInput(
                baseAmount = 1000.0,
                isAnnualInput = true,
                durationMonths = 12,
                feesAmount = 50.0,
                taxPercent = 10.0,
                discountPercent = 10.0
            )
        ).getOrThrow()

        // 1000 - 10% = 900; + 50 fee = 950; + 10% tax = 1045
        assertEquals(100.0, result.discountAmount, 0.01)
        assertEquals(95.0, result.taxAmount, 0.01)
        assertEquals(1045.0, result.totalCost, 0.01)
        assertEquals(1045.0 / 12.0, result.monthlyEquivalent, 0.01)
        assertEquals(1045.0, result.annualEquivalent, 0.01)
    }

    @Test
    fun `premium calculation with 6 month monthly input prorates and annualizes`() {
        val result = premiumCalc(
            PremiumCalculationInput(
                baseAmount = 100.0,
                isAnnualInput = false,
                durationMonths = 6,
                feesAmount = 0.0,
                taxPercent = 0.0,
                discountPercent = 0.0
            )
        ).getOrThrow()

        assertEquals(600.0, result.totalCost, 0.01)
        assertEquals(100.0, result.monthlyEquivalent, 0.01)
        assertEquals(1200.0, result.annualEquivalent, 0.01)
    }

    @Test
    fun `premium calculation rejects invalid duration or negative amounts`() {
        assertTrue(
            premiumCalc(
                PremiumCalculationInput(
                    baseAmount = -10.0,
                    isAnnualInput = true,
                    durationMonths = 12,
                    feesAmount = 0.0,
                    taxPercent = 0.0,
                    discountPercent = 0.0
                )
            ).isFailure
        )
        assertTrue(
            premiumCalc(
                PremiumCalculationInput(
                    baseAmount = 1000.0,
                    isAnnualInput = true,
                    durationMonths = 0,
                    feesAmount = 0.0,
                    taxPercent = 0.0,
                    discountPercent = 0.0
                )
            ).isFailure
        )
    }

    @Test
    fun `deductible calculation handles repair below deductible`() {
        val res = deductibleCalc(
            DeductibleCalculationInput(
                repairCost = 400.0,
                coverageLimit = 20000.0,
                deductibleAmount = 500.0
            )
        ).getOrThrow()

        assertEquals(400.0, res.eligibleAmount, 0.01)
        assertEquals(0.0, res.insurerPayment, 0.01)
        assertEquals(400.0, res.customerPayment, 0.01)
    }

    @Test
    fun `deductible calculation handles repair exceeding coverage limit`() {
        val res = deductibleCalc(
            DeductibleCalculationInput(
                repairCost = 18000.0,
                coverageLimit = 15000.0,
                deductibleAmount = 1000.0
            )
        ).getOrThrow()

        assertEquals(15000.0, res.eligibleAmount, 0.01)
        assertEquals(14000.0, res.insurerPayment, 0.01)
        assertEquals(4000.0, res.customerPayment, 0.01)
        assertEquals(3000.0, res.uncoveredAboveLimit, 0.01)
    }

    @Test
    fun `budget analysis calculates total cost variance and optional income share`() {
        val withIncome = budgetAnalyzer(
            BudgetInput(
                monthlyIncome = 4000.0,
                monthlyPremium = 150.0,
                monthlyFuelCost = 150.0,
                monthlyMaintenanceCost = 60.0,
                monthlyParkingTollsCost = 40.0,
                targetInsuranceBudget = 140.0
            )
        ).getOrThrow()

        assertEquals(400.0, withIncome.totalMonthlyVehicleCost, 0.01)
        assertEquals(-10.0, withIncome.budgetVariance, 0.01)
        assertFalse(withIncome.isWithinBudget)
        assertEquals(37.5, withIncome.insuranceShareOfVehicleCostPercent, 0.01)
        assertEquals(3.75, withIncome.insuranceShareOfIncomePercent!!, 0.01)

        val noIncome = budgetAnalyzer(
            BudgetInput(
                monthlyIncome = null,
                monthlyPremium = 100.0,
                monthlyFuelCost = 100.0,
                monthlyMaintenanceCost = 0.0,
                monthlyParkingTollsCost = 0.0,
                targetInsuranceBudget = 120.0
            )
        ).getOrThrow()

        assertTrue(noIncome.isWithinBudget)
        assertNull(noIncome.insuranceShareOfIncomePercent)
    }

    @Test
    fun `policy comparison highlights differences missing info and avoids price-only best claim`() {
        val p1 = PolicyInput(
            id = 1L,
            insurerName = "BudgetCo",
            policyName = "Basic",
            premiumAmount = 900.0,
            isAnnualPremium = true,
            deductibleAmount = null,
            durationMonths = 12,
            exclusionsText = "",
            coverages = listOf(
                PolicyCoverageItem(CoverageKey.LIABILITY, isIncluded = true, limitAmount = 25000.0),
                PolicyCoverageItem(CoverageKey.UNINSURED_MOTORIST, isIncluded = false)
            )
        )
        val p2 = PolicyInput(
            id = 2L,
            insurerName = "ShieldCo",
            policyName = "Plus",
            premiumAmount = 100.0,
            isAnnualPremium = false,
            deductibleAmount = 500.0,
            durationMonths = 12,
            exclusionsText = "Commercial delivery",
            coverages = listOf(
                PolicyCoverageItem(CoverageKey.LIABILITY, isIncluded = true, limitAmount = 100000.0),
                PolicyCoverageItem(CoverageKey.UNINSURED_MOTORIST, isIncluded = true, limitAmount = 50000.0)
            )
        )

        val result = policyComparator(listOf(p1, p2), ComparisonWeights()).getOrThrow()
        assertTrue(result.differences.any { it.attribute == "Annualized Premium" })
        assertTrue(result.differences.any { it.attribute == "Deductible / Excess" })
        val p1Eval = result.evaluations.first { it.policyId == 1L }
        assertTrue(p1Eval.missingFields.contains("Deductible / excess amount"))
        assertTrue(p1Eval.missingFields.contains("Policy exclusions"))
        assertTrue(result.guidanceNote.contains("never declares a cheapest or safest policy", ignoreCase = true))
    }

    @Test
    fun `policy comparison requires at least 2 policies`() {
        val single = PolicyInput(
            id = 1L,
            insurerName = "Solo",
            policyName = "One",
            premiumAmount = 1000.0,
            isAnnualPremium = true,
            deductibleAmount = 500.0
        )
        assertTrue(policyComparator(listOf(single), ComparisonWeights()).isFailure)
    }
}
