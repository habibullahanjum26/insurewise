package com.insurewise.app.core.database.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "user_preferences")
data class UserPreferenceEntity(
    @PrimaryKey val id: Int = 1,
    val selectedCountryCode: String = "US",
    val insuranceProfileType: String = "EXISTING_POLICYHOLDER",
    val vehicleLabel: String = "",
    val vehicleYear: String = "",
    val annualMileageBand: String = "",
    val renewalTargetMillis: Long? = null,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "country_profiles")
data class CountryProfileEntity(
    @PrimaryKey val code: String,
    val name: String,
    val currencyCode: String,
    val currencySymbol: String,
    val deductibleTerm: String,
    val liabilityTerm: String,
    val regionalWarning: String,
    val isUserSelected: Boolean = false
)

@Entity(
    tableName = "insurance_policies",
    indices = [Index(value = ["updatedAtMillis"]), Index(value = ["insurerName"])]
)
data class InsurancePolicyEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val insurerName: String,
    val policyName: String,
    val premiumAmount: Double,
    val isAnnualPremium: Boolean,
    val deductibleAmount: Double?,
    val durationMonths: Int,
    val currencySymbol: String,
    val exclusionsText: String,
    val notes: String,
    val isArchived: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "policy_coverages",
    foreignKeys = [
        ForeignKey(
            entity = InsurancePolicyEntity::class,
            parentColumns = ["id"],
            childColumns = ["policyId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["policyId"]), Index(value = ["coverageKey"])]
)
data class PolicyCoverageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val policyId: Long,
    val coverageKey: String,
    val displayLabel: String,
    val isIncluded: Boolean?,
    val limitAmount: Double?,
    val limitNotes: String = ""
)

@Entity(
    tableName = "policy_comparisons",
    indices = [Index(value = ["createdAtMillis"])]
)
data class PolicyComparisonEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val policyIds: List<Long>,
    val weightCost: Int = 3,
    val weightLiability: Int = 4,
    val weightDeductible: Int = 3,
    val weightExtras: Int = 2,
    val summaryNotes: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)
