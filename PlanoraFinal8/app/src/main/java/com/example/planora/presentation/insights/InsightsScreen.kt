package com.example.planora.presentation.insights
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.planora.R
import com.example.planora.localization.LocalAppSettings
import com.example.planora.localization.formatLocalizedDigits
import com.example.planora.presentation.UiState
import com.example.planora.ui.components.*
@OptIn(ExperimentalMaterial3Api::class)
@Composable fun InsightsRoute(padding:PaddingValues,onPlan:(Long)->Unit,vm:InsightsViewModel= hiltViewModel()){val s by vm.state.collectAsStateWithLifecycle();val p by vm.selectedPeriod.collectAsStateWithLifecycle();Column(Modifier.padding(padding).fillMaxSize()){SingleChoiceSegmentedButtonRow(Modifier.padding(12.dp).fillMaxWidth()){InsightPeriod.entries.forEachIndexed{i,x->SegmentedButton(p==x,{vm.setPeriod(x)},shape=SegmentedButtonDefaults.itemShape(i,InsightPeriod.entries.size)){Text(stringResource(when(x){InsightPeriod.WEEK->R.string.week;InsightPeriod.MONTH->R.string.month;InsightPeriod.TWO_MONTHS->R.string.two_months;InsightPeriod.THREE_MONTHS->R.string.three_months;InsightPeriod.YEAR->R.string.year}))}}};when(val x=s){UiState.Loading->LoadingContent();is UiState.Error->ErrorContent(x.message.asString());is UiState.Success->LazyColumn(contentPadding=PaddingValues(12.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){if(x.data.isEmpty()) item(key="empty"){EmptyState(stringResource(R.string.no_plans_yet),stringResource(R.string.create_first_plan))};items(x.data,key={it.plan.id}){ins->val d=LocalAppSettings.current.usePersianDigits;ElevatedCard(onClick={onPlan(ins.plan.id)},modifier=Modifier.fillMaxWidth()){Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){Text(ins.plan.title,style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.Bold);Text(stringResource(R.string.target_completion,(ins.stats.completionRate*100).toInt().formatLocalizedDigits(d)));Text(stringResource(R.string.met_days_summary,ins.stats.metDays.formatLocalizedDigits(d),ins.stats.trackedDays.formatLocalizedDigits(d)));Text(stringResource(R.string.streak_summary,ins.stats.currentStreak.formatLocalizedDigits(d),ins.stats.longestStreak.formatLocalizedDigits(d)));ins.stats.trendPercent?.let{Text(stringResource(if(it>=0)R.string.trend_up else R.string.trend_down,kotlin.math.abs(it).toInt().formatLocalizedDigits(d)))};ProgressHeatmap(ins.days)}}}}}}}
