package com.example.planora.presentation.plans

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.planora.domain.model.*
import com.example.planora.domain.usecase.DeletePlanUseCase
import com.example.planora.domain.usecase.ObservePlansUseCase
import com.example.planora.presentation.UiState
import com.example.planora.presentation.UiText
import com.example.planora.R
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class PlanStatusFilter { ALL, ACTIVE, COMPLETED }
enum class PlanSort { UPDATED, DUE_DATE, TITLE, PRIORITY }
data class PlanFilters(val type: PlanType? = null, val status: PlanStatusFilter = PlanStatusFilter.ALL, val priority: Priority? = null, val sort: PlanSort = PlanSort.UPDATED)
data class PlanListData(val plans: List<Plan>, val filters: PlanFilters = PlanFilters())

@HiltViewModel
class PlanListViewModel @Inject constructor(observePlans: ObservePlansUseCase, private val deletePlan: DeletePlanUseCase) : ViewModel() {
    private val filters = MutableStateFlow(PlanFilters())
    private val _state = MutableStateFlow<UiState<PlanListData>>(UiState.Loading)
    val state: StateFlow<UiState<PlanListData>> = _state.asStateFlow()
    private var deleteJob: Job? = null
    private var pendingDelete: Plan? = null

    init {
        viewModelScope.launch {
            combine(observePlans(), filters) { plans, f -> PlanListData(applyFilters(plans, f), f) }
                .catch { _state.value = UiState.Error(UiText(R.string.unable_load_plans)) }
                .collect { _state.value = UiState.Success(it) }
        }
    }

    fun setType(value: PlanType?) { filters.update { it.copy(type = value) } }
    fun setStatus(value: PlanStatusFilter) { filters.update { it.copy(status = value) } }
    fun setPriority(value: Priority?) { filters.update { it.copy(priority = value) } }
    fun setSort(value: PlanSort) { filters.update { it.copy(sort = value) } }

    fun scheduleDelete(plan: Plan) {
        deleteJob?.cancel(); pendingDelete = plan
        deleteJob = viewModelScope.launch { delay(5_000); deletePlan(plan.id); pendingDelete = null }
    }
    fun undoDelete() { deleteJob?.cancel(); deleteJob = null; pendingDelete = null }
    fun commitPendingDelete() { val plan = pendingDelete ?: return; deleteJob?.cancel(); viewModelScope.launch { deletePlan(plan.id) }; pendingDelete = null }

    private fun applyFilters(plans: List<Plan>, f: PlanFilters): List<Plan> {
        val filtered = plans.filter { plan ->
            (f.type == null || plan.type == f.type) &&
                (f.priority == null || plan.priority == f.priority) &&
                when (f.status) { PlanStatusFilter.ALL -> true; PlanStatusFilter.ACTIVE -> plan.progress < 100; PlanStatusFilter.COMPLETED -> plan.progress >= 100 }
        }
        return when (f.sort) {
            PlanSort.UPDATED -> filtered.sortedByDescending { it.updatedAtEpochMillis }
            PlanSort.DUE_DATE -> filtered.sortedBy { it.dueDateEpochMillis ?: Long.MAX_VALUE }
            PlanSort.TITLE -> filtered.sortedBy { it.title.lowercase() }
            PlanSort.PRIORITY -> filtered.sortedByDescending { it.priority.ordinal }
        }
    }
}
