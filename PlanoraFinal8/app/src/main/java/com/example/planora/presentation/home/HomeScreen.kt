package com.example.planora.presentation.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.planora.R
import com.example.planora.presentation.UiState
import com.example.planora.ui.components.*

@Composable
fun HomeRoute(contentPadding: PaddingValues, onOpenPlans: () -> Unit, onOpenPlan: (Long) -> Unit, viewModel: HomeViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    when (val s = state) {
        UiState.Loading -> LoadingContent(Modifier.padding(contentPadding))
        is UiState.Error -> ErrorContent(s.message.asString(), modifier = Modifier.padding(contentPadding))
        is UiState.Success -> LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp, 16.dp + contentPadding.calculateTopPadding(), 16.dp, 96.dp + contentPadding.calculateBottomPadding()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { Text(stringResource(R.string.dashboard), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold) }
            item { SectionHeader(stringResource(R.string.active_plans), stringResource(R.string.view_all), onOpenPlans) }
            if (s.data.activePlans.isEmpty()) item { EmptyState(stringResource(R.string.no_plans_yet), stringResource(R.string.create_first_plan)) }
            else items(s.data.activePlans, key = { it.id }) { plan -> PlanCard(plan, { onOpenPlan(plan.id) }) }
            item { SectionHeader(stringResource(R.string.upcoming_deadlines)) }
            if (s.data.upcoming.isEmpty()) item { EmptyState(stringResource(R.string.nothing_upcoming), stringResource(R.string.future_deadlines_message)) }
            else items(s.data.upcoming, key = { "deadline-${it.id}" }) { plan -> PlanCard(plan, { onOpenPlan(plan.id) }) }
            item { SectionHeader(stringResource(R.string.todays_tasks)) }
            if (s.data.todayTasks.isEmpty()) item { EmptyState(stringResource(R.string.no_tasks_today), stringResource(R.string.no_tasks_today_message)) }
            else items(s.data.todayTasks, key = { it.subtaskId }) { task ->
                ListItem(headlineContent = { Text(task.title) }, supportingContent = { Text(task.planTitle) }, leadingContent = { Checkbox(task.completed, null) }, modifier = Modifier.clickable { onOpenPlan(task.planId) })
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, action: String? = null, onAction: () -> Unit = {}) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        if (action != null) TextButton(onClick = onAction) { Text(action) }
    }
}
