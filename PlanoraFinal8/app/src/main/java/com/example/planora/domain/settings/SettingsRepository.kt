package com.example.planora.domain.settings

import kotlinx.coroutines.flow.StateFlow

interface SettingsRepository {
    val settings: StateFlow<AppSettings>
    suspend fun setLanguage(language: AppLanguage)
    suspend fun setUsePersianDigits(enabled: Boolean)
    suspend fun setCalendarSystem(calendarSystem: CalendarSystem)
    suspend fun setThemeMode(themeMode: ThemeMode)
    suspend fun completeOnboarding()
    suspend fun setNotificationsEnabled(enabled: Boolean)
    suspend fun setReminderAdvance(advance: ReminderAdvance)
    suspend fun setPalette(value:String)
    suspend fun setFontScale(value:Float)
    suspend fun setHighContrast(value:Boolean)
}
