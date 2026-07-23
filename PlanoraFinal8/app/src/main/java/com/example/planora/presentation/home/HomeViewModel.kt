package com.example.planora.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.planora.domain.model.Plan
import com.example.planora.domain.model.PlanDetails
import com.example.planora.domain.usecase.ObservePlanDetailsUseCase
import com.example.planora.domain.usecase.ObservePlansUseCase
import com.example.planora.presentation.UiState
import com.example.planora.presentation.UiText
import com.example.planora.R
import com.example.planora.util.toLocalDate
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class TodayTask(val planId: Long, val planTitle: String, val subtaskId: Long, val title: String, val completed: Boolean)
data class HomeData(val activePlans: List<Plan>, val upcoming: List<Plan>, val todayTasks: List<TodayTask>)

@HiltViewModel
class HomeViewModel @Inject constructor(
    observePlans: ObservePlansUseCase,
    private val observeDetails: ObservePlanDetailsUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow<UiState<HomeData>>(UiState.Loading)
    val state: StateFlow<UiState<HomeData>> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            observePlans().flatMapLatest { plans ->
                if (plans.isEmpty()) flowOf(HomeData(emptyList(), emptyList(), emptyList()))
                else combine(plans.map { plan -> observeDetails(plan.id).map { plan to it } }) { pairs -> buildHomeData(pairs.toList()) }
            }.catch { _state.value = UiState.Error(UiText(R.string.unable_load_dashboard)) }
                .collect { _state.value = UiState.Success(it) }
        }
    }

    private fun buildHomeData(pairs: List<Pair<Plan, PlanDetails?>>): HomeData {
        val today = LocalDate.now()
        val plans = pairs.map { it.first }
        val upcoming = plans.filter { it.dueDateEpochMillis?.toLocalDate()?.let { date -> !date.isBefore(today) } == true }
            .sortedBy { it.dueDateEpochMillis }.take(5)
        val tasks = pairs.flatMap { (plan, details) ->
            details?.subtasks.orEmpty().filter { it.dueDateEpochMillis?.toLocalDate() == today }
                .map { TodayTask(plan.id, plan.title, it.id, it.title, it.isCompleted) }
        }
        return HomeData(plans.filter { it.progress < 100 }.take(5), upcoming, tasks)
    }
}
