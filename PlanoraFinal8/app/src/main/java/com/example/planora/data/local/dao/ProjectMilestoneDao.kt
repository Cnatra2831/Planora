package com.example.planora.data.local.dao

import androidx.room.*
import com.example.planora.data.local.entity.ProjectMilestoneEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProjectMilestoneDao {
    @Insert(onConflict = OnConflictStrategy.ABORT) suspend fun insert(item: ProjectMilestoneEntity): Long
    @Update suspend fun update(item: ProjectMilestoneEntity)
    @Delete suspend fun delete(item: ProjectMilestoneEntity)
    @Query("SELECT * FROM project_milestones WHERE planId = :planId ORDER BY position, id") fun observeForPlan(planId: Long): Flow<List<ProjectMilestoneEntity>>
}
