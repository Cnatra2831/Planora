package com.example.planora.presentation.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.planora.domain.settings.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val repository: SettingsRepository,
) : ViewModel() {
    val settings: StateFlow<AppSettings> = repository.settings
    fun setLanguage(value: AppLanguage) = viewModelScope.launch { repository.setLanguage(value) }
    fun setCalendar(value: CalendarSystem) = viewModelScope.launch { repository.setCalendarSystem(value) }
    fun setTheme(value: ThemeMode) = viewModelScope.launch { repository.setThemeMode(value) }
    fun finish() = viewModelScope.launch { repository.completeOnboarding() }
}
