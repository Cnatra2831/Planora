package com.example.planora.data.repository

import com.example.planora.data.local.dao.PlanDao
import com.example.planora.data.mapper.*
import com.example.planora.domain.model.*
import com.example.planora.domain.reminder.ReminderScheduler
import com.example.planora.domain.repository.PlanRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class PlanRepositoryImpl @Inject constructor(private val dao: PlanDao, private val reminders: ReminderScheduler) : PlanRepository {
    override fun observePlans(): Flow<List<Plan>> = dao.observeAll().map { list -> list.map { it.toDomain() } }
    override fun observePlansByType(type: PlanType): Flow<List<Plan>> = dao.observeByType(type).map { list -> list.map { it.toDomain() } }
    override fun observePlanDetails(planId: Long): Flow<PlanDetails?> = dao.observeDetails(planId).map { it?.toDomain() }
    override suspend fun getPlan(planId: Long): Plan? = dao.getById(planId)?.toDomain()
    override suspend fun createPlan(plan: Plan): Long {
        val id = dao.insert(plan.toEntity())
        reminders.schedulePlan(plan.copy(id = id))
        return id
    }
    override suspend fun updatePlan(plan: Plan) {
        val updated = plan.copy(updatedAtEpochMillis = System.currentTimeMillis())
        dao.update(updated.toEntity()); reminders.schedulePlan(updated)
    }
    override suspend fun deletePlan(planId: Long) { dao.deleteById(planId); reminders.cancelPlan(planId) }
}
