package com.example.planora.presentation.planform

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.planora.domain.model.*
import com.example.planora.domain.usecase.CreatePlanUseCase
import com.example.planora.domain.usecase.GetPlanUseCase
import com.example.planora.domain.usecase.UpdatePlanUseCase
import com.example.planora.presentation.UiState
import com.example.planora.presentation.UiText
import com.example.planora.R
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PlanFormData(
    val id: Long = 0,
    val type: PlanType = PlanType.PERSONAL,
    val title: String = "",
    val description: String = "",
    val tags: String = "",
    val startDate: Long? = null,
    val dueDate: Long? = null,
    val priority: Priority = Priority.MEDIUM,
    val progress: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val titleError: UiText? = null,
    val dateError: UiText? = null,
    val saving: Boolean = false,
)

@HiltViewModel
class PlanFormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getPlan: GetPlanUseCase,
    private val createPlan: CreatePlanUseCase,
    private val updatePlan: UpdatePlanUseCase,
) : ViewModel() {
    private val planId: Long? = savedStateHandle.get<String>("planId")?.toLongOrNull()
    private val _state = MutableStateFlow<UiState<PlanFormData>>(if (planId == null) UiState.Success(PlanFormData()) else UiState.Loading)
    val state: StateFlow<UiState<PlanFormData>> = _state.asStateFlow()
    private val _saved = MutableSharedFlow<Long>()
    val saved = _saved.asSharedFlow()

    init {
        if (planId != null) viewModelScope.launch {
            runCatching { getPlan(planId) }.onSuccess { plan ->
                _state.value = plan?.let { UiState.Success(it.toForm()) } ?: UiState.Error(UiText(R.string.plan_not_found))
            }.onFailure { _state.value = UiState.Error(UiText(R.string.unable_load_plan)) }
        }
    }

    fun update(transform: (PlanFormData) -> PlanFormData) {
        val current = (_state.value as? UiState.Success)?.data ?: return
        _state.value = UiState.Success(transform(current).copy(titleError = null, dateError = null))
    }

    fun save() {
        val form = (_state.value as? UiState.Success)?.data ?: return
        val titleError = if (form.title.isBlank()) UiText(R.string.title_required) else null
        val dateError = if (form.startDate != null && form.dueDate != null && form.dueDate < form.startDate) UiText(R.string.end_before_start) else null
        if (titleError != null || dateError != null) {
            _state.value = UiState.Success(form.copy(titleError = titleError, dateError = dateError)); return
        }
        _state.value = UiState.Success(form.copy(saving = true))
        viewModelScope.launch {
            runCatching {
                val now = System.currentTimeMillis()
                val plan = Plan(form.id, form.type, form.title.trim(), form.description.trim(), form.tags.trim(), form.startDate, form.dueDate, form.priority, form.progress, false, form.createdAt, now)
                if (form.id == 0L) createPlan(plan) else { updatePlan(plan); form.id }
            }.onSuccess { _saved.emit(it) }
                .onFailure { _state.value = UiState.Error(UiText(R.string.unable_save_plan)) }
        }
    }

    private fun Plan.toForm() = PlanFormData(id, type, title, description, tags, startDateEpochMillis, dueDateEpochMillis, priority, progress, createdAtEpochMillis)
}
