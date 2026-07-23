package com.example.planora.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.planora.domain.reminder.ReminderScheduler
import com.example.planora.domain.settings.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: SettingsRepository,
    private val reminders: ReminderScheduler,
) : ViewModel() {
    val settings: StateFlow<AppSettings> = repository.settings
    fun setLanguage(value: AppLanguage) = launch { repository.setLanguage(value); reminders.rescheduleAll() }
    fun setUsePersianDigits(value: Boolean) = launch { repository.setUsePersianDigits(value) }
    fun setCalendarSystem(value: CalendarSystem) = launch { repository.setCalendarSystem(value) }
    fun setThemeMode(value: ThemeMode) = launch { repository.setThemeMode(value) }
    fun setNotificationsEnabled(value: Boolean) = launch { repository.setNotificationsEnabled(value); if (value) reminders.rescheduleAll() else reminders.cancelAll() }
    fun setPalette(value:String)=launch{repository.setPalette(value)}
    fun setFontScale(value:Float)=launch{repository.setFontScale(value)}
    fun setHighContrast(value:Boolean)=launch{repository.setHighContrast(value)}
    fun setReminderAdvance(value: ReminderAdvance) = launch { repository.setReminderAdvance(value); reminders.rescheduleAll() }
    private fun launch(block: suspend () -> Unit) { viewModelScope.launch { block() } }
}
