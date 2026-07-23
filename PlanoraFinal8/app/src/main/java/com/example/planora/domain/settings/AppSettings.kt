package com.example.planora.domain.settings

data class AppSettings(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val usePersianDigits: Boolean = true,
    val calendarSystem: CalendarSystem = CalendarSystem.GREGORIAN,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val onboardingCompleted: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val reminderAdvance: ReminderAdvance = ReminderAdvance.ONE_DAY,
    val palette: String = "INDIGO",
    val fontScale: Float = 1f,
    val highContrast: Boolean = false,
)
