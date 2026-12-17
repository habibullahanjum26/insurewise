package com.insurewise.app.core.database.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "premium_calculations",
    indices = [Index(value = ["createdAtMillis"])]
)
data class PremiumCalculationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val label: String,
    val baseAmount: Double,
    val isAnnualInput: Boolean,
    val durationMonths: Int,
    val feesAmount: Double,
    val taxPercent: Double,
    val discountPercent: Double,
    val totalCost: Double,
    val monthlyEquivalent: Double,
    val annualEquivalent: Double,
    val currencySymbol: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "deductible_calculations",
    indices = [Index(value = ["createdAtMillis"])]
)
data class DeductibleCalculationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val label: String,
    val repairCost: Double,
    val coverageLimit: Double,
    val deductibleAmount: Double,
    val eligibleAmount: Double,
    val insurerPayment: Double,
    val customerPayment: Double,
    val currencySymbol: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "insurance_budgets",
    indices = [Index(value = ["updatedAtMillis"])]
)
data class InsuranceBudgetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val encryptedMonthlyIncome: String,
    val monthlyPremium: Double,
    val monthlyFuelCost: Double,
    val monthlyMaintenanceCost: Double,
    val monthlyParkingTollsCost: Double,
    val targetInsuranceBudget: Double,
    val currencySymbol: String,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "claim_records",
    indices = [Index(value = ["updatedAtMillis"]), Index(value = ["status"])]
)
data class ClaimRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val everyoneSafe: Boolean = false,
    val emergencyServicesContacted: Boolean = false,
    val movedToSafeArea: Boolean = false,
    val incidentDateText: String = "",
    val locationText: String = "",
    val vehiclesInvolved: String = "",
    val encryptedDescription: String = "",
    val damageSummary: String = "",
    val witnesses: String = "",
    val policeReportRef: String = "",
    val insurerContact: String = "",
    val hasPolicyCopy: Boolean = false,
    val hasPhotos: Boolean = false,
    val hasPoliceReport: Boolean = false,
    val hasRepairEstimate: Boolean = false,
    val currentStepIndex: Int = 0,
    val status: String = "DRAFT",
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "claim_attachments",
    foreignKeys = [
        ForeignKey(
            entity = ClaimRecordEntity::class,
            parentColumns = ["id"],
            childColumns = ["claimId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["claimId"])]
)
data class ClaimAttachmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val claimId: Long,
    val uriString: String,
    val displayName: String,
    val mimeType: String,
    val addedAtMillis: Long = System.currentTimeMillis()
)
