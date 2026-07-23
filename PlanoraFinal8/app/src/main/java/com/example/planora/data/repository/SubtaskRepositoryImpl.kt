package com.example.planora.data.repository

import com.example.planora.data.local.dao.SubtaskDao
import com.example.planora.data.mapper.*
import com.example.planora.domain.model.Subtask
import com.example.planora.domain.reminder.ReminderScheduler
import com.example.planora.domain.repository.SubtaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class SubtaskRepositoryImpl @Inject constructor(private val dao: SubtaskDao, private val reminders: ReminderScheduler) : SubtaskRepository {
    override fun observeSubtasks(planId: Long): Flow<List<Subtask>> = dao.observeForPlan(planId).map { list -> list.map { it.toDomain() } }
    override fun observeAllSubtasks(): Flow<List<Subtask>> = dao.observeAll().map { list -> list.map { it.toDomain() } }
    override suspend fun addSubtask(subtask: Subtask): Long { val id = dao.insert(subtask.toEntity()); reminders.scheduleSubtask(subtask.copy(id=id)); return id }
    override suspend fun updateSubtask(subtask: Subtask) { dao.update(subtask.toEntity()); reminders.scheduleSubtask(subtask) }
    override suspend fun deleteSubtask(subtask: Subtask) { dao.delete(subtask.toEntity()); reminders.cancelSubtask(subtask.id) }
    override suspend fun toggleSubtask(subtaskId: Long) { dao.toggle(subtaskId); dao.getById(subtaskId)?.toDomain()?.let(reminders::scheduleSubtask) }
}
