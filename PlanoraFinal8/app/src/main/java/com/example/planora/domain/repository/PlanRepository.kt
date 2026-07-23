package com.example.planora.domain.repository

import com.example.planora.domain.model.*
import kotlinx.coroutines.flow.Flow

interface PlanRepository {
    fun observePlans(): Flow<List<Plan>>
    fun observePlansByType(type: PlanType): Flow<List<Plan>>
    fun observePlanDetails(planId: Long): Flow<PlanDetails?>
    suspend fun getPlan(planId: Long): Plan?
    suspend fun createPlan(plan: Plan): Long
    suspend fun updatePlan(plan: Plan)
    suspend fun deletePlan(planId: Long)
}
