package com.example.planora.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.planora.domain.model.Plan
import com.example.planora.domain.repository.PlanRepository
import com.example.planora.presentation.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

data class SearchUiData(val query: String = "", val results: List<Plan> = emptyList())

@HiltViewModel
class SearchViewModel @Inject constructor(repository: PlanRepository) : ViewModel() {
    private val query = MutableStateFlow("")
    val state: StateFlow<UiState<SearchUiData>> = combine(repository.observePlans(), query) { plans, q ->
        val normalized = q.trim()
        val results = if (normalized.isBlank()) plans else plans.filter { it.title.contains(normalized, true) || it.description.contains(normalized, true) || it.tags.contains(normalized, true) }
        UiState.Success(SearchUiData(q, results)) as UiState<SearchUiData>
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)
    fun setQuery(value: String) { query.value = value }
}
