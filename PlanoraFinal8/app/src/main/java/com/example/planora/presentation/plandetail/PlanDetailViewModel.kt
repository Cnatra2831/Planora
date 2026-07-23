package com.example.planora.presentation.plandetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.planora.domain.model.PlanDetails
import com.example.planora.domain.model.Subtask
import com.example.planora.domain.usecase.*
import com.example.planora.presentation.UiState
import com.example.planora.presentation.UiText
import com.example.planora.R
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlanDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeDetails: ObservePlanDetailsUseCase,
    private val addSubtask: AddSubtaskUseCase,
    private val toggleSubtask: ToggleSubtaskUseCase,
    private val deletePlan: DeletePlanUseCase,
) : ViewModel() {
    val planId = checkNotNull(savedStateHandle.get<String>("planId")?.toLongOrNull())
    private val _state = MutableStateFlow<UiState<PlanDetails>>(UiState.Loading)
    val state: StateFlow<UiState<PlanDetails>> = _state.asStateFlow()
    private var deleteJob: Job? = null

    init { viewModelScope.launch { observeDetails(planId).catch { _state.value = UiState.Error(UiText(R.string.unable_load_plan)) }.collect { _state.value = it?.let { details -> UiState.Success(details) } ?: UiState.Error(UiText(R.string.plan_not_found)) } } }
    fun toggle(id: Long) { viewModelScope.launch { runCatching { toggleSubtask(id) }.onFailure { _state.value = UiState.Error(UiText(R.string.unable_update_task)) } } }
    fun addTask(title: String) { if (title.isBlank()) return; viewModelScope.launch { addSubtask(Subtask(planId = planId, title = title.trim(), position = currentTaskCount())) } }
    fun scheduleDelete(onCommitted: () -> Unit) { deleteJob?.cancel(); deleteJob = viewModelScope.launch { delay(5_000); deletePlan(planId); onCommitted() } }
    fun undoDelete() { deleteJob?.cancel(); deleteJob = null }
    fun commitDelete(onCommitted: () -> Unit) { deleteJob?.cancel(); viewModelScope.launch { deletePlan(planId); onCommitted() } }
    private fun currentTaskCount() = ((_state.value as? UiState.Success)?.data?.subtasks?.size ?: 0)
}
