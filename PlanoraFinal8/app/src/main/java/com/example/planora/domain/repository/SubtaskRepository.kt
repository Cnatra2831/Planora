package com.example.planora.domain.repository

import com.example.planora.domain.model.Subtask
import kotlinx.coroutines.flow.Flow

interface SubtaskRepository {
    fun observeSubtasks(planId: Long): Flow<List<Subtask>>
    fun observeAllSubtasks(): Flow<List<Subtask>>
    suspend fun addSubtask(subtask: Subtask): Long
    suspend fun updateSubtask(subtask: Subtask)
    suspend fun deleteSubtask(subtask: Subtask)
    suspend fun toggleSubtask(subtaskId: Long)
}
