package com.insurewise.app.domain.model

enum class InsuranceProfileType(val label: String, val subtitle: String) {
    FIRST_TIME_BUYER("First-Time Buyer", "Learning fundamentals before buying your first policy"),
    EXISTING_POLICYHOLDER("Existing Policyholder", "Managing current coverage, documents, and budget"),
    RENEWING("Renewing Soon", "Reviewing renewal rates, gaps, and alternatives"),
    COMPARING("Comparing Policies", "Evaluating competing quotes side by side"),
    PREPARING_CLAIM("Preparing a Claim", "Organizing accident facts, photos, and paperwork")
}

data class UserProfile(
    val selectedCountryCode: String = "US",
    val insuranceProfileType: InsuranceProfileType = InsuranceProfileType.EXISTING_POLICYHOLDER,
    val vehicleLabel: String = "",
    val vehicleYear: String = "",
    val annualMileageBand: String = "",
    val renewalTargetMillis: Long? = null
)

enum class CoverageKey(val defaultLabel: String) {
    LIABILITY("Liability Coverage"),
    COLLISION("Collision Coverage"),
    COMPREHENSIVE("Comprehensive Coverage"),
    PERSONAL_INJURY("Personal Injury / Medical"),
    UNINSURED_MOTORIST("Uninsured Motorist"),
    ROADSIDE("Roadside Assistance"),
    RENTAL("Rental Car Reimbursement"),
    GLASS("Windshield & Glass")
}

data class PolicyCoverageItem(
    val key: CoverageKey,
    val label: String = key.defaultLabel,
    val isIncluded: Boolean? = null,
    val limitAmount: Double? = null,
    val limitNotes: String = ""
)

data class PolicyInput(
    val id: Long = 0L,
    val insurerName: String,
    val policyName: String,
    val premiumAmount: Double,
    val isAnnualPremium: Boolean,
    val deductibleAmount: Double?,
    val durationMonths: Int = 12,
    val currencySymbol: String = "$",
    val exclusionsText: String = "",
    val notes: String = "",
    val coverages: List<PolicyCoverageItem> = CoverageKey.entries.map { PolicyCoverageItem(key = it) },
    val updatedAtMillis: Long = System.currentTimeMillis()
) {
    val annualEquivalent: Double
        get() = if (isAnnualPremium) {
            if (durationMonths > 0) premiumAmount * (12.0 / durationMonths) else premiumAmount
        } else {
            premiumAmount * 12.0
        }

    val monthlyEquivalent: Double
        get() = annualEquivalent / 12.0

    fun coverageFor(key: CoverageKey): PolicyCoverageItem? =
        coverages.firstOrNull { it.key == key }
}

data class ComparisonWeights(
    val costWeight: Int = 3,
    val liabilityWeight: Int = 4,
    val deductibleWeight: Int = 3,
    val extrasWeight: Int = 2
)

data class PolicyDifference(
    val attribute: String,
    val valuesByPolicyId: Map<Long, String>,
    val note: String
)

data class PolicyEvaluation(
    val policyId: Long,
    val policyTitle: String,
    val weightedAlignmentScore: Int,
    val annualCost: Double,
    val monthlyCost: Double,
    val strengths: List<String>,
    val tradeOffs: List<String>,
    val missingFields: List<String>
)

data class PolicyComparisonResult(
    val policies: List<PolicyInput>,
    val weights: ComparisonWeights,
    val differences: List<PolicyDifference>,
    val exclusionsToReview: Map<Long, List<String>>,
    val evaluations: List<PolicyEvaluation>,
    val guidanceNote: String
)

data class SavedComparison(
    val id: Long = 0L,
    val title: String,
    val policyIds: List<Long>,
    val weights: ComparisonWeights,
    val summaryNotes: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)

data class PremiumCalculationInput(
    val label: String = "",
    val baseAmount: Double,
    val isAnnualInput: Boolean,
    val durationMonths: Int,
    val feesAmount: Double,
    val taxPercent: Double,
    val discountPercent: Double,
    val currencySymbol: String = "$"
)

data class PremiumCalculationResult(
    val id: Long = 0L,
    val input: PremiumCalculationInput,
    val proratedBase: Double,
    val discountAmount: Double,
    val taxAmount: Double,
    val totalCost: Double,
    val monthlyEquivalent: Double,
    val annualEquivalent: Double,
    val createdAtMillis: Long = System.currentTimeMillis()
)

data class DeductibleCalculationInput(
    val label: String = "",
    val repairCost: Double,
    val coverageLimit: Double,
    val deductibleAmount: Double,
    val currencySymbol: String = "$"
)

data class DeductibleCalculationResult(
    val id: Long = 0L,
    val input: DeductibleCalculationInput,
    val eligibleAmount: Double,
    val insurerPayment: Double,
    val customerPayment: Double,
    val uncoveredAboveLimit: Double,
    val createdAtMillis: Long = System.currentTimeMillis()
)

