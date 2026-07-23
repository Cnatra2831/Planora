package com.example.planora.data.local.dao

import androidx.room.*
import com.example.planora.data.local.entity.SubtaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SubtaskDao {
    @Insert(onConflict = OnConflictStrategy.ABORT) suspend fun insert(subtask: SubtaskEntity): Long
    @Update suspend fun update(subtask: SubtaskEntity)
    @Delete suspend fun delete(subtask: SubtaskEntity)
    @Query("SELECT * FROM subtasks WHERE id = :id LIMIT 1") suspend fun getById(id: Long): SubtaskEntity?
    @Query("SELECT * FROM subtasks WHERE planId = :planId ORDER BY position, id") fun observeForPlan(planId: Long): Flow<List<SubtaskEntity>>
    @Query("SELECT * FROM subtasks ORDER BY dueDateEpochMillis, position") fun observeAll(): Flow<List<SubtaskEntity>>
    @Query("SELECT * FROM subtasks") suspend fun getAll(): List<SubtaskEntity>
    @Query("UPDATE subtasks SET isCompleted = CASE WHEN isCompleted = 1 THEN 0 ELSE 1 END WHERE id = :id") suspend fun toggle(id: Long)
}
