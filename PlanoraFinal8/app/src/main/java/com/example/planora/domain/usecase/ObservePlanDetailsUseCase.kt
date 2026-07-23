package com.example.planora.domain.usecase
import com.example.planora.domain.repository.PlanRepository
import javax.inject.Inject
class ObservePlanDetailsUseCase @Inject constructor(private val repository: PlanRepository) { operator fun invoke(planId: Long) = repository.observePlanDetails(planId) }
