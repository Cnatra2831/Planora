package com.example.planora.domain.usecase
import com.example.planora.domain.model.Plan
import com.example.planora.domain.repository.PlanRepository
import javax.inject.Inject
class CreatePlanUseCase @Inject constructor(private val repository: PlanRepository) { suspend operator fun invoke(plan: Plan): Long = repository.createPlan(plan) }
