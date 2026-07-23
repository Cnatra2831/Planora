package com.example.planora.domain.usecase
import com.example.planora.domain.repository.PlanRepository
import javax.inject.Inject
class DeletePlanUseCase @Inject constructor(private val repository: PlanRepository) { suspend operator fun invoke(planId: Long) = repository.deletePlan(planId) }
