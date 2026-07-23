package com.example.planora.presentation.progress
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.planora.R
import com.example.planora.domain.model.TargetPeriod
import com.example.planora.localization.LocalAppSettings
import com.example.planora.localization.formatLocalizedDigits
import com.example.planora.ui.components.*
import java.time.LocalDate
@OptIn(ExperimentalMaterial3Api::class)
@Composable fun PlanProgressRoute(onBack:()->Unit,vm:PlanProgressViewModel= hiltViewModel()){val s by vm.state.collectAsStateWithLifecycle();var amount by remember(s.goal){mutableStateOf(s.goal?.targetAmount?.toString()?:"")};var unit by remember(s.goal){mutableStateOf(s.goal?.unitLabel?:"")};var period by remember(s.goal){mutableStateOf(s.goal?.period?:TargetPeriod.DAILY)};var actual by remember{mutableStateOf("")};Scaffold(topBar={TopAppBar(title={Text(s.plan?.title?:stringResource(R.string.progress_insights))},navigationIcon={TextButton(onClick=onBack){Text(stringResource(R.string.back))}})}){pad->LazyColumn(Modifier.padding(pad),contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){item{ElevatedCard{Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){Text(stringResource(R.string.goal_definition),style=MaterialTheme.typography.titleMedium);OutlinedTextField(amount,{amount=it.filter(Char::isDigit)},label={Text(stringResource(R.string.target_amount))});OutlinedTextField(unit,{unit=it},label={Text(stringResource(R.string.unit_label))});SingleChoiceSegmentedButtonRow{TargetPeriod.entries.forEachIndexed{i,x->SegmentedButton(period==x,{period=x},SegmentedButtonDefaults.itemShape(i,3)){Text(stringResource(when(x){TargetPeriod.DAILY->R.string.daily;TargetPeriod.WEEKLY->R.string.weekly;TargetPeriod.MONTHLY->R.string.monthly}))}}};Button({vm.saveGoal(amount.toIntOrNull()?:0,unit,period)},Modifier.fillMaxWidth()){Text(stringResource(R.string.save_goal))}}}};item{ElevatedCard{Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){Text(stringResource(R.string.log_today),style=MaterialTheme.typography.titleMedium);OutlinedTextField(actual,{actual=it.filter(Char::isDigit)},label={Text(stringResource(R.string.actual_done))});Button({vm.log(LocalDate.now(),actual.toIntOrNull()?:0);actual=""},Modifier.fillMaxWidth(),enabled=s.goal!=null){Text(stringResource(R.string.save_log))}}}};s.stats?.let{st->item{val d=LocalAppSettings.current.usePersianDigits;ElevatedCard{Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){Text(stringResource(R.string.this_month));Text(stringResource(R.string.target_completion,(st.completionRate*100).toInt().formatLocalizedDigits(d)));Text(stringResource(R.string.met_days_summary,st.metDays.formatLocalizedDigits(d),st.trackedDays.formatLocalizedDigits(d)));Text(stringResource(R.string.streak_summary,st.currentStreak.formatLocalizedDigits(d),st.longestStreak.formatLocalizedDigits(d)))}}}};item{ProgressHeatmap(s.logs.map{com.example.planora.domain.model.DayProgress(it.dateEpochDay,it.targetSnapshot,it.actualDone)})};item{MonthBarChart(s.months)};item{CompletionLineChart(s.months)}}}}
