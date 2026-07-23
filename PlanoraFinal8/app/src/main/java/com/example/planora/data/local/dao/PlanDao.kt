package com.example.planora.data.local.dao

import androidx.room.*
import com.example.planora.data.local.entity.PlanEntity
import com.example.planora.data.local.entity.PlanWithDetailsEntity
import com.example.planora.domain.model.PlanType
import kotlinx.coroutines.flow.Flow

@Dao
interface PlanDao {
    @Insert(onConflict = OnConflictStrategy.ABORT) suspend fun insert(plan: PlanEntity): Long
    @Update suspend fun update(plan: PlanEntity)
    @Delete suspend fun delete(plan: PlanEntity)
    @Query("DELETE FROM plans WHERE id = :planId") suspend fun deleteById(planId: Long)
    @Query("SELECT * FROM plans WHERE id = :planId LIMIT 1") suspend fun getById(planId: Long): PlanEntity?
    @Query("SELECT * FROM plans WHERE isArchived = 0") suspend fun getAll(): List<PlanEntity>
    @Query("SELECT * FROM plans ORDER BY updatedAtEpochMillis DESC") suspend fun getAllIncludingArchived(): List<PlanEntity>
    @Query("SELECT * FROM plans WHERE isArchived = 1 ORDER BY archivedAtEpochMillis DESC") fun observeArchived(): Flow<List<PlanEntity>>
    @Query("SELECT * FROM plans WHERE parentPlanId = :parentId AND isArchived = 0 ORDER BY updatedAtEpochMillis DESC") fun observeChildren(parentId: Long): Flow<List<PlanEntity>>
    @Query("UPDATE plans SET isArchived=:archived, archivedAtEpochMillis=:archivedAt, updatedAtEpochMillis=:archivedAt WHERE id=:planId") suspend fun setArchived(planId:Long, archived:Boolean, archivedAt:Long?)
    @Query("SELECT * FROM plans WHERE isArchived = 0 ORDER BY updatedAtEpochMillis DESC") fun observeAll(): Flow<List<PlanEntity>>
    @Query("SELECT * FROM plans WHERE type = :type AND isArchived = 0 ORDER BY updatedAtEpochMillis DESC") fun observeByType(type: PlanType): Flow<List<PlanEntity>>
    @Transaction @Query("SELECT * FROM plans WHERE id = :planId LIMIT 1") fun observeDetails(planId: Long): Flow<PlanWithDetailsEntity?>
}
