package com.example.planora.presentation.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.planora.R
import com.example.planora.domain.settings.*

@Composable
fun OnboardingRoute(viewModel: OnboardingViewModel = hiltViewModel()) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    var page by rememberSaveable { mutableIntStateOf(0) }
    OnboardingScreen(
        page = page,
        settings = settings,
        onPage = { page = it },
        onLanguage = viewModel::setLanguage,
        onCalendar = viewModel::setCalendar,
        onTheme = viewModel::setTheme,
        onFinish = viewModel::finish,
    )
}

@Composable
private fun OnboardingScreen(
    page: Int,
    settings: AppSettings,
    onPage: (Int) -> Unit,
    onLanguage: (AppLanguage) -> Unit,
    onCalendar: (CalendarSystem) -> Unit,
    onTheme: (ThemeMode) -> Unit,
    onFinish: () -> Unit,
) {
    Scaffold { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            LinearProgressIndicator(progress = { (page + 1) / 3f }, modifier = Modifier.fillMaxWidth())
            when (page) {
                0 -> ChoicePage(Icons.Default.Language, stringResource(R.string.onboarding_language_title), stringResource(R.string.onboarding_language_body)) {
                    Choice(stringResource(R.string.english), settings.language == AppLanguage.ENGLISH) { onLanguage(AppLanguage.ENGLISH) }
                    Choice(stringResource(R.string.persian), settings.language == AppLanguage.PERSIAN) { onLanguage(AppLanguage.PERSIAN) }
                }
                1 -> ChoicePage(Icons.Default.CalendarMonth, stringResource(R.string.onboarding_calendar_title), stringResource(R.string.onboarding_calendar_body)) {
                    Choice(stringResource(R.string.gregorian_calendar), settings.calendarSystem == CalendarSystem.GREGORIAN) { onCalendar(CalendarSystem.GREGORIAN) }
                    Choice(stringResource(R.string.jalali_calendar), settings.calendarSystem == CalendarSystem.JALALI) { onCalendar(CalendarSystem.JALALI) }
                }
                else -> ChoicePage(Icons.Default.Palette, stringResource(R.string.onboarding_theme_title), stringResource(R.string.onboarding_theme_body)) {
                    Choice(stringResource(R.string.theme_system), settings.themeMode == ThemeMode.SYSTEM) { onTheme(ThemeMode.SYSTEM) }
                    Choice(stringResource(R.string.theme_light), settings.themeMode == ThemeMode.LIGHT) { onTheme(ThemeMode.LIGHT) }
                    Choice(stringResource(R.string.theme_dark), settings.themeMode == ThemeMode.DARK) { onTheme(ThemeMode.DARK) }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (page > 0) OutlinedButton({ onPage(page - 1) }, Modifier.weight(1f)) { Text(stringResource(R.string.back)) }
                Button(
                    onClick = { if (page < 2) onPage(page + 1) else onFinish() },
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(if (page == 2) Icons.Default.CheckCircle else Icons.Default.CalendarMonth, null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(if (page == 2) R.string.get_started else R.string.next))
                }
            }
        }
    }
}

@Composable
private fun ChoicePage(icon: ImageVector, title: String, body: String, choices: @Composable ColumnScope.() -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Icon(icon, null, Modifier.size(84.dp), tint = MaterialTheme.colorScheme.primary)
        Text(title, style = MaterialTheme.typography.headlineMedium)
        Text(body, style = MaterialTheme.typography.bodyLarge)
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp), content = choices)
    }
}

@Composable
private fun Choice(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = MaterialTheme.shapes.large, tonalElevation = if (selected) 4.dp else 0.dp, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected, onClick)
            Text(label, style = MaterialTheme.typography.titleMedium)
        }
    }
}
