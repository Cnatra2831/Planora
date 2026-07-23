package com.example.planora.domain.usecase
import com.example.planora.domain.model.Subtask
import com.example.planora.domain.repository.SubtaskRepository
import javax.inject.Inject
class UpdateSubtaskUseCase @Inject constructor(private val repository: SubtaskRepository) { suspend operator fun invoke(subtask: Subtask) = repository.updateSubtask(subtask) }
