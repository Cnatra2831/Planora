package com.example.planora.data.repository
import com.example.planora.data.local.dao.ProgressDao
import com.example.planora.data.local.entity.*
import com.example.planora.domain.model.*
import com.example.planora.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.*
import javax.inject.Inject
class ProgressRepositoryImpl @Inject constructor(private val dao:ProgressDao):ProgressRepository{
 private fun GoalDefinitionEntity.d()=GoalDefinition(id,planId,targetAmount,unitLabel,period,createdAtEpochMillis,updatedAtEpochMillis)
 private fun ProgressLogEntity.d()=ProgressLog(id,planId,dateEpochDay,targetSnapshot,actualDone,updatedAtEpochMillis)
 override fun observeGoal(planId:Long)=dao.observeGoal(planId).map{it?.d()}; override fun observeGoals()=dao.observeGoals().map{it.map{e->e.d()}}; override fun observeLogs(planId:Long)=dao.observeLogs(planId).map{it.map{e->e.d()}}; override fun observeAllLogs()=dao.observeAllLogs().map{it.map{e->e.d()}}; override suspend fun getGoal(planId:Long)=dao.getGoal(planId)?.d()
 override suspend fun saveGoal(goal:GoalDefinition){dao.upsertGoal(GoalDefinitionEntity(goal.id,goal.planId,goal.targetAmount,goal.unitLabel,goal.period,goal.createdAtEpochMillis,System.currentTimeMillis()))}; override suspend fun deleteGoal(planId:Long)=dao.deleteGoal(planId)
 override suspend fun log(planId:Long,epochDay:Long,target:Int,actual:Int){dao.upsertLog(ProgressLogEntity(planId=planId,dateEpochDay=epochDay,targetSnapshot=target,actualDone=actual.coerceAtLeast(0),updatedAtEpochMillis=System.currentTimeMillis()))}; override suspend fun deleteLog(planId:Long,epochDay:Long)=dao.deleteLog(planId,epochDay) }
