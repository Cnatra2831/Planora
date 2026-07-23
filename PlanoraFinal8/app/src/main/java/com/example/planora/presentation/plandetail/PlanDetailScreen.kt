package com.example.planora.presentation.plandetail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.planora.R
import com.example.planora.domain.model.PlanDetails
import com.example.planora.localization.LocalAppSettings
import com.example.planora.localization.formatLocalizedDigits
import com.example.planora.presentation.UiState
import com.example.planora.ui.components.ErrorContent
import com.example.planora.ui.components.LoadingContent
import com.example.planora.util.formatDate
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlanDetailRoute(onBack: () -> Unit, onEdit: (Long) -> Unit, onDeleted: () -> Unit, onProgress: (Long) -> Unit = {}, viewModel: PlanDetailViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val deleted = stringResource(R.string.plan_deleted)
    val undo = stringResource(R.string.undo)
    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = { Text((state as? UiState.Success)?.data?.plan?.title ?: stringResource(R.string.plan)) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, stringResource(R.string.back)) } },
                actions = {
                    TextButton(onClick = { onProgress(viewModel.planId) }) { Text(stringResource(R.string.insights)) }
                    IconButton(onClick = { onEdit(viewModel.planId) }) { Icon(Icons.Default.Edit, stringResource(R.string.edit)) }
                    IconButton(onClick = {
                        viewModel.scheduleDelete(onDeleted)
                        scope.launch {
                            val result = snackbar.showSnackbar(
                                message = deleted,
                                actionLabel = undo,
                                duration = SnackbarDuration.Short,
                            )
                            if (result == SnackbarResult.ActionPerformed) viewModel.undoDelete() else viewModel.commitDelete(onDeleted)
                        }
                    }) { Icon(Icons.Default.Delete, stringResource(R.string.delete)) }
                },
            )
        },
    ) { padding ->
        when (val s = state) {
            UiState.Loading -> LoadingContent(Modifier.padding(padding))
            is UiState.Error -> ErrorContent(s.message.asString(), modifier = Modifier.padding(padding))
            is UiState.Success -> DetailContent(s.data, viewModel::toggle, viewModel::addTask, Modifier.padding(padding))
        }
    }
}

@Composable
private fun DetailContent(details: PlanDetails, toggle: (Long) -> Unit, add: (String) -> Unit, modifier: Modifier) {
    var taskTitle by remember { mutableStateOf("") }
    val completed = details.subtasks.count { it.isCompleted }
    val progress = if (details.subtasks.isEmpty()) details.plan.progress else completed * 100 / details.subtasks.size
    val settings = LocalAppSettings.current
    val locale = Locale.forLanguageTag(settings.language.languageTag)
    val notSet = stringResource(R.string.not_set)
    val start = details.plan.startDateEpochMillis.formatDate(locale, settings.usePersianDigits, notSet, settings.calendarSystem)
    val due = details.plan.dueDateEpochMillis.formatDate(locale, settings.usePersianDigits, notSet, settings.calendarSystem)
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(details.plan.description.ifBlank { stringResource(R.string.no_description) })
                    Text("$start – $due")
                    Text(stringResource(R.string.progress_complete, progress.formatLocalizedDigits(settings.usePersianDigits)), fontWeight = FontWeight.SemiBold)
                    LinearProgressIndicator(progress = { progress / 100f }, Modifier.fillMaxWidth())
                }
            }
        }
        item { Text(stringResource(R.string.checklist), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold) }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(taskTitle, { taskTitle = it }, Modifier.weight(1f), label = { Text(stringResource(R.string.new_task)) }, singleLine = true)
                Button(onClick = { add(taskTitle); taskTitle = "" }, enabled = taskTitle.isNotBlank()) { Text(stringResource(R.string.add)) }
            }
        }
        if (details.subtasks.isEmpty()) item { Text(stringResource(R.string.no_checklist_items)) }
        items(details.subtasks, key = { it.id }) { task ->
            ListItem(
                headlineContent = { Text(task.title) },
                leadingContent = { Checkbox(task.isCompleted, { toggle(task.id) }) },
                supportingContent = {
                    task.dueDateEpochMillis?.let {
                        Text(stringResource(R.string.due_format, it.formatDate(locale, settings.usePersianDigits, notSet, settings.calendarSystem)))
                    }
                },
            )
        }
        item { TypeSpecificSection(details) }
    }
}

@Composable
private fun TypeSpecificSection(details: PlanDetails) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        when {
            details.studyTopics.isNotEmpty() -> {
                Text(stringResource(R.string.study_topics), style = MaterialTheme.typography.titleLarge)
                details.studyTopics.forEach { Text("• ${it.subject}: ${it.topic}") }
            }
            details.projectMilestones.isNotEmpty() -> {
                Text(stringResource(R.string.milestones), style = MaterialTheme.typography.titleLarge)
                details.projectMilestones.forEach { Text("• ${it.title}") }
            }
            details.personalGoals.isNotEmpty() -> {
                Text(stringResource(R.string.goals), style = MaterialTheme.typography.titleLarge)
                details.personalGoals.forEach { Text("• ${it.title}") }
            }
        }
    }
}
