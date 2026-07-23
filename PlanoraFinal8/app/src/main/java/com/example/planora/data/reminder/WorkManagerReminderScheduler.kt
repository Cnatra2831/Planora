package com.example.planora.data.reminder

import android.content.Context
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.planora.data.local.dao.PlanDao
import com.example.planora.data.local.dao.SubtaskDao
import com.example.planora.data.mapper.toDomain
import com.example.planora.domain.model.Plan
import com.example.planora.domain.model.Subtask
import com.example.planora.domain.reminder.ReminderScheduler
import com.example.planora.domain.settings.AppLanguage
import com.example.planora.domain.settings.SettingsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WorkManagerReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settingsRepository: SettingsRepository,
    private val planDao: PlanDao,
    private val subtaskDao: SubtaskDao,
) : ReminderScheduler {
    private val workManager get() = WorkManager.getInstance(context)

    override fun schedulePlan(plan: Plan) {
        schedule("plan_${plan.id}", plan.dueDateEpochMillis, plan.id.hashCode(), localized("Plan deadline", "مهلت برنامه"), plan.title)
    }

    override fun cancelPlan(planId: Long) {
        workManager.cancelUniqueWork("plan_$planId")
    }

    override fun scheduleSubtask(subtask: Subtask) {
        if (subtask.isCompleted) {
            cancelSubtask(subtask.id)
            return
        }
        schedule("subtask_${subtask.id}", subtask.dueDateEpochMillis, subtask.id.hashCode(), localized("Task reminder", "یادآوری کار"), subtask.title)
    }

    override fun cancelSubtask(subtaskId: Long) {
        workManager.cancelUniqueWork("subtask_$subtaskId")
    }

    override suspend fun rescheduleAll() {
        cancelAll()
        planDao.getAll().map { it.toDomain() }.forEach(::schedulePlan)
        subtaskDao.getAll().map { it.toDomain() }.forEach(::scheduleSubtask)
    }

    override fun cancelAll() {
        workManager.cancelAllWorkByTag(TAG)
    }

    private fun schedule(name: String, due: Long?, notificationId: Int, title: String, body: String) {
        val settings = settingsRepository.settings.value
        if (!settings.notificationsEnabled || due == null) {
            workManager.cancelUniqueWork(name)
            return
        }
        val trigger = due - TimeUnit.MINUTES.toMillis(settings.reminderAdvance.minutes)
        val delay = trigger - System.currentTimeMillis()
        if (delay <= 0) {
            workManager.cancelUniqueWork(name)
            return
        }
        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(Data.Builder().putString(ReminderWorker.KEY_TITLE, title).putString(ReminderWorker.KEY_BODY, body).putInt(ReminderWorker.KEY_NOTIFICATION_ID, notificationId).build())
            .addTag(TAG)
            .build()
        workManager.enqueueUniqueWork(name, androidx.work.ExistingWorkPolicy.REPLACE, request)
    }

    private fun localized(en: String, fa: String) = if (settingsRepository.settings.value.language == AppLanguage.PERSIAN) fa else en

    private companion object { const val TAG = "planora_reminders" }
}
