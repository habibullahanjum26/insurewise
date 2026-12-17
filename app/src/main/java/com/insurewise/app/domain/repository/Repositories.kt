package com.insurewise.app.domain.repository

import com.insurewise.app.domain.model.ChapterBookmark
import com.insurewise.app.domain.model.ChapterProgressState
import com.insurewise.app.domain.model.ClaimDraft
import com.insurewise.app.domain.model.DeductibleCalculationResult
import com.insurewise.app.domain.model.DocumentRecord
import com.insurewise.app.domain.model.PolicyInput
import com.insurewise.app.domain.model.PremiumCalculationResult
import com.insurewise.app.domain.model.ReminderRecord
import com.insurewise.app.domain.model.SavedComparison
import com.insurewise.app.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface UserProfileRepository {
    fun observeUserProfile(): Flow<UserProfile>
    suspend fun getUserProfile(): UserProfile
    suspend fun saveUserProfile(profile: UserProfile)
    suspend fun wipeAllUserData()
}

interface PolicyRepository {
    fun observePolicies(): Flow<List<PolicyInput>>
    suspend fun getPolicy(policyId: Long): PolicyInput?
    suspend fun savePolicy(policy: PolicyInput): Long
    suspend fun deletePolicy(policyId: Long)
    fun observeComparisons(): Flow<List<SavedComparison>>
    suspend fun saveComparison(comparison: SavedComparison): Long
    suspend fun deleteComparison(id: Long)
}

interface CalculatorRepository {
    fun observePremiumHistory(): Flow<List<PremiumCalculationResult>>
    suspend fun savePremiumCalculation(result: PremiumCalculationResult): Long
    suspend fun deletePremiumCalculation(id: Long)

    fun observeDeductibleHistory(): Flow<List<DeductibleCalculationResult>>
    suspend fun saveDeductibleCalculation(result: DeductibleCalculationResult): Long
    suspend fun deleteDeductibleCalculation(id: Long)

    fun observeBudget(): Flow<com.insurewise.app.domain.model.BudgetInput?>
    suspend fun saveBudget(input: com.insurewise.app.domain.model.BudgetInput): Long
}

interface ClaimRepository {
    fun observeClaims(): Flow<List<ClaimDraft>>
    suspend fun getClaim(id: Long): ClaimDraft?
    suspend fun saveClaim(claim: ClaimDraft): Long
    suspend fun deleteClaim(id: Long)
}

interface DocumentRepository {
    fun observeDocuments(): Flow<List<DocumentRecord>>
    suspend fun getDocument(id: Long): DocumentRecord?
    suspend fun saveDocument(doc: DocumentRecord): Long
    suspend fun deleteDocument(id: Long)
}

interface ReminderRepository {
    fun observeReminders(): Flow<List<ReminderRecord>>
    suspend fun getActiveReminders(): List<ReminderRecord>
    suspend fun getReminder(id: Long): ReminderRecord?
    suspend fun saveReminder(reminder: ReminderRecord): Long
    suspend fun markCompleted(id: Long)
    suspend fun snoozeReminder(id: Long, newTriggerMillis: Long)
    suspend fun deleteReminder(id: Long)
}

interface LearningRepository {
    fun observeChapterProgress(): Flow<List<ChapterProgressState>>
    suspend fun saveChapterProgress(progress: ChapterProgressState)
    fun observeBookmarks(): Flow<List<ChapterBookmark>>
    suspend fun toggleBookmark(chapterId: Int, sectionTitle: String, note: String = "")
    fun observeGlossaryBookmarks(): Flow<Set<String>>
    suspend fun toggleGlossaryBookmark(termId: String)
}
