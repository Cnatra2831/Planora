package com.example.planora.presentation.planform

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.planora.R
import com.example.planora.calendar.DualCalendarDatePickerDialog
import com.example.planora.domain.model.PlanType
import com.example.planora.domain.model.Priority
import com.example.planora.localization.LocalAppSettings
import com.example.planora.localization.labelRes
import com.example.planora.presentation.UiState
import com.example.planora.ui.components.*
import com.example.planora.util.formatDate
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlanFormRoute(onBack: () -> Unit, onSaved: (Long) -> Unit, viewModel: PlanFormViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel) { viewModel.saved.collect(onSaved) }
    Scaffold(topBar = {
        TopAppBar(
            title = { Text(if ((state as? UiState.Success)?.data?.id == 0L) stringResource(R.string.create_plan) else stringResource(R.string.edit_plan)) },
            navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, stringResource(R.string.back)) } },
        )
    }) { padding ->
        when (val s = state) {
            UiState.Loading -> LoadingContent(Modifier.padding(padding))
            is UiState.Error -> ErrorContent(s.message.asString(), modifier = Modifier.padding(padding))
            is UiState.Success -> PlanForm(s.data, viewModel::update, viewModel::save, Modifier.padding(padding))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlanForm(form: PlanFormData, update: ((PlanFormData) -> PlanFormData) -> Unit, save: () -> Unit, modifier: Modifier) {
    var dateTarget by remember { mutableStateOf<String?>(null) }
    val settings = LocalAppSettings.current
    val locale = Locale.forLanguageTag(settings.language.languageTag)
    val notSet = stringResource(R.string.not_set)
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        OutlinedTextField(form.title, { update { f -> f.copy(title = it) } }, Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.title)) }, isError = form.titleError != null, supportingText = { form.titleError?.let { Text(it.asString()) } }, singleLine = true)
        OutlinedTextField(form.description, { update { f -> f.copy(description = it) } }, Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.description)) }, minLines = 3)
        OutlinedTextField(form.tags, { update { f -> f.copy(tags = it) } }, Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.tags)) }, supportingText = { Text(stringResource(R.string.tags_hint)) }, singleLine = true)
        Text(stringResource(R.string.plan_type), style = MaterialTheme.typography.labelLarge)
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            PlanType.entries.forEachIndexed { index, item -> SegmentedButton(form.type == item, { update { it.copy(type = item) } }, SegmentedButtonDefaults.itemShape(index, PlanType.entries.size)) { Text(stringResource(item.labelRes)) } }
        }
        Text(stringResource(R.string.priority), style = MaterialTheme.typography.labelLarge)
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            Priority.entries.forEachIndexed { index, item -> SegmentedButton(form.priority == item, { update { it.copy(priority = item) } }, SegmentedButtonDefaults.itemShape(index, Priority.entries.size)) { Text(stringResource(item.labelRes)) } }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton({ dateTarget = "start" }, Modifier.weight(1f)) { Text(stringResource(R.string.start_date_format, form.startDate.formatDate(locale, settings.usePersianDigits, notSet, settings.calendarSystem))) }
            OutlinedButton({ dateTarget = "due" }, Modifier.weight(1f)) { Text(stringResource(R.string.end_date_format, form.dueDate.formatDate(locale, settings.usePersianDigits, notSet, settings.calendarSystem))) }
        }
        form.dateError?.let { Text(it.asString(), color = MaterialTheme.colorScheme.error) }
        PrimaryButton(if (form.saving) stringResource(R.string.saving) else stringResource(R.string.save_plan), save, Modifier.fillMaxWidth(), !form.saving)
    }
    if (dateTarget != null) {
        DualCalendarDatePickerDialog(
            initialDateMillis = if (dateTarget == "start") form.startDate else form.dueDate,
            calendarSystem = settings.calendarSystem,
            locale = locale,
            usePersianDigits = settings.usePersianDigits,
            onDismiss = { dateTarget = null },
            onDateSelected = { selected ->
                update { f -> if (dateTarget == "start") f.copy(startDate = selected) else f.copy(dueDate = selected) }
                dateTarget = null
            },
        )
    }
}
