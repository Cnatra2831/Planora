package com.example.planora.data.settings

import android.content.Context
import com.example.planora.domain.settings.AppLanguage
import com.example.planora.domain.settings.AppSettings
import com.example.planora.domain.settings.CalendarSystem
import com.example.planora.domain.settings.SettingsRepository
import com.example.planora.domain.settings.ReminderAdvance
import com.example.planora.domain.settings.ThemeMode
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    @ApplicationContext context: Context,
) : SettingsRepository {
    private val preferences = context.getSharedPreferences("planora_settings", Context.MODE_PRIVATE)
    private val _settings = MutableStateFlow(
        AppSettings(
            language = runCatching {
                AppLanguage.valueOf(preferences.getString(KEY_LANGUAGE, AppLanguage.ENGLISH.name).orEmpty())
            }.getOrDefault(AppLanguage.ENGLISH),
            usePersianDigits = preferences.getBoolean(KEY_PERSIAN_DIGITS, true),
            calendarSystem = runCatching {
                CalendarSystem.valueOf(preferences.getString(KEY_CALENDAR_SYSTEM, CalendarSystem.GREGORIAN.name).orEmpty())
            }.getOrDefault(CalendarSystem.GREGORIAN),
            themeMode = runCatching { ThemeMode.valueOf(preferences.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.name).orEmpty()) }.getOrDefault(ThemeMode.SYSTEM),
            onboardingCompleted = preferences.getBoolean(KEY_ONBOARDING_COMPLETED, false),
            notificationsEnabled = preferences.getBoolean(KEY_NOTIFICATIONS_ENABLED, true),
            palette = preferences.getString(KEY_PALETTE, "INDIGO") ?: "INDIGO",
            fontScale = preferences.getFloat(KEY_FONT_SCALE, 1f),
            highContrast = preferences.getBoolean(KEY_HIGH_CONTRAST, false),
            reminderAdvance = runCatching {
                ReminderAdvance.valueOf(preferences.getString(KEY_REMINDER_ADVANCE, ReminderAdvance.ONE_DAY.name).orEmpty())
            }.getOrDefault(ReminderAdvance.ONE_DAY),
        ),
    )

    override val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    override suspend fun setLanguage(language: AppLanguage) {
        preferences.edit().putString(KEY_LANGUAGE, language.name).apply()
        _settings.value = _settings.value.copy(language = language)
    }

    override suspend fun setUsePersianDigits(enabled: Boolean) {
        preferences.edit().putBoolean(KEY_PERSIAN_DIGITS, enabled).apply()
        _settings.value = _settings.value.copy(usePersianDigits = enabled)
    }

    override suspend fun setCalendarSystem(calendarSystem: CalendarSystem) {
        preferences.edit().putString(KEY_CALENDAR_SYSTEM, calendarSystem.name).apply()
        _settings.value = _settings.value.copy(calendarSystem = calendarSystem)
    }

    override suspend fun setThemeMode(themeMode: ThemeMode) {
        preferences.edit().putString(KEY_THEME_MODE, themeMode.name).apply()
        _settings.value = _settings.value.copy(themeMode = themeMode)
    }

    override suspend fun completeOnboarding() {
        preferences.edit().putBoolean(KEY_ONBOARDING_COMPLETED, true).apply()
        _settings.value = _settings.value.copy(onboardingCompleted = true)
    }

    override suspend fun setNotificationsEnabled(enabled: Boolean) {
        preferences.edit().putBoolean(KEY_NOTIFICATIONS_ENABLED, enabled).apply()
        _settings.value = _settings.value.copy(notificationsEnabled = enabled)
    }

    override suspend fun setReminderAdvance(advance: ReminderAdvance) {
        preferences.edit().putString(KEY_REMINDER_ADVANCE, advance.name).apply()
        _settings.value = _settings.value.copy(reminderAdvance = advance)
    }

    override suspend fun setPalette(value:String){ preferences.edit().putString(KEY_PALETTE,value).apply(); _settings.value=_settings.value.copy(palette=value) }
    override suspend fun setFontScale(value:Float){ val v=value.coerceIn(.85f,1.4f);preferences.edit().putFloat(KEY_FONT_SCALE,v).apply();_settings.value=_settings.value.copy(fontScale=v) }
    override suspend fun setHighContrast(value:Boolean){preferences.edit().putBoolean(KEY_HIGH_CONTRAST,value).apply();_settings.value=_settings.value.copy(highContrast=value)}

    private companion object {
        const val KEY_PALETTE="palette"
        const val KEY_FONT_SCALE="font_scale"
        const val KEY_HIGH_CONTRAST="high_contrast"
        const val KEY_LANGUAGE = "language"
        const val KEY_PERSIAN_DIGITS = "persian_digits"
        const val KEY_CALENDAR_SYSTEM = "calendar_system"
        const val KEY_THEME_MODE = "theme_mode"
        const val KEY_ONBOARDING_COMPLETED = "onboarding_completed"
        const val KEY_NOTIFICATIONS_ENABLED = "notifications_enabled"
        const val KEY_REMINDER_ADVANCE = "reminder_advance"
    }
}
