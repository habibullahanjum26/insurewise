package com.insurewise.app.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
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
import com.insurewise.app.core.database.relations.ClaimWithAttachments
import com.insurewise.app.core.database.relations.PolicyWithCoverage
import kotlinx.coroutines.flow.Flow

@Dao
interface UserPreferenceDao {
    @Query("SELECT * FROM user_preferences WHERE id = 1")
    fun observePreference(): Flow<UserPreferenceEntity?>

    @Query("SELECT * FROM user_preferences WHERE id = 1")
    suspend fun getPreference(): UserPreferenceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPreference(pref: UserPreferenceEntity)

    @Query("DELETE FROM user_preferences")
    suspend fun clearAll()
}

@Dao
interface CountryProfileDao {
    @Query("SELECT * FROM country_profiles ORDER BY name ASC")
    fun observeCountries(): Flow<List<CountryProfileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(countries: List<CountryProfileEntity>)

    @Query("UPDATE country_profiles SET isUserSelected = (code = :code)")
    suspend fun markSelected(code: String)
}

@Dao
interface PolicyDao {
    @Transaction
    @Query("SELECT * FROM insurance_policies WHERE isArchived = 0 ORDER BY updatedAtMillis DESC")
    fun observePoliciesWithCoverages(): Flow<List<PolicyWithCoverage>>

    @Transaction
    @Query("SELECT * FROM insurance_policies WHERE id = :policyId")
    suspend fun getPolicyWithCoverage(policyId: Long): PolicyWithCoverage?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPolicy(policy: InsurancePolicyEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCoverages(coverages: List<PolicyCoverageEntity>)

    @Query("DELETE FROM policy_coverages WHERE policyId = :policyId")
    suspend fun deleteCoveragesForPolicy(policyId: Long)

    @Query("DELETE FROM insurance_policies WHERE id = :policyId")
    suspend fun deletePolicyById(policyId: Long)

    @Transaction
    suspend fun savePolicyWithCoverages(
        policy: InsurancePolicyEntity,
        coverages: List<PolicyCoverageEntity>
    ): Long {
        val id = insertPolicy(policy)
        deleteCoveragesForPolicy(id)
        if (coverages.isNotEmpty()) {
            insertCoverages(coverages.map { it.copy(policyId = id) })
        }
        return id
    }

    @Query("SELECT * FROM policy_comparisons ORDER BY createdAtMillis DESC")
    fun observeComparisons(): Flow<List<PolicyComparisonEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComparison(comparison: PolicyComparisonEntity): Long

    @Query("DELETE FROM policy_comparisons WHERE id = :id")
    suspend fun deleteComparisonById(id: Long)

    @Query("DELETE FROM insurance_policies")
    suspend fun clearPolicies()

    @Query("DELETE FROM policy_comparisons")
    suspend fun clearComparisons()
}

@Dao
interface CalculatorDao {
    @Query("SELECT * FROM premium_calculations ORDER BY createdAtMillis DESC LIMIT 20")
    fun observePremiumCalculations(): Flow<List<PremiumCalculationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPremiumCalculation(item: PremiumCalculationEntity): Long

    @Query("DELETE FROM premium_calculations WHERE id = :id")
    suspend fun deletePremiumCalculation(id: Long)

    @Query("SELECT * FROM deductible_calculations ORDER BY createdAtMillis DESC LIMIT 20")
    fun observeDeductibleCalculations(): Flow<List<DeductibleCalculationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeductibleCalculation(item: DeductibleCalculationEntity): Long

    @Query("DELETE FROM deductible_calculations WHERE id = :id")
    suspend fun deleteDeductibleCalculation(id: Long)

    @Query("SELECT * FROM insurance_budgets ORDER BY updatedAtMillis DESC LIMIT 1")
    fun observeLatestBudget(): Flow<InsuranceBudgetEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBudget(budget: InsuranceBudgetEntity): Long

    @Query("DELETE FROM premium_calculations")
    suspend fun clearPremiumCalculations()

    @Query("DELETE FROM deductible_calculations")
    suspend fun clearDeductibleCalculations()

