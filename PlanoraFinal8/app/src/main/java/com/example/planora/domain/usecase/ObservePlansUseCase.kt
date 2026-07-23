package com.example.planora.domain.usecase
import com.example.planora.domain.model.PlanType
import com.example.planora.domain.repository.PlanRepository
import javax.inject.Inject
class ObservePlansUseCase @Inject constructor(private val repository: PlanRepository) { operator fun invoke(type: PlanType? = null) = type?.let(repository::observePlansByType) ?: repository.observePlans() }
