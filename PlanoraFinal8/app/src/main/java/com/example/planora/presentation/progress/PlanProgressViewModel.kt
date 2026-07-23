package com.example.planora.presentation.progress

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.planora.domain.model.GoalDefinition
import com.example.planora.domain.model.MonthStat
import com.example.planora.domain.model.PeriodStats
import com.example.planora.domain.model.Plan
import com.example.planora.domain.model.ProgressLog
import com.example.planora.domain.model.TargetPeriod
import com.example.planora.domain.repository.PlanRepository
import com.example.planora.domain.repository.ProgressRepository
import com.example.planora.domain.usecase.ProgressAnalytics
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlin.math.ceil
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PlanProgressState(
    val plan: Plan? = null,
    val goal: GoalDefinition? = null,
    val logs: List<ProgressLog> = emptyList(),
    val stats: PeriodStats? = null,
    val months: List<MonthStat> = emptyList(),
)

@HiltViewModel
class PlanProgressViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    plans: PlanRepository,
    private val repository: ProgressRepository,
    private val analytics: ProgressAnalytics,
) : ViewModel() {
    val planId: Long = checkNotNull(savedStateHandle["planId"])

    val state = combine(
        plans.observePlans(),
        repository.observeGoal(planId),
        repository.observeLogs(planId),
    ) { planItems, goal, logs ->
        val now = LocalDate.now()
        PlanProgressState(
            plan = planItems.firstOrNull { it.id == planId },
            goal = goal,
            logs = logs,
            stats = analytics.stats(logs, now.withDayOfMonth(1), now),
            months = analytics.months(logs, now.year),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PlanProgressState(),
    )

    fun saveGoal(amount: Int, unit: String, period: TargetPeriod) {
        viewModelScope.launch {
            if (amount > 0) {
                repository.saveGoal(
                    GoalDefinition(
                        planId = planId,
                        targetAmount = amount,
                        unitLabel = unit.trim(),
                        period = period,
                    ),
                )
            }
        }
    }

    fun log(day: LocalDate, actual: Int) {
        viewModelScope.launch {
            val goal = state.value.goal ?: return@launch
            val normalizedTarget = when (goal.period) {
                TargetPeriod.DAILY -> goal.targetAmount
                TargetPeriod.WEEKLY -> ceil(goal.targetAmount / 7.0).toInt()
                TargetPeriod.MONTHLY -> ceil(goal.targetAmount / day.lengthOfMonth().toDouble()).toInt()
            }
            repository.log(
                planId = planId,
                epochDay = day.toEpochDay(),
                target = normalizedTarget.coerceAtLeast(1),
                actual = actual.coerceAtLeast(0),
            )
        }
    }
}
