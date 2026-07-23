package com.example.planora.presentation.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.planora.R
import com.example.planora.domain.settings.*

@Composable
fun SettingsRoute(contentPadding: PaddingValues, viewModel: SettingsViewModel = hiltViewModel()) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    SettingsScreen(
        contentPadding, settings, viewModel::setLanguage, viewModel::setUsePersianDigits,
        viewModel::setCalendarSystem, viewModel::setThemeMode,
        viewModel::setNotificationsEnabled, viewModel::setReminderAdvance, viewModel::setPalette, viewModel::setFontScale, viewModel::setHighContrast,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsScreen(
    contentPadding: PaddingValues,
    settings: AppSettings,
    onLanguage: (AppLanguage) -> Unit,
    onDigits: (Boolean) -> Unit,
    onCalendar: (CalendarSystem) -> Unit,
    onTheme: (ThemeMode) -> Unit,
    onNotifications: (Boolean) -> Unit,
    onAdvance: (ReminderAdvance) -> Unit,
    onPalette: (String) -> Unit,
    onFontScale: (Float) -> Unit,
    onHighContrast: (Boolean) -> Unit,
) {
    var advanceMenu by remember { mutableStateOf(false) }
    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.settings)) }) }) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().padding(contentPadding).padding(inner),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "language_title") { SectionTitle(stringResource(R.string.language)) }
            item(key = "language_en") { SelectionOption(stringResource(R.string.english), settings.language == AppLanguage.ENGLISH) { onLanguage(AppLanguage.ENGLISH) } }
            item(key = "language_fa") { SelectionOption(stringResource(R.string.persian), settings.language == AppLanguage.PERSIAN) { onLanguage(AppLanguage.PERSIAN) } }
            item(key = "calendar_divider") { HorizontalDivider() }
            item(key = "calendar_title") { SectionTitle(stringResource(R.string.calendar_system)) }
            item(key = "calendar_gregorian") { SelectionOption(stringResource(R.string.gregorian_calendar), settings.calendarSystem == CalendarSystem.GREGORIAN) { onCalendar(CalendarSystem.GREGORIAN) } }
            item(key = "calendar_jalali") { SelectionOption(stringResource(R.string.jalali_calendar), settings.calendarSystem == CalendarSystem.JALALI) { onCalendar(CalendarSystem.JALALI) } }
            item(key = "theme_divider") { HorizontalDivider() }
            item(key = "theme_title") { SectionTitle(stringResource(R.string.theme)) }
            item(key = "theme_system") { SelectionOption(stringResource(R.string.theme_system), settings.themeMode == ThemeMode.SYSTEM) { onTheme(ThemeMode.SYSTEM) } }
            item(key = "theme_light") { SelectionOption(stringResource(R.string.theme_light), settings.themeMode == ThemeMode.LIGHT) { onTheme(ThemeMode.LIGHT) } }
            item(key = "theme_dark") { SelectionOption(stringResource(R.string.theme_dark), settings.themeMode == ThemeMode.DARK) { onTheme(ThemeMode.DARK) } }
            item(key = "appearance_phase8") { HorizontalDivider(); SectionTitle(stringResource(R.string.appearance_accessibility)) }
            item(key = "palette") { Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf("INDIGO","GREEN","ORANGE").forEach { value -> FilterChip(settings.palette == value, { onPalette(value) }, { Text(value) }) } } }
            item(key = "font_scale") { Text(stringResource(R.string.font_size)); Slider(settings.fontScale, onFontScale, valueRange = .85f..1.4f) }
            item(key = "high_contrast") { SettingSwitch(stringResource(R.string.high_contrast), stringResource(R.string.high_contrast_description), settings.highContrast, onHighContrast) }
            item(key = "digits_divider") { HorizontalDivider() }
            item(key = "digits") { SettingSwitch(stringResource(R.string.persian_digits), stringResource(R.string.persian_digits_description), settings.usePersianDigits, onDigits) }
            item(key = "notifications_divider") { HorizontalDivider() }
            item(key = "notifications") { SettingSwitch(stringResource(R.string.notifications), stringResource(R.string.notifications_description), settings.notificationsEnabled, onNotifications) }
            item(key = "reminder_advance") {
                Box {
                    OutlinedButton(onClick = { advanceMenu = true }, enabled = settings.notificationsEnabled) { Text(stringResource(R.string.remind_me_format, advanceLabel(settings.reminderAdvance))) }
                    DropdownMenu(advanceMenu, { advanceMenu = false }) {
                        ReminderAdvance.entries.forEach { item -> DropdownMenuItem({ Text(advanceLabel(item)) }, { onAdvance(item); advanceMenu = false }) }
                    }
                }
            }
        }
    }
}

@Composable private fun SectionTitle(text: String) = Text(text, style = MaterialTheme.typography.titleMedium)
@Composable private fun advanceLabel(value: ReminderAdvance) = when(value) {
    ReminderAdvance.AT_TIME -> stringResource(R.string.at_due_time)
    ReminderAdvance.FIFTEEN_MINUTES -> stringResource(R.string.fifteen_minutes_before)
    ReminderAdvance.ONE_HOUR -> stringResource(R.string.one_hour_before)
    ReminderAdvance.ONE_DAY -> stringResource(R.string.one_day_before)
    ReminderAdvance.THREE_DAYS -> stringResource(R.string.three_days_before)
}
@Composable private fun SettingSwitch(title: String, description: String, checked: Boolean, onChange: (Boolean) -> Unit) = Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text(title, style = MaterialTheme.typography.titleMedium); Text(description) }; Switch(checked, onChange) }
@Composable private fun SelectionOption(label: String, selected: Boolean, onClick: () -> Unit) { Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) { RadioButton(selected, onClick); Text(label) } }