    @Query("DELETE FROM insurance_budgets")
    suspend fun clearBudgets()
}

@Dao
interface ClaimDao {
    @Transaction
    @Query("SELECT * FROM claim_records ORDER BY updatedAtMillis DESC")
    fun observeClaimsWithAttachments(): Flow<List<ClaimWithAttachments>>

    @Transaction
    @Query("SELECT * FROM claim_records WHERE id = :claimId")
    suspend fun getClaimWithAttachments(claimId: Long): ClaimWithAttachments?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClaim(claim: ClaimRecordEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttachments(attachments: List<ClaimAttachmentEntity>)

    @Query("DELETE FROM claim_attachments WHERE claimId = :claimId")
    suspend fun deleteAttachmentsForClaim(claimId: Long)

    @Query("DELETE FROM claim_records WHERE id = :claimId")
    suspend fun deleteClaimById(claimId: Long)

    @Transaction
    suspend fun saveClaimWithAttachments(
        claim: ClaimRecordEntity,
        attachments: List<ClaimAttachmentEntity>
    ): Long {
        val id = insertClaim(claim)
        deleteAttachmentsForClaim(id)
        if (attachments.isNotEmpty()) {
            insertAttachments(attachments.map { it.copy(claimId = id) })
        }
        return id
    }

    @Query("DELETE FROM claim_records")
    suspend fun clearClaims()
}

@Dao
interface DocumentDao {
    @Query("SELECT * FROM insurance_documents ORDER BY createdAtMillis DESC")
    fun observeDocuments(): Flow<List<InsuranceDocumentEntity>>

    @Query("SELECT * FROM insurance_documents WHERE id = :id")
    suspend fun getDocumentById(id: Long): InsuranceDocumentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocument(doc: InsuranceDocumentEntity): Long

    @Query("DELETE FROM insurance_documents WHERE id = :id")
    suspend fun deleteDocumentById(id: Long)

    @Query("DELETE FROM insurance_documents")
    suspend fun clearDocuments()
}

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminders ORDER BY CASE WHEN status = 'ACTIVE' THEN 0 ELSE 1 END, triggerAtMillis ASC")
    fun observeReminders(): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders WHERE status = 'ACTIVE'")
    suspend fun getActiveReminders(): List<ReminderEntity>

    @Query("SELECT * FROM reminders WHERE id = :id")
    suspend fun getReminderById(id: Long): ReminderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: ReminderEntity): Long

    @Update
    suspend fun updateReminder(reminder: ReminderEntity)

    @Query("DELETE FROM reminders WHERE id = :id")
    suspend fun deleteReminderById(id: Long)

    @Query("DELETE FROM reminders")
    suspend fun clearReminders()
}

@Dao
interface LearningDao {
    @Query("SELECT * FROM chapter_progress ORDER BY chapterId ASC")
    fun observeChapterProgress(): Flow<List<ChapterProgressEntity>>

    @Query("SELECT * FROM chapter_progress WHERE chapterId = :chapterId")
    suspend fun getChapterProgress(chapterId: Int): ChapterProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChapterProgress(progress: ChapterProgressEntity)

    @Query("SELECT * FROM bookmarks ORDER BY createdAtMillis DESC")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity): Long

    @Query("DELETE FROM bookmarks WHERE chapterId = :chapterId AND sectionTitle = :sectionTitle")
    suspend fun deleteBookmark(chapterId: Int, sectionTitle: String)

    @Query("DELETE FROM bookmarks WHERE id = :id")
    suspend fun deleteBookmarkById(id: Long)

    @Query("SELECT * FROM glossary_bookmarks ORDER BY createdAtMillis DESC")
    fun observeGlossaryBookmarks(): Flow<List<GlossaryBookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGlossaryBookmark(bookmark: GlossaryBookmarkEntity)

    @Query("DELETE FROM glossary_bookmarks WHERE termId = :termId")
    suspend fun deleteGlossaryBookmark(termId: String)

    @Query("DELETE FROM chapter_progress")
    suspend fun clearChapterProgress()

    @Query("DELETE FROM bookmarks")
    suspend fun clearBookmarks()

    @Query("DELETE FROM glossary_bookmarks")
    suspend fun clearGlossaryBookmarks()
}
