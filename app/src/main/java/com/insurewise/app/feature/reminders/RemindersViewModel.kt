package com.insurewise.app.feature.reminders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.insurewise.app.core.notifications.NotificationHelper
import com.insurewise.app.domain.model.ReminderRecord
import com.insurewise.app.domain.repository.ReminderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

data class RemindersUiState(
    val reminders: List<ReminderRecord> = emptyList(),
    val hasNotificationPermission: Boolean = true,
    val statusMessage: String? = null
)

@HiltViewModel
class RemindersViewModel @Inject constructor(
    private val reminderRepository: ReminderRepository,
    private val notificationHelper: NotificationHelper
) : ViewModel() {

    private val permissionState = MutableStateFlow(notificationHelper.hasNotificationPermission())
    private val statusMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<RemindersUiState> = combine(
        reminderRepository.observeReminders(),
        permissionState,
        statusMessage
    ) { reminders, hasPermission, msg ->
        RemindersUiState(
            reminders = reminders,
            hasNotificationPermission = hasPermission,
            statusMessage = msg
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = RemindersUiState()
    )

    fun refreshPermissionState() {
        permissionState.value = notificationHelper.hasNotificationPermission()
    }

    fun saveReminder(reminder: ReminderRecord, onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            if (reminder.title.isBlank()) {
                statusMessage.value = "Reminder title is required."
                return@launch
            }
            reminderRepository.saveReminder(reminder)
            statusMessage.value = "Reminder scheduled."
            onSaved()
        }
    }

    fun snoozeOneDay(reminder: ReminderRecord) {
        viewModelScope.launch {
            val next = maxOf(System.currentTimeMillis(), reminder.triggerAtMillis) + TimeUnit.HOURS.toMillis(24)
            reminderRepository.snoozeReminder(reminder.id, next)
            statusMessage.value = "Snoozed for 24 hours."
        }
    }

    fun markCompleted(id: Long) {
        viewModelScope.launch {
            reminderRepository.markCompleted(id)
            statusMessage.value = "Reminder marked completed."
        }
    }

    fun deleteReminder(id: Long) {
        viewModelScope.launch {
            reminderRepository.deleteReminder(id)
            statusMessage.value = "Reminder deleted."
        }
    }

    fun clearStatusMessage() {
        statusMessage.value = null
    }
}
