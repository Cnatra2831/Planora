package com.example.planora.presentation.insights

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.planora.R
import com.example.planora.domain.model.DayProgress
import com.example.planora.domain.model.PlanInsight
import com.example.planora.domain.repository.PlanRepository
import com.example.planora.domain.repository.ProgressRepository
import com.example.planora.domain.usecase.ProgressAnalytics
import com.example.planora.presentation.UiState
import com.example.planora.presentation.UiText
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class InsightsViewModel @Inject constructor(
    plans: PlanRepository,
    progress: ProgressRepository,
    private val analytics: ProgressAnalytics,
) : ViewModel() {
    private val period = MutableStateFlow(InsightPeriod.MONTH)
    val selectedPeriod: StateFlow<InsightPeriod> = period.asStateFlow()

    val state: StateFlow<UiState<List<PlanInsight>>> = combine(
        plans.observePlans(),
        progress.observeGoals(),
        progress.observeAllLogs(),
        period,
    ) { planItems, goals, allLogs, selectedPeriod ->
        val now = LocalDate.now()
        val start = when (selectedPeriod) {
            InsightPeriod.WEEK -> now.minusDays(6)
            InsightPeriod.MONTH -> now.withDayOfMonth(1)
            InsightPeriod.TWO_MONTHS -> now.minusMonths(1).withDayOfMonth(1)
            InsightPeriod.THREE_MONTHS -> now.minusMonths(2).withDayOfMonth(1)
            InsightPeriod.YEAR -> now.withDayOfYear(1)
        }

        planItems.filterNot { it.isArchived }.map { plan ->
            val logs = allLogs.filter { it.planId == plan.id }
            val dayCount = ChronoUnit.DAYS.between(start, now).toInt()
            val days = (0..dayCount).map { offset ->
                val day = start.plusDays(offset.toLong())
                logs.firstOrNull { it.dateEpochDay == day.toEpochDay() }?.let { log ->
                    DayProgress(log.dateEpochDay, log.targetSnapshot, log.actualDone)
                } ?: DayProgress(day.toEpochDay(), 0, 0)
            }
            PlanInsight(
                plan = plan,
                goal = goals.firstOrNull { it.planId == plan.id },
                stats = analytics.stats(logs, start, now),
                days = days,
                months = analytics.months(logs, now.year),
            )
        }
    }.map<List<PlanInsight>, UiState<List<PlanInsight>>> { UiState.Success(it) }
        .catch { throwable ->
            emit(UiState.Error(UiText(R.string.unable_load_insights)))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UiState.Loading,
        )

    fun setPeriod(value: InsightPeriod) {
        period.value = value
    }
}