data class BudgetInput(
    val monthlyIncome: Double? = null,
    val monthlyPremium: Double,
    val monthlyFuelCost: Double,
    val monthlyMaintenanceCost: Double,
    val monthlyParkingTollsCost: Double,
    val targetInsuranceBudget: Double,
    val currencySymbol: String = "$"
)

data class BudgetAnalysis(
    val input: BudgetInput,
    val totalMonthlyVehicleCost: Double,
    val annualInsuranceCost: Double,
    val annualTotalVehicleCost: Double,
    val budgetVariance: Double,
    val isWithinBudget: Boolean,
    val insuranceShareOfVehicleCostPercent: Double,
    val insuranceShareOfIncomePercent: Double?,
    val vehicleShareOfIncomePercent: Double?
)

enum class DocumentType(val label: String) {
    POLICY("Policy Schedule"),
    RENEWAL_NOTICE("Renewal Notice"),
    RECEIPT("Payment Receipt"),
    CLAIM_DOCS("Claim Documentation"),
    ESTIMATE("Repair Estimate"),
    CORRESPONDENCE("Insurer Correspondence"),
    OTHER("Other")
}

data class DocumentRecord(
    val id: Long = 0L,
    val type: DocumentType = DocumentType.POLICY,
    val title: String = "",
    val insurerName: String = "",
    val policyNumber: String = "",
    val issueDateMillis: Long? = null,
    val expiryDateMillis: Long? = null,
    val reminderEnabled: Boolean = false,
    val reminderId: Long? = null,
    val attachmentUri: String = "",
    val attachmentName: String = "",
    val notes: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

enum class ReminderType(val label: String) {
    RENEWAL("Policy Renewal"),
    PREMIUM_PAYMENT("Premium Payment"),
    POLICY_REVIEW("Annual Policy Review"),
    CLAIM_FOLLOW_UP("Claim Follow-Up"),
    CUSTOM("Custom Reminder")
}

enum class ReminderStatus(val label: String) {
    ACTIVE("Active"),
    SNOOZED("Snoozed"),
    COMPLETED("Completed")
}

data class ReminderRecord(
    val id: Long = 0L,
    val type: ReminderType = ReminderType.RENEWAL,
    val title: String = "",
    val notes: String = "",
    val triggerAtMillis: Long = System.currentTimeMillis(),
    val recurrenceIntervalDays: Int? = null,
    val status: ReminderStatus = ReminderStatus.ACTIVE,
    val linkedDocumentId: Long? = null
)

enum class ClaimStatus(val label: String) {
    DRAFT("In Preparation"),
    READY("Summary Ready")
}

data class ClaimDraft(
    val id: Long = 0L,
    val title: String = "",
    val everyoneSafe: Boolean = false,
    val emergencyServicesContacted: Boolean = false,
    val movedToSafeArea: Boolean = false,
    val incidentDateText: String = "",
    val locationText: String = "",
    val vehiclesInvolved: String = "",
    val description: String = "",
    val damageSummary: String = "",
    val witnesses: String = "",
    val policeReportRef: String = "",
    val insurerContact: String = "",
    val hasPolicyCopy: Boolean = false,
    val hasPhotos: Boolean = false,
    val hasPoliceReport: Boolean = false,
    val hasRepairEstimate: Boolean = false,
    val attachmentUris: List<String> = emptyList(),
    val currentStepIndex: Int = 0,
    val status: ClaimStatus = ClaimStatus.DRAFT,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

data class ChapterSection(
    val title: String,
    val body: String
)

data class ChapterQuizQuestion(
    val question: String,
    val options: List<String>,
    val correctOptionIndex: Int,
    val explanation: String
)

data class BookChapter(
    val id: Int,
    val numberLabel: String,
    val title: String,
    val subtitle: String,
    val estimatedMinutes: Int,
    val introduction: String,
    val learningObjectives: List<String>,
    val mainSections: List<ChapterSection>,
    val practicalExamples: List<String>,
    val terminology: List<Pair<String, String>>,
    val commonMistakes: List<String>,
    val checklist: List<String>,
    val keyTakeaways: List<String>,
    val quiz: List<ChapterQuizQuestion>
)

data class ChapterProgressState(
    val chapterId: Int,
    val isCompleted: Boolean = false,
    val quizScorePercent: Int = 0,
    val lastScrollPosition: Int = 0
)

data class ChapterBookmark(
    val id: Long = 0L,
    val chapterId: Int,
    val sectionTitle: String,
    val note: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

data class GlossaryTerm(
    val id: String,
    val term: String,
    val category: String,
    val simpleDefinition: String,
    val example: String,
    val whyItMatters: String,
    val countryVariations: String
)
