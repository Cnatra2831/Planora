package com.example.planora.data.local.dao

import androidx.room.*
import com.example.planora.data.local.entity.*
import kotlinx.coroutines.flow.Flow

@Dao interface ProgressDao {
 @Query("SELECT * FROM goal_definitions WHERE planId=:planId") fun observeGoal(planId:Long):Flow<GoalDefinitionEntity?>
 @Query("SELECT * FROM goal_definitions") fun observeGoals():Flow<List<GoalDefinitionEntity>>
 @Query("SELECT * FROM goal_definitions WHERE planId=:planId") suspend fun getGoal(planId:Long):GoalDefinitionEntity?
 @Upsert suspend fun upsertGoal(goal:GoalDefinitionEntity):Long
 @Query("DELETE FROM goal_definitions WHERE planId=:planId") suspend fun deleteGoal(planId:Long)
 @Query("SELECT * FROM progress_logs WHERE planId=:planId ORDER BY dateEpochDay") fun observeLogs(planId:Long):Flow<List<ProgressLogEntity>>
 @Query("SELECT * FROM progress_logs ORDER BY dateEpochDay") fun observeAllLogs():Flow<List<ProgressLogEntity>>
 @Query("SELECT * FROM progress_logs WHERE planId=:planId AND dateEpochDay BETWEEN :start AND :end ORDER BY dateEpochDay") suspend fun getLogs(planId:Long,start:Long,end:Long):List<ProgressLogEntity>
 @Upsert suspend fun upsertLog(log:ProgressLogEntity):Long
 @Query("DELETE FROM progress_logs WHERE planId=:planId AND dateEpochDay=:day") suspend fun deleteLog(planId:Long,day:Long)
}
