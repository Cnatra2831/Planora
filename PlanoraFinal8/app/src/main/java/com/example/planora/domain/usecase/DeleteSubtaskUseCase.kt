package com.example.planora.domain.usecase
import com.example.planora.domain.model.Subtask
import com.example.planora.domain.repository.SubtaskRepository
import javax.inject.Inject
class DeleteSubtaskUseCase @Inject constructor(private val repository: SubtaskRepository) { suspend operator fun invoke(subtask: Subtask) = repository.deleteSubtask(subtask) }
