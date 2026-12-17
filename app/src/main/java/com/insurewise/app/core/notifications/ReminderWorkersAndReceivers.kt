package com.insurewise.app.core.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.insurewise.app.core.database.dao.ReminderDao
import com.insurewise.app.domain.model.ReminderRecord
import com.insurewise.app.domain.model.ReminderStatus
import com.insurewise.app.domain.model.ReminderType
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltWorker
class ReminderWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val reminderDao: ReminderDao,
    private val notificationHelper: NotificationHelper,
    private val reminderScheduler: ReminderScheduler
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val reminderId = inputData.getLong(KEY_REMINDER_ID, -1L)
        if (reminderId <= 0L) return Result.success()

        val entity = reminderDao.getReminderById(reminderId) ?: return Result.success()
        if (entity.status == ReminderStatus.COMPLETED.name) return Result.success()

        val typeLabel = ReminderType.entries
            .firstOrNull { it.name == entity.reminderType }
            ?.label ?: "Reminder"

        notificationHelper.showReminderNotification(
            reminderId = entity.id,
            title = entity.title,
            notes = entity.notes,
            typeLabel = typeLabel
        )

        val intervalDays = entity.recurrenceIntervalDays
        if (intervalDays != null && intervalDays > 0) {
            val nextTrigger = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(intervalDays.toLong())
            val updated = entity.copy(
                triggerAtMillis = nextTrigger,
                status = ReminderStatus.ACTIVE.name
            )
            reminderDao.updateReminder(updated)
            reminderScheduler.scheduleReminder(
                ReminderRecord(
                    id = updated.id,
                    type = ReminderType.entries.firstOrNull { it.name == updated.reminderType } ?: ReminderType.CUSTOM,
                    title = updated.title,
                    notes = updated.notes,
                    triggerAtMillis = updated.triggerAtMillis,
                    recurrenceIntervalDays = updated.recurrenceIntervalDays,
                    status = ReminderStatus.ACTIVE,
                    linkedDocumentId = updated.linkedDocumentId
                )
            )
        }
        return Result.success()
    }

    companion object {
        const val KEY_REMINDER_ID = "key_reminder_id"
    }
}

@HiltWorker
class RescheduleRemindersWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val reminderDao: ReminderDao,
    private val reminderScheduler: ReminderScheduler
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val active = reminderDao.getActiveReminders()
        active.forEach { e ->
            reminderScheduler.scheduleReminder(
                ReminderRecord(
                    id = e.id,
                    type = ReminderType.entries.firstOrNull { it.name == e.reminderType } ?: ReminderType.CUSTOM,
                    title = e.title,
                    notes = e.notes,
                    triggerAtMillis = e.triggerAtMillis,
                    recurrenceIntervalDays = e.recurrenceIntervalDays,
                    status = ReminderStatus.ACTIVE,
                    linkedDocumentId = e.linkedDocumentId
                )
            )
        }
        return Result.success()
    }
}

@AndroidEntryPoint
class BootCompletedReceiver : BroadcastReceiver() {
    @Inject
    lateinit var reminderScheduler: ReminderScheduler

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED || action == "android.intent.action.QUICKBOOT_POWERON") {
            reminderScheduler.enqueueBootReschedule()
        }
    }
}

@AndroidEntryPoint
class ReminderActionReceiver : BroadcastReceiver() {
    @Inject
    lateinit var reminderDao: ReminderDao

    @Inject
    lateinit var reminderScheduler: ReminderScheduler

    @Inject
    lateinit var notificationHelper: NotificationHelper

    override fun onReceive(context: Context, intent: Intent) {
        val reminderId = intent.getLongExtra(NotificationHelper.EXTRA_REMINDER_ID, -1L)
        if (reminderId <= 0L) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val existing = reminderDao.getReminderById(reminderId)
                if (existing != null) {
                    when (intent.action) {
                        NotificationHelper.ACTION_SNOOZE -> {
                            val nextTrigger = System.currentTimeMillis() + TimeUnit.HOURS.toMillis(24)
                            val updated = existing.copy(
                                triggerAtMillis = nextTrigger,
                                status = ReminderStatus.SNOOZED.name
                            )
                            reminderDao.updateReminder(updated)
                            reminderScheduler.scheduleReminder(
                                ReminderRecord(
                                    id = updated.id,
                                    type = ReminderType.entries.firstOrNull { it.name == updated.reminderType }
                                        ?: ReminderType.CUSTOM,
                                    title = updated.title,
                                    notes = updated.notes,
                                    triggerAtMillis = updated.triggerAtMillis,
                                    recurrenceIntervalDays = updated.recurrenceIntervalDays,
                                    status = ReminderStatus.SNOOZED,
                                    linkedDocumentId = updated.linkedDocumentId
                                )
                            )
                        }
                        NotificationHelper.ACTION_COMPLETE -> {
                            reminderDao.updateReminder(
                                existing.copy(status = ReminderStatus.COMPLETED.name)
                            )
                            reminderScheduler.cancelReminder(reminderId)
                        }
                    }
                }
                notificationHelper.dismissNotification(reminderId)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
