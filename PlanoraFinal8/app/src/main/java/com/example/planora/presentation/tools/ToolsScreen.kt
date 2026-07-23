package com.example.planora.presentation.tools

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.planora.R
import com.example.planora.domain.model.KanbanColumn
import kotlinx.coroutines.launch

@Composable
fun ToolsRoute(padding: PaddingValues, vm: ToolsViewModel = hiltViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        uri?.let { scope.launch { vm.backup.exportBackup(it) } }
    }
    val import = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { scope.launch { vm.backup.importBackup(it) } }
    }
    ToolsScreen(padding, state, vm, { export.launch("planora-backup.json") }, { import.launch(arrayOf("application/json")) })
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ToolsScreen(padding: PaddingValues, state: ToolsUiState, vm: ToolsViewModel, onExport: () -> Unit, onImport: () -> Unit) {
    var tab by remember { mutableIntStateOf(0) }
    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.tools)) }) }) { inner ->
        Column(Modifier.fillMaxSize().padding(padding).padding(inner)) {
            ScrollableTabRow(selectedTabIndex = tab) {
                listOf(R.string.focus, R.string.habits, R.string.kanban, R.string.more_tools).forEachIndexed { index, title ->
                    Tab(selected = tab == index, onClick = { tab = index }, text = { Text(stringResource(title)) })
                }
            }
            when (tab) {
                0 -> FocusPane(state, vm)
                1 -> HabitsPane(state, vm)
                2 -> KanbanPane(state, vm)
                else -> MorePane(state, vm, onExport, onImport)
            }
        }
    }
}

@Composable
private fun PlanId(state: ToolsUiState, vm: ToolsViewModel) = OutlinedTextField(
    value = state.selectedPlanId.toString(),
    onValueChange = vm::setPlanId,
    label = { Text(stringResource(R.string.plan_id)) },
    modifier = Modifier.fillMaxWidth(),
)

@Composable
private fun FocusPane(state: ToolsUiState, vm: ToolsViewModel) {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PlanId(state, vm)
        Text("%02d:%02d".format(state.focusSeconds / 60, state.focusSeconds % 60), style = MaterialTheme.typography.displayLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { vm.startFocus(25) }, enabled = !state.focusRunning) { Text(stringResource(R.string.start_pomodoro)) }
            OutlinedButton(onClick = vm::stopFocus, enabled = state.focusRunning) { Text(stringResource(R.string.stop)) }
        }
        Text(stringResource(R.string.exam_countdown_hint))
        LinearProgressIndicator(progress = { ((25 * 60 - state.focusSeconds) / (25f * 60f)).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun HabitsPane(state: ToolsUiState, vm: ToolsViewModel) {
    var title by remember { mutableStateOf("") }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item(key = "new_habit") {
            OutlinedTextField(title, { title = it }, label = { Text(stringResource(R.string.habit_title)) }, modifier = Modifier.fillMaxWidth())
            Button(onClick = { vm.addHabit(title); title = "" }) { Text(stringResource(R.string.add_habit)) }
        }
        items(state.habits, key = { it.id }) { habit ->
            Card(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = false, onCheckedChange = { vm.toggleHabit(habit.id, it) })
                    Column { Text(habit.title); Text(stringResource(R.string.daily_streak_hint), style = MaterialTheme.typography.bodySmall) }
                }
            }
        }
    }
}

@Composable
private fun KanbanPane(state: ToolsUiState, vm: ToolsViewModel) {
    var title by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        PlanId(state, vm)
        Row {
            OutlinedTextField(title, { title = it }, label = { Text(stringResource(R.string.card_title)) }, modifier = Modifier.weight(1f))
            IconButton(onClick = { vm.addCard(title); title = "" }) { Icon(Icons.Default.Add, null) }
        }
        Row(Modifier.fillMaxSize().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            KanbanColumn.entries.forEach { column ->
                Column(Modifier.width(260.dp).fillMaxHeight().background(MaterialTheme.colorScheme.surfaceVariant).padding(8.dp)) {
                    Text(column.name, style = MaterialTheme.typography.titleMedium)
                    state.cards.filter { it.column == column }.forEach { card ->
                        Card(
                            Modifier.fillMaxWidth().padding(vertical = 4.dp).pointerInput(card.id) {
                                detectDragGesturesAfterLongPress(
                                    onDragEnd = {
                                        val next = when (column) { KanbanColumn.TODO -> KanbanColumn.DOING; KanbanColumn.DOING -> KanbanColumn.DONE; KanbanColumn.DONE -> KanbanColumn.TODO }
                                        vm.moveCard(card, next)
                                    },
                                    onDrag = { _, _ -> },
                                )
                            },
                        ) {
                            Column(Modifier.padding(10.dp)) { Text(card.title); Text(stringResource(R.string.long_press_to_move), style = MaterialTheme.typography.bodySmall) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MorePane(state: ToolsUiState, vm: ToolsViewModel, onExport: () -> Unit, onImport: () -> Unit) {
    var template by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item(key = "plan_id") { PlanId(state, vm) }
        item(key = "backup") {
            Text(stringResource(R.string.backup_restore), style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { Button(onClick = onExport) { Text(stringResource(R.string.export_json)) }; OutlinedButton(onClick = onImport) { Text(stringResource(R.string.import_json)) } }
        }
        item(key = "template") {
            Text(stringResource(R.string.templates), style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(template, { template = it }, label = { Text(stringResource(R.string.template_name)) })
            Button(onClick = { vm.saveTemplate(template) }) { Text(stringResource(R.string.save_template)) }
        }
        item(key = "lock") {
            Text(stringResource(R.string.app_lock), style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(pin, { pin = it.filter(Char::isDigit).take(8) }, label = { Text(stringResource(R.string.pin)) })
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { Button(onClick = { vm.setPin(pin) }, enabled = pin.length >= 4) { Text(stringResource(R.string.enable_lock)) }; OutlinedButton(onClick = vm::disableLock) { Text(stringResource(R.string.disable_lock)) } }
        }
        item(key = "archive") { Button(onClick = vm::archivePlan) { Icon(Icons.Default.Archive, null); Spacer(Modifier.width(8.dp)); Text(stringResource(R.string.archive_plan)) } }
        item(key = "description") { Text(stringResource(R.string.phase8_more_description)) }
    }
}
