package com.example.planora.domain.usecase
import com.example.planora.domain.repository.SubtaskRepository
import javax.inject.Inject
class ToggleSubtaskUseCase @Inject constructor(private val repository: SubtaskRepository) { suspend operator fun invoke(subtaskId: Long) = repository.toggleSubtask(subtaskId) }
