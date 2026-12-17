package com.insurewise.app.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.insurewise.app.core.common.CountryConfig
import com.insurewise.app.core.common.CountryConfigs
import com.insurewise.app.core.datastore.AppPreferencesDataStore
import com.insurewise.app.data.book.BookContentCatalog
import com.insurewise.app.domain.model.BookChapter
import com.insurewise.app.domain.model.PolicyInput
import com.insurewise.app.domain.model.ReminderRecord
import com.insurewise.app.domain.model.ReminderStatus
import com.insurewise.app.domain.model.UserProfile
import com.insurewise.app.domain.repository.LearningRepository
import com.insurewise.app.domain.repository.PolicyRepository
import com.insurewise.app.domain.repository.ReminderRepository
import com.insurewise.app.domain.repository.UserProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class HomeUiState(
    val userProfile: UserProfile = UserProfile(),
    val countryConfig: CountryConfig = CountryConfigs.byCode("US"),
    val completedChaptersCount: Int = 0,
    val totalChaptersCount: Int = BookContentCatalog.chapters.size,
    val continueChapter: BookChapter = BookContentCatalog.chapters.first(),
    val nextReminder: ReminderRecord? = null,
    val recentPolicies: List<PolicyInput> = emptyList(),
    val dailyTip: String = BookContentCatalog.tipForToday(),
    val isNewUser: Boolean = true
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    userProfileRepository: UserProfileRepository,
    learningRepository: LearningRepository,
    reminderRepository: ReminderRepository,
    policyRepository: PolicyRepository,
    preferencesDataStore: AppPreferencesDataStore
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        userProfileRepository.observeUserProfile(),
        learningRepository.observeChapterProgress(),
        reminderRepository.observeReminders(),
        policyRepository.observePolicies(),
        preferencesDataStore.settingsFlow
    ) { profile, progressList, reminders, policies, settings ->
        val completedCount = progressList.count { it.isCompleted }
        val continueChapter = BookContentCatalog.chapterById(settings.lastReadChapterId)
        val nextReminder = reminders
            .filter { it.status != ReminderStatus.COMPLETED }
            .minByOrNull { it.triggerAtMillis }

        HomeUiState(
            userProfile = profile,
            countryConfig = CountryConfigs.byCode(profile.selectedCountryCode),
            completedChaptersCount = completedCount,
            totalChaptersCount = BookContentCatalog.chapters.size,
            continueChapter = continueChapter,
            nextReminder = nextReminder,
            recentPolicies = policies.take(3),
            dailyTip = BookContentCatalog.tipForToday(),
            isNewUser = completedCount == 0 && policies.isEmpty() && reminders.isEmpty()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState()
    )
}
