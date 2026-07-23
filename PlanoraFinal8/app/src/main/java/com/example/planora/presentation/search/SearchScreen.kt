package com.example.planora.presentation.search

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.planora.R
import com.example.planora.presentation.UiState
import com.example.planora.ui.components.LoadingContent

@Composable
fun SearchRoute(contentPadding: PaddingValues, onPlanClick: (Long) -> Unit, viewModel: SearchViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    when (val s = state) {
        UiState.Loading -> LoadingContent(Modifier.padding(contentPadding))
        is UiState.Error -> Text(s.message.asString(), Modifier.padding(contentPadding))
        is UiState.Success -> SearchScreen(s.data, contentPadding, viewModel::setQuery, onPlanClick)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchScreen(data: SearchUiData, padding: PaddingValues, onQuery: (String) -> Unit, onPlanClick: (Long) -> Unit) {
    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.search)) }) }) { inner ->
        Column(Modifier.fillMaxSize().padding(padding).padding(inner).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(data.query, onQuery, Modifier.fillMaxWidth(), leadingIcon = { Icon(Icons.Default.Search, null) }, label = { Text(stringResource(R.string.search_plans)) }, singleLine = true)
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (data.results.isEmpty()) item { Text(stringResource(R.string.no_search_results)) }
                items(data.results, key = { it.id }) { plan ->
                    Card(Modifier.fillMaxWidth().clickable { onPlanClick(plan.id) }) { Column(Modifier.padding(16.dp)) { Text(plan.title, style = MaterialTheme.typography.titleMedium); if (plan.description.isNotBlank()) Text(plan.description, maxLines = 2); if (plan.tags.isNotBlank()) Text(plan.tags, style = MaterialTheme.typography.labelMedium) } }
                }
            }
        }
    }
}
