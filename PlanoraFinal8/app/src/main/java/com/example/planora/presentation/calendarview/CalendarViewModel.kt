package com.example.planora.presentation.calendarview

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.planora.domain.model.Plan
import com.example.planora.domain.model.Subtask
import com.example.planora.domain.repository.PlanRepository
import com.example.planora.domain.repository.SubtaskRepository
import com.example.planora.domain.settings.AppSettings
import com.example.planora.domain.settings.SettingsRepository
import com.example.planora.presentation.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import java.time.LocalDate
import javax.inject.Inject

data class CalendarEntry(val plan: Plan? = null, val subtask: Subtask? = null) {
    val dueDateMillis: Long? get() = plan?.dueDateEpochMillis ?: subtask?.dueDateEpochMillis
}

data class CalendarUiData(
    val plans: List<Plan>,
    val subtasks: List<Subtask>,
    val settings: AppSettings,
    val selectedDate: LocalDate = LocalDate.now(),
)

@HiltViewModel
class CalendarViewModel @Inject constructor(
    plans: PlanRepository,
    subtasks: SubtaskRepository,
    settingsRepository: SettingsRepository,
) : ViewModel() {
    private val selectedDate = MutableStateFlow(LocalDate.now())
    val state: StateFlow<UiState<CalendarUiData>> = combine(
        plans.observePlans(), subtasks.observeAllSubtasks(), settingsRepository.settings, selectedDate,
    ) { p, s, settings, selected -> UiState.Success(CalendarUiData(p, s, settings, selected)) as UiState<CalendarUiData> }
        .catch { emit(UiState.Error(com.example.planora.presentation.UiText(com.example.planora.R.string.unable_load_calendar))) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    fun selectDate(date: LocalDate) { selectedDate.value = date }
}
