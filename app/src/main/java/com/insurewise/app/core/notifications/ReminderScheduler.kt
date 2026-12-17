package com.insurewise.app.core.notifications

import android.content.Context
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.insurewise.app.domain.model.ReminderRecord
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun scheduleReminder(reminder: ReminderRecord) {
        if (reminder.id <= 0L) return
        val delayMillis = (reminder.triggerAtMillis - System.currentTimeMillis()).coerceAtLeast(0L)
        val inputData = Data.Builder()
            .putLong(ReminderWorker.KEY_REMINDER_ID, reminder.id)
            .build()

        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .setInputData(inputData)
            .addTag(workTag(reminder.id))
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            uniqueName(reminder.id),
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    fun cancelReminder(reminderId: Long) {
        WorkManager.getInstance(context).cancelUniqueWork(uniqueName(reminderId))
    }

    fun enqueueBootReschedule() {
        val request = OneTimeWorkRequestBuilder<RescheduleRemindersWorker>().build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            "insurewise_boot_reschedule",
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    private fun uniqueName(id: Long) = "insurewise_reminder_$id"
    private fun workTag(id: Long) = "reminder_tag_$id"
}
