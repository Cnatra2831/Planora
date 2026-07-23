package com.example.planora.domain.repository
import com.example.planora.domain.model.*
import kotlinx.coroutines.flow.Flow
interface ProgressRepository{ fun observeGoal(planId:Long):Flow<GoalDefinition?>; fun observeGoals():Flow<List<GoalDefinition>>; fun observeLogs(planId:Long):Flow<List<ProgressLog>>; fun observeAllLogs():Flow<List<ProgressLog>>; suspend fun getGoal(planId:Long):GoalDefinition?; suspend fun saveGoal(goal:GoalDefinition); suspend fun deleteGoal(planId:Long); suspend fun log(planId:Long,epochDay:Long,target:Int,actual:Int); suspend fun deleteLog(planId:Long,epochDay:Long)}
