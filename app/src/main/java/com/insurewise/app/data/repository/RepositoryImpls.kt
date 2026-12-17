package com.insurewise.app.data.repository

import androidx.room.withTransaction
import com.insurewise.app.core.common.CountryConfigs
import com.insurewise.app.core.common.CryptoManager
import com.insurewise.app.core.database.InsureWiseDatabase
import com.insurewise.app.core.database.dao.CalculatorDao
import com.insurewise.app.core.database.dao.ClaimDao
import com.insurewise.app.core.database.dao.CountryProfileDao
import com.insurewise.app.core.database.dao.DocumentDao
import com.insurewise.app.core.database.dao.LearningDao
import com.insurewise.app.core.database.dao.PolicyDao
import com.insurewise.app.core.database.dao.ReminderDao
import com.insurewise.app.core.database.dao.UserPreferenceDao
import com.insurewise.app.core.database.entities.BookmarkEntity
import com.insurewise.app.core.database.entities.ChapterProgressEntity
import com.insurewise.app.core.database.entities.ClaimAttachmentEntity
import com.insurewise.app.core.database.entities.ClaimRecordEntity
import com.insurewise.app.core.database.entities.CountryProfileEntity
import com.insurewise.app.core.database.entities.DeductibleCalculationEntity
import com.insurewise.app.core.database.entities.GlossaryBookmarkEntity
import com.insurewise.app.core.database.entities.InsuranceBudgetEntity
import com.insurewise.app.core.database.entities.InsuranceDocumentEntity
import com.insurewise.app.core.database.entities.InsurancePolicyEntity
import com.insurewise.app.core.database.entities.PolicyComparisonEntity
import com.insurewise.app.core.database.entities.PolicyCoverageEntity
import com.insurewise.app.core.database.entities.PremiumCalculationEntity
import com.insurewise.app.core.database.entities.ReminderEntity
import com.insurewise.app.core.database.entities.UserPreferenceEntity
import com.insurewise.app.core.datastore.AppPreferencesDataStore
import com.insurewise.app.core.notifications.ReminderScheduler
import com.insurewise.app.domain.model.BudgetInput
import com.insurewise.app.domain.model.ChapterBookmark
import com.insurewise.app.domain.model.ChapterProgressState
import com.insurewise.app.domain.model.ClaimDraft
import com.insurewise.app.domain.model.ClaimStatus
import com.insurewise.app.domain.model.ComparisonWeights
import com.insurewise.app.domain.model.CoverageKey
import com.insurewise.app.domain.model.DeductibleCalculationInput
import com.insurewise.app.domain.model.DeductibleCalculationResult
import com.insurewise.app.domain.model.DocumentRecord
import com.insurewise.app.domain.model.DocumentType
import com.insurewise.app.domain.model.InsuranceProfileType
import com.insurewise.app.domain.model.PolicyCoverageItem
import com.insurewise.app.domain.model.PolicyInput
import com.insurewise.app.domain.model.PremiumCalculationInput
import com.insurewise.app.domain.model.PremiumCalculationResult
import com.insurewise.app.domain.model.ReminderRecord
import com.insurewise.app.domain.model.ReminderStatus
import com.insurewise.app.domain.model.ReminderType
import com.insurewise.app.domain.model.SavedComparison
import com.insurewise.app.domain.model.UserProfile
import com.insurewise.app.domain.repository.CalculatorRepository
import com.insurewise.app.domain.repository.ClaimRepository
import com.insurewise.app.domain.repository.DocumentRepository
import com.insurewise.app.domain.repository.LearningRepository
import com.insurewise.app.domain.repository.PolicyRepository
import com.insurewise.app.domain.repository.ReminderRepository
import com.insurewise.app.domain.repository.UserProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserProfileRepositoryImpl @Inject constructor(
    private val database: InsureWiseDatabase,
    private val userPreferenceDao: UserPreferenceDao,
    private val countryProfileDao: CountryProfileDao,
    private val policyDao: PolicyDao,
    private val calculatorDao: CalculatorDao,
    private val claimDao: ClaimDao,
    private val documentDao: DocumentDao,
    private val reminderDao: ReminderDao,
    private val learningDao: LearningDao,
    private val preferencesDataStore: AppPreferencesDataStore,
    private val reminderScheduler: ReminderScheduler
) : UserProfileRepository {

    override fun observeUserProfile(): Flow<UserProfile> =
        userPreferenceDao.observePreference().map { entity ->
            entity?.toDomain() ?: UserProfile()
        }

    override suspend fun getUserProfile(): UserProfile =
        userPreferenceDao.getPreference()?.toDomain() ?: UserProfile()

    override suspend fun saveUserProfile(profile: UserProfile) {
        val countryEntities = CountryConfigs.all.map { cfg ->
            CountryProfileEntity(
                code = cfg.code,
                name = cfg.name,
                currencyCode = cfg.currencyCode,
                currencySymbol = cfg.currencySymbol,
                deductibleTerm = cfg.deductibleTerm,
                liabilityTerm = cfg.liabilityTerm,
                regionalWarning = cfg.regionalWarning,
                isUserSelected = cfg.code == profile.selectedCountryCode
            )
        }
        database.withTransaction {
            countryProfileDao.upsertAll(countryEntities)
            countryProfileDao.markSelected(profile.selectedCountryCode)
            userPreferenceDao.upsertPreference(
                UserPreferenceEntity(
                    id = 1,
                    selectedCountryCode = profile.selectedCountryCode,
                    insuranceProfileType = profile.insuranceProfileType.name,
                    vehicleLabel = profile.vehicleLabel,
                    vehicleYear = profile.vehicleYear,
                    annualMileageBand = profile.annualMileageBand,
                    renewalTargetMillis = profile.renewalTargetMillis,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
        }
    }

    override suspend fun wipeAllUserData() {
        val activeReminders = reminderDao.getActiveReminders()
        activeReminders.forEach { reminderScheduler.cancelReminder(it.id) }
        database.withTransaction {
            userPreferenceDao.clearAll()
            policyDao.clearPolicies()
            policyDao.clearComparisons()
            calculatorDao.clearPremiumCalculations()
            calculatorDao.clearDeductibleCalculations()
            calculatorDao.clearBudgets()
            claimDao.clearClaims()
            documentDao.clearDocuments()
            reminderDao.clearReminders()
            learningDao.clearChapterProgress()
            learningDao.clearBookmarks()
            learningDao.clearGlossaryBookmarks()
        }
        preferencesDataStore.clearAllPreferences()
    }

    private fun UserPreferenceEntity.toDomain(): UserProfile {
        val type = InsuranceProfileType.entries.firstOrNull { it.name == insuranceProfileType }
            ?: InsuranceProfileType.EXISTING_POLICYHOLDER
        return UserProfile(
            selectedCountryCode = selectedCountryCode,
            insuranceProfileType = type,
            vehicleLabel = vehicleLabel,
            vehicleYear = vehicleYear,
            annualMileageBand = annualMileageBand,
            renewalTargetMillis = renewalTargetMillis
        )
    }
}

@Singleton
class PolicyRepositoryImpl @Inject constructor(
    private val policyDao: PolicyDao
) : PolicyRepository {

    override fun observePolicies(): Flow<List<PolicyInput>> =
        policyDao.observePoliciesWithCoverages().map { list ->
            list.map { relation ->
                val p = relation.policy
                val coverages = CoverageKey.entries.map { key ->
                    val found = relation.coverages.firstOrNull { it.coverageKey == key.name }
                    PolicyCoverageItem(
                        key = key,
                        label = found?.displayLabel ?: key.defaultLabel,
                        isIncluded = found?.isIncluded,
                        limitAmount = found?.limitAmount,
                        limitNotes = found?.limitNotes ?: ""
                    )
                }
                PolicyInput(
                    id = p.id,
                    insurerName = p.insurerName,
                    policyName = p.policyName,
                    premiumAmount = p.premiumAmount,
                    isAnnualPremium = p.isAnnualPremium,
                    deductibleAmount = p.deductibleAmount,
                    durationMonths = p.durationMonths,
                    currencySymbol = p.currencySymbol,
                    exclusionsText = p.exclusionsText,
                    notes = p.notes,
                    coverages = coverages,
                    updatedAtMillis = p.updatedAtMillis
                )
            }
        }

    override suspend fun getPolicy(policyId: Long): PolicyInput? {
        val relation = policyDao.getPolicyWithCoverage(policyId) ?: return null
        val p = relation.policy
        return PolicyInput(
            id = p.id,
            insurerName = p.insurerName,
            policyName = p.policyName,
            premiumAmount = p.premiumAmount,
            isAnnualPremium = p.isAnnualPremium,
            deductibleAmount = p.deductibleAmount,
            durationMonths = p.durationMonths,
            currencySymbol = p.currencySymbol,
            exclusionsText = p.exclusionsText,
            notes = p.notes,
            coverages = CoverageKey.entries.map { key ->
                val found = relation.coverages.firstOrNull { it.coverageKey == key.name }
                PolicyCoverageItem(
                    key = key,
                    label = found?.displayLabel ?: key.defaultLabel,
                    isIncluded = found?.isIncluded,
                    limitAmount = found?.limitAmount,
                    limitNotes = found?.limitNotes ?: ""
                )
            },
            updatedAtMillis = p.updatedAtMillis
        )
    }

    override suspend fun savePolicy(policy: PolicyInput): Long {
        val now = System.currentTimeMillis()
        val entity = InsurancePolicyEntity(
            id = policy.id,
            insurerName = policy.insurerName.trim(),
            policyName = policy.policyName.trim(),
            premiumAmount = policy.premiumAmount,
            isAnnualPremium = policy.isAnnualPremium,
            deductibleAmount = policy.deductibleAmount,
            durationMonths = policy.durationMonths,
            currencySymbol = policy.currencySymbol,
            exclusionsText = policy.exclusionsText.trim(),
            notes = policy.notes.trim(),
            createdAtMillis = if (policy.id == 0L) now else policy.updatedAtMillis,
            updatedAtMillis = now
        )
        val coverageEntities = policy.coverages.map { item ->
            PolicyCoverageEntity(
                policyId = policy.id,
                coverageKey = item.key.name,
                displayLabel = item.label,
                isIncluded = item.isIncluded,
                limitAmount = item.limitAmount,
                limitNotes = item.limitNotes
            )
        }
        return policyDao.savePolicyWithCoverages(entity, coverageEntities)
    }

    override suspend fun deletePolicy(policyId: Long) = policyDao.deletePolicyById(policyId)

    override fun observeComparisons(): Flow<List<SavedComparison>> =
        policyDao.observeComparisons().map { list ->
            list.map {
                SavedComparison(
                    id = it.id,
                    title = it.title,
                    policyIds = it.policyIds,
                    weights = ComparisonWeights(
                        costWeight = it.weightCost,
                        liabilityWeight = it.weightLiability,
                        deductibleWeight = it.weightDeductible,
                        extrasWeight = it.weightExtras
                    ),
                    summaryNotes = it.summaryNotes,
                    createdAtMillis = it.createdAtMillis
                )
            }
        }

    override suspend fun saveComparison(comparison: SavedComparison): Long =
        policyDao.insertComparison(
            PolicyComparisonEntity(
                id = comparison.id,
                title = comparison.title,
                policyIds = comparison.policyIds,
                weightCost = comparison.weights.costWeight,
                weightLiability = comparison.weights.liabilityWeight,
                weightDeductible = comparison.weights.deductibleWeight,
                weightExtras = comparison.weights.extrasWeight,
                summaryNotes = comparison.summaryNotes,
                createdAtMillis = comparison.createdAtMillis
            )
        )

    override suspend fun deleteComparison(id: Long) = policyDao.deleteComparisonById(id)
}

@Singleton
class CalculatorRepositoryImpl @Inject constructor(
    private val calculatorDao: CalculatorDao,
    private val cryptoManager: CryptoManager
) : CalculatorRepository {

    override fun observePremiumHistory(): Flow<List<PremiumCalculationResult>> =
        calculatorDao.observePremiumCalculations().map { items ->
            items.map { e ->
                PremiumCalculationResult(
                    id = e.id,
                    input = PremiumCalculationInput(
                        label = e.label,
                        baseAmount = e.baseAmount,
                        isAnnualInput = e.isAnnualInput,
                        durationMonths = e.durationMonths,
                        feesAmount = e.feesAmount,
                        taxPercent = e.taxPercent,
                        discountPercent = e.discountPercent,
                        currencySymbol = e.currencySymbol
                    ),
                    proratedBase = e.baseAmount * (e.durationMonths / 12.0),
                    discountAmount = 0.0,
                    taxAmount = 0.0,
                    totalCost = e.totalCost,
                    monthlyEquivalent = e.monthlyEquivalent,
                    annualEquivalent = e.annualEquivalent,
                    createdAtMillis = e.createdAtMillis
                )
            }
        }

    override suspend fun savePremiumCalculation(result: PremiumCalculationResult): Long =
        calculatorDao.insertPremiumCalculation(
            PremiumCalculationEntity(
                id = result.id,
                label = result.input.label,
                baseAmount = result.input.baseAmount,
                isAnnualInput = result.input.isAnnualInput,
                durationMonths = result.input.durationMonths,
                feesAmount = result.input.feesAmount,
                taxPercent = result.input.taxPercent,
                discountPercent = result.input.discountPercent,
                totalCost = result.totalCost,
                monthlyEquivalent = result.monthlyEquivalent,
                annualEquivalent = result.annualEquivalent,
                currencySymbol = result.input.currencySymbol,
                createdAtMillis = result.createdAtMillis
            )
        )

    override suspend fun deletePremiumCalculation(id: Long) =
        calculatorDao.deletePremiumCalculation(id)

    override fun observeDeductibleHistory(): Flow<List<DeductibleCalculationResult>> =
        calculatorDao.observeDeductibleCalculations().map { items ->
            items.map { e ->
                DeductibleCalculationResult(
                    id = e.id,
                    input = DeductibleCalculationInput(
                        label = e.label,
                        repairCost = e.repairCost,
                        coverageLimit = e.coverageLimit,
                        deductibleAmount = e.deductibleAmount,
                        currencySymbol = e.currencySymbol
                    ),
                    eligibleAmount = e.eligibleAmount,
                    insurerPayment = e.insurerPayment,
                    customerPayment = e.customerPayment,
                    uncoveredAboveLimit = (e.repairCost - e.coverageLimit).coerceAtLeast(0.0),
                    createdAtMillis = e.createdAtMillis
                )
            }
        }

    override suspend fun saveDeductibleCalculation(result: DeductibleCalculationResult): Long =
        calculatorDao.insertDeductibleCalculation(
            DeductibleCalculationEntity(
                id = result.id,
                label = result.input.label,
                repairCost = result.input.repairCost,
                coverageLimit = result.input.coverageLimit,
                deductibleAmount = result.input.deductibleAmount,
                eligibleAmount = result.eligibleAmount,
                insurerPayment = result.insurerPayment,
                customerPayment = result.customerPayment,
                currencySymbol = result.input.currencySymbol,
                createdAtMillis = result.createdAtMillis
            )
        )

    override suspend fun deleteDeductibleCalculation(id: Long) =
        calculatorDao.deleteDeductibleCalculation(id)

    override fun observeBudget(): Flow<BudgetInput?> =
        calculatorDao.observeLatestBudget().map { e ->
            e?.let {
                val decryptedIncome = cryptoManager.decrypt(it.encryptedMonthlyIncome).toDoubleOrNull()
                BudgetInput(
                    monthlyIncome = decryptedIncome,
                    monthlyPremium = it.monthlyPremium,
                    monthlyFuelCost = it.monthlyFuelCost,
                    monthlyMaintenanceCost = it.monthlyMaintenanceCost,
                    monthlyParkingTollsCost = it.monthlyParkingTollsCost,
                    targetInsuranceBudget = it.targetInsuranceBudget,
                    currencySymbol = it.currencySymbol
                )
            }
        }

    override suspend fun saveBudget(input: BudgetInput): Long {
        val encryptedIncome = input.monthlyIncome?.let { cryptoManager.encrypt(it.toString()) } ?: ""
        return calculatorDao.upsertBudget(
            InsuranceBudgetEntity(
                id = 1L,
                encryptedMonthlyIncome = encryptedIncome,
                monthlyPremium = input.monthlyPremium,
                monthlyFuelCost = input.monthlyFuelCost,
                monthlyMaintenanceCost = input.monthlyMaintenanceCost,
                monthlyParkingTollsCost = input.monthlyParkingTollsCost,
                targetInsuranceBudget = input.targetInsuranceBudget,
                currencySymbol = input.currencySymbol,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }
}

@Singleton
class ClaimRepositoryImpl @Inject constructor(
    private val claimDao: ClaimDao,
    private val cryptoManager: CryptoManager
) : ClaimRepository {

    override fun observeClaims(): Flow<List<ClaimDraft>> =
        claimDao.observeClaimsWithAttachments().map { list ->
            list.map { rel ->
                val c = rel.claim
                ClaimDraft(
                    id = c.id,
                    title = c.title,
                    everyoneSafe = c.everyoneSafe,
                    emergencyServicesContacted = c.emergencyServicesContacted,
                    movedToSafeArea = c.movedToSafeArea,
                    incidentDateText = c.incidentDateText,
                    locationText = c.locationText,
                    vehiclesInvolved = c.vehiclesInvolved,
                    description = cryptoManager.decrypt(c.encryptedDescription),
                    damageSummary = c.damageSummary,
                    witnesses = c.witnesses,
                    policeReportRef = c.policeReportRef,
                    insurerContact = c.insurerContact,
                    hasPolicyCopy = c.hasPolicyCopy,
                    hasPhotos = c.hasPhotos,
                    hasPoliceReport = c.hasPoliceReport,
                    hasRepairEstimate = c.hasRepairEstimate,
                    attachmentUris = rel.attachments.map { it.uriString },
                    currentStepIndex = c.currentStepIndex,
                    status = ClaimStatus.entries.firstOrNull { it.name == c.status } ?: ClaimStatus.DRAFT,
                    updatedAtMillis = c.updatedAtMillis
                )
            }
        }

    override suspend fun getClaim(id: Long): ClaimDraft? {
        val rel = claimDao.getClaimWithAttachments(id) ?: return null
        val c = rel.claim
        return ClaimDraft(
            id = c.id,
            title = c.title,
            everyoneSafe = c.everyoneSafe,
            emergencyServicesContacted = c.emergencyServicesContacted,
            movedToSafeArea = c.movedToSafeArea,
            incidentDateText = c.incidentDateText,
            locationText = c.locationText,
            vehiclesInvolved = c.vehiclesInvolved,
            description = cryptoManager.decrypt(c.encryptedDescription),
            damageSummary = c.damageSummary,
            witnesses = c.witnesses,
            policeReportRef = c.policeReportRef,
            insurerContact = c.insurerContact,
            hasPolicyCopy = c.hasPolicyCopy,
            hasPhotos = c.hasPhotos,
            hasPoliceReport = c.hasPoliceReport,
            hasRepairEstimate = c.hasRepairEstimate,
            attachmentUris = rel.attachments.map { it.uriString },
            currentStepIndex = c.currentStepIndex,
            status = ClaimStatus.entries.firstOrNull { it.name == c.status } ?: ClaimStatus.DRAFT,
            updatedAtMillis = c.updatedAtMillis
        )
    }

    override suspend fun saveClaim(claim: ClaimDraft): Long {
        val entity = ClaimRecordEntity(
            id = claim.id,
            title = claim.title.ifBlank { "Incident Draft" },
            everyoneSafe = claim.everyoneSafe,
            emergencyServicesContacted = claim.emergencyServicesContacted,
            movedToSafeArea = claim.movedToSafeArea,
            incidentDateText = claim.incidentDateText,
            locationText = claim.locationText,
            vehiclesInvolved = claim.vehiclesInvolved,
            encryptedDescription = cryptoManager.encrypt(claim.description),
            damageSummary = claim.damageSummary,
            witnesses = claim.witnesses,
            policeReportRef = claim.policeReportRef,
            insurerContact = claim.insurerContact,
            hasPolicyCopy = claim.hasPolicyCopy,
            hasPhotos = claim.hasPhotos || claim.attachmentUris.isNotEmpty(),
            hasPoliceReport = claim.hasPoliceReport,
            hasRepairEstimate = claim.hasRepairEstimate,
            currentStepIndex = claim.currentStepIndex,
            status = claim.status.name,
            updatedAtMillis = System.currentTimeMillis()
        )
        val attachments = claim.attachmentUris.mapIndexed { idx, uri ->
            ClaimAttachmentEntity(
                claimId = claim.id,
                uriString = uri,
                displayName = "Evidence #${idx + 1}",
                mimeType = "image/*"
            )
        }
        return claimDao.saveClaimWithAttachments(entity, attachments)
    }

    override suspend fun deleteClaim(id: Long) = claimDao.deleteClaimById(id)
}

@Singleton
class DocumentRepositoryImpl @Inject constructor(
    private val documentDao: DocumentDao,
    private val cryptoManager: CryptoManager
) : DocumentRepository {

    override fun observeDocuments(): Flow<List<DocumentRecord>> =
        documentDao.observeDocuments().map { list ->
            list.map { e ->
                DocumentRecord(
                    id = e.id,
                    type = DocumentType.entries.firstOrNull { it.name == e.documentType } ?: DocumentType.OTHER,
                    title = e.title,
                    insurerName = e.insurerName,
                    policyNumber = cryptoManager.decrypt(e.encryptedPolicyNumber),
                    issueDateMillis = e.issueDateMillis,
                    expiryDateMillis = e.expiryDateMillis,
                    reminderEnabled = e.reminderEnabled,
                    reminderId = e.reminderId,
                    attachmentUri = e.attachmentUri,
                    attachmentName = e.attachmentName,
                    notes = cryptoManager.decrypt(e.encryptedNotes),
                    createdAtMillis = e.createdAtMillis
                )
            }
        }

    override suspend fun getDocument(id: Long): DocumentRecord? {
        val e = documentDao.getDocumentById(id) ?: return null
        return DocumentRecord(
            id = e.id,
            type = DocumentType.entries.firstOrNull { it.name == e.documentType } ?: DocumentType.OTHER,
            title = e.title,
            insurerName = e.insurerName,
            policyNumber = cryptoManager.decrypt(e.encryptedPolicyNumber),
            issueDateMillis = e.issueDateMillis,
            expiryDateMillis = e.expiryDateMillis,
            reminderEnabled = e.reminderEnabled,
            reminderId = e.reminderId,
            attachmentUri = e.attachmentUri,
            attachmentName = e.attachmentName,
            notes = cryptoManager.decrypt(e.encryptedNotes),
            createdAtMillis = e.createdAtMillis
        )
    }

    override suspend fun saveDocument(doc: DocumentRecord): Long =
        documentDao.insertDocument(
            InsuranceDocumentEntity(
                id = doc.id,
                documentType = doc.type.name,
                title = doc.title.trim(),
                insurerName = doc.insurerName.trim(),
                encryptedPolicyNumber = cryptoManager.encrypt(doc.policyNumber.trim()),
                issueDateMillis = doc.issueDateMillis,
                expiryDateMillis = doc.expiryDateMillis,
                reminderEnabled = doc.reminderEnabled,
                reminderId = doc.reminderId,
                attachmentUri = doc.attachmentUri,
                attachmentName = doc.attachmentName,
                encryptedNotes = cryptoManager.encrypt(doc.notes.trim()),
                createdAtMillis = doc.createdAtMillis
            )
        )

    override suspend fun deleteDocument(id: Long) = documentDao.deleteDocumentById(id)
}

@Singleton
class ReminderRepositoryImpl @Inject constructor(
    private val reminderDao: ReminderDao,
    private val reminderScheduler: ReminderScheduler
) : ReminderRepository {

    override fun observeReminders(): Flow<List<ReminderRecord>> =
        reminderDao.observeReminders().map { list -> list.map { it.toDomain() } }

    override suspend fun getActiveReminders(): List<ReminderRecord> =
        reminderDao.getActiveReminders().map { it.toDomain() }

    override suspend fun getReminder(id: Long): ReminderRecord? =
        reminderDao.getReminderById(id)?.toDomain()

    override suspend fun saveReminder(reminder: ReminderRecord): Long {
        val entity = ReminderEntity(
            id = reminder.id,
            reminderType = reminder.type.name,
            title = reminder.title.trim(),
            notes = reminder.notes.trim(),
            triggerAtMillis = reminder.triggerAtMillis,
            recurrenceIntervalDays = reminder.recurrenceIntervalDays,
            status = reminder.status.name,
            linkedDocumentId = reminder.linkedDocumentId
        )
        val savedId = reminderDao.insertReminder(entity)
        val saved = reminder.copy(id = savedId)
        if (saved.status == ReminderStatus.ACTIVE || saved.status == ReminderStatus.SNOOZED) {
            reminderScheduler.scheduleReminder(saved)
        } else {
            reminderScheduler.cancelReminder(savedId)
        }
        return savedId
    }

    override suspend fun markCompleted(id: Long) {
        val existing = reminderDao.getReminderById(id) ?: return
        reminderDao.updateReminder(existing.copy(status = ReminderStatus.COMPLETED.name))
        reminderScheduler.cancelReminder(id)
    }

    override suspend fun snoozeReminder(id: Long, newTriggerMillis: Long) {
        val existing = reminderDao.getReminderById(id) ?: return
        val updated = existing.copy(
            triggerAtMillis = newTriggerMillis,
            status = ReminderStatus.SNOOZED.name
        )
        reminderDao.updateReminder(updated)
        reminderScheduler.scheduleReminder(updated.toDomain())
    }

    override suspend fun deleteReminder(id: Long) {
        reminderScheduler.cancelReminder(id)
        reminderDao.deleteReminderById(id)
    }

    private fun ReminderEntity.toDomain(): ReminderRecord = ReminderRecord(
        id = id,
        type = ReminderType.entries.firstOrNull { it.name == reminderType } ?: ReminderType.CUSTOM,
        title = title,
        notes = notes,
        triggerAtMillis = triggerAtMillis,
        recurrenceIntervalDays = recurrenceIntervalDays,
        status = ReminderStatus.entries.firstOrNull { it.name == status } ?: ReminderStatus.ACTIVE,
        linkedDocumentId = linkedDocumentId
    )
}

@Singleton
class LearningRepositoryImpl @Inject constructor(
    private val learningDao: LearningDao
) : LearningRepository {

    override fun observeChapterProgress(): Flow<List<ChapterProgressState>> =
        learningDao.observeChapterProgress().map { list ->
            list.map {
                ChapterProgressState(
                    chapterId = it.chapterId,
                    isCompleted = it.isCompleted,
                    quizScorePercent = it.quizScorePercent,
                    lastScrollPosition = it.lastScrollPosition
                )
            }
        }

    override suspend fun saveChapterProgress(progress: ChapterProgressState) {
        learningDao.upsertChapterProgress(
            ChapterProgressEntity(
                chapterId = progress.chapterId,
                isCompleted = progress.isCompleted,
                quizScorePercent = progress.quizScorePercent,
                lastScrollPosition = progress.lastScrollPosition,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    override fun observeBookmarks(): Flow<List<ChapterBookmark>> =
        learningDao.observeBookmarks().map { list ->
            list.map {
                ChapterBookmark(
                    id = it.id,
                    chapterId = it.chapterId,
                    sectionTitle = it.sectionTitle,
                    note = it.note,
                    createdAtMillis = it.createdAtMillis
                )
            }
        }

    override suspend fun toggleBookmark(chapterId: Int, sectionTitle: String, note: String) {
        val existing = learningDao.observeBookmarks().first()
            .firstOrNull { it.chapterId == chapterId && it.sectionTitle == sectionTitle }
        if (existing != null) {
            learningDao.deleteBookmark(chapterId, sectionTitle)
        } else {
            learningDao.insertBookmark(
                BookmarkEntity(
                    chapterId = chapterId,
                    sectionTitle = sectionTitle,
                    note = note
                )
            )
        }
    }

    override fun observeGlossaryBookmarks(): Flow<Set<String>> =
        learningDao.observeGlossaryBookmarks().map { list -> list.map { it.termId }.toSet() }

    override suspend fun toggleGlossaryBookmark(termId: String) {
        val current = learningDao.observeGlossaryBookmarks().first().any { it.termId == termId }
        if (current) {
            learningDao.deleteGlossaryBookmark(termId)
        } else {
            learningDao.insertGlossaryBookmark(GlossaryBookmarkEntity(termId = termId))
        }
    }
}
