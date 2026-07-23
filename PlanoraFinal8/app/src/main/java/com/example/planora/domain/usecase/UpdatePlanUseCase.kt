package com.example.planora.domain.usecase
import com.example.planora.domain.model.Plan
import com.example.planora.domain.repository.PlanRepository
import javax.inject.Inject
class UpdatePlanUseCase @Inject constructor(private val repository: PlanRepository) { suspend operator fun invoke(plan: Plan) = repository.updatePlan(plan) }
