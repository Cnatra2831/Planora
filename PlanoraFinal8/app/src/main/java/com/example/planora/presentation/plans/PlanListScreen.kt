package com.example.planora.presentation.plans

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.planora.R
import com.example.planora.domain.model.PlanType
import com.example.planora.domain.model.Priority
import com.example.planora.localization.labelRes
import com.example.planora.presentation.UiState
import com.example.planora.ui.components.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlanListRoute(contentPadding: PaddingValues, onOpenPlan: (Long) -> Unit, viewModel: PlanListViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val deleted = stringResource(R.string.plan_deleted)
    val undo = stringResource(R.string.undo)
    Scaffold(snackbarHost = { SnackbarHost(snackbar) }) { inner ->
        when (val s = state) {
            UiState.Loading -> LoadingContent(Modifier.padding(contentPadding).padding(inner))
            is UiState.Error -> ErrorContent(s.message.asString(), modifier = Modifier.padding(contentPadding).padding(inner))
            is UiState.Success -> LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp, 16.dp + contentPadding.calculateTopPadding(), 16.dp, 96.dp + contentPadding.calculateBottomPadding()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item { Text(stringResource(R.string.plans), style = MaterialTheme.typography.headlineMedium) }
                item { FilterSection(s.data.filters, viewModel) }
                if (s.data.plans.isEmpty()) item { EmptyState(stringResource(R.string.no_matching_plans), stringResource(R.string.change_filters_message)) }
                items(s.data.plans, key = { it.id }) { plan ->
                    SwipeToDismissBox(
                        state = rememberSwipeToDismissBoxState(confirmValueChange = { value ->
                            if (value != SwipeToDismissBoxValue.Settled) {
                                viewModel.scheduleDelete(plan)
                                scope.launch {
                                    val result = snackbar.showSnackbar(deleted, undo, duration = SnackbarDuration.Short)
                                    if (result == SnackbarResult.ActionPerformed) viewModel.undoDelete() else viewModel.commitPendingDelete()
                                }
                            }
                            false
                        }),
                        backgroundContent = { Box(Modifier.fillMaxSize().padding(20.dp)) { Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.delete)) } },
                    ) { PlanCard(plan, { onOpenPlan(plan.id) }) }
                }
            }
        }
    }
}

@Composable
private fun FilterSection(filters: PlanFilters, vm: PlanListViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.type), style = MaterialTheme.typography.labelLarge)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item { FilterChipRowItem(filters.type == null, stringResource(R.string.all)) { vm.setType(null) } }
            items(PlanType.entries, key = { it.name }) { item -> FilterChipRowItem(filters.type == item, stringResource(item.labelRes)) { vm.setType(item) } }
        }
        Text(stringResource(R.string.status), style = MaterialTheme.typography.labelLarge)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(PlanStatusFilter.entries, key = { it.name }) { item -> FilterChipRowItem(filters.status == item, stringResource(item.labelRes)) { vm.setStatus(item) } }
        }
        Text(stringResource(R.string.priority), style = MaterialTheme.typography.labelLarge)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item { FilterChipRowItem(filters.priority == null, stringResource(R.string.all)) { vm.setPriority(null) } }
            items(Priority.entries, key = { it.name }) { item -> FilterChipRowItem(filters.priority == item, stringResource(item.labelRes)) { vm.setPriority(item) } }
        }
        var expanded by remember { mutableStateOf(false) }
        Box {
            OutlinedButton(onClick = { expanded = true }) { Text(stringResource(R.string.sort_format, stringResource(filters.sort.labelRes))) }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                PlanSort.entries.forEach { item ->
                    DropdownMenuItem(text = { Text(stringResource(item.labelRes)) }, onClick = { vm.setSort(item); expanded = false })
                }
            }
        }
    }
}
