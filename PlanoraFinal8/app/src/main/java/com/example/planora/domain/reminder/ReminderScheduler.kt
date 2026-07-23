package com.example.planora.domain.reminder

import com.example.planora.domain.model.Plan
import com.example.planora.domain.model.Subtask

interface ReminderScheduler {
    fun schedulePlan(plan: Plan)
    fun cancelPlan(planId: Long)
    fun scheduleSubtask(subtask: Subtask)
    fun cancelSubtask(subtaskId: Long)
    suspend fun rescheduleAll()
    fun cancelAll()
}
