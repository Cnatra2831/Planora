package com.example.planora.presentation.calendarview

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.planora.R
import com.example.planora.calendar.JalaliCalendar
import com.example.planora.calendar.JalaliDate
import com.example.planora.domain.settings.CalendarSystem
import com.example.planora.localization.withPersianDigits
import com.example.planora.presentation.UiState
import com.example.planora.ui.components.ErrorContent
import com.example.planora.ui.components.LoadingContent
import com.example.planora.util.toLocalDate
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun CalendarRoute(contentPadding: PaddingValues, onPlanClick: (Long) -> Unit, viewModel: CalendarViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    when (val s = state) {
        UiState.Loading -> LoadingContent(Modifier.padding(contentPadding))
        is UiState.Error -> ErrorContent(s.message.asString(), modifier = Modifier.padding(contentPadding))
        is UiState.Success -> CalendarScreen(s.data, contentPadding, viewModel::selectDate, onPlanClick)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CalendarScreen(data: CalendarUiData, contentPadding: PaddingValues, onSelectDate: (LocalDate) -> Unit, onPlanClick: (Long) -> Unit) {
    var monthAnchor by remember(data.settings.calendarSystem) { mutableStateOf(data.selectedDate) }
    val month = buildMonth(monthAnchor, data.settings.calendarSystem)
    val entriesByDate = remember(data.plans, data.subtasks) {
        (data.plans.map { CalendarEntry(plan = it) } + data.subtasks.map { CalendarEntry(subtask = it) })
            .mapNotNull { entry -> entry.dueDateMillis?.toLocalDate()?.let { it to entry } }
            .groupBy({ it.first }, { it.second })
    }
    val selectedEntries = entriesByDate[data.selectedDate].orEmpty()
    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.calendar)) }) }) { inner ->
        LazyColumn(Modifier.fillMaxSize().padding(contentPadding).padding(inner), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    IconButton({ monthAnchor = shiftMonth(monthAnchor, data.settings.calendarSystem, -1) }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.previous_month)) }
                    Text(month.title.withPersianDigits(data.settings.usePersianDigits), style = MaterialTheme.typography.titleLarge)
                    IconButton({ monthAnchor = shiftMonth(monthAnchor, data.settings.calendarSystem, 1) }) { Icon(Icons.AutoMirrored.Filled.ArrowForward, stringResource(R.string.next_month)) }
                }
                val weekdays = if (data.settings.calendarSystem == CalendarSystem.JALALI) stringArrayResource(R.array.weekdays_jalali) else stringArrayResource(R.array.weekdays_gregorian)
                Row(Modifier.fillMaxWidth()) { weekdays.forEach { Text(it, Modifier.weight(1f), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelSmall) } }
                month.cells.chunked(7).forEach { week ->
                    Row(Modifier.fillMaxWidth()) {
                        week.forEach { cell ->
                            if (cell == null) Spacer(Modifier.weight(1f).aspectRatio(1f)) else {
                                val count = entriesByDate[cell.date]?.size ?: 0
                                val selected = cell.date == data.selectedDate
                                Column(
                                    Modifier.weight(1f).aspectRatio(1f).padding(2.dp)
                                        .background(if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface, MaterialTheme.shapes.small)
                                        .clickable { onSelectDate(cell.date) }.padding(4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    Text(cell.label.withPersianDigits(data.settings.usePersianDigits))
                                    if (count > 0) Badge { Text(count.toString().withPersianDigits(data.settings.usePersianDigits)) }
                                }
                            }
                        }
                    }
                }
            }
            item { Text(stringResource(R.string.due_on_selected_day), style = MaterialTheme.typography.titleMedium) }
            if (selectedEntries.isEmpty()) item { Text(stringResource(R.string.no_items_for_day)) }
            items(selectedEntries, key = { entry -> entry.plan?.let { "plan-${it.id}" } ?: "task-${entry.subtask?.id}" }) { entry ->
                Card(Modifier.fillMaxWidth().clickable(enabled = entry.plan != null) { entry.plan?.let { onPlanClick(it.id) } }) {
                    Column(Modifier.padding(16.dp)) {
                        Text(entry.plan?.title ?: entry.subtask?.title.orEmpty(), style = MaterialTheme.typography.titleMedium)
                        Text(if (entry.plan != null) stringResource(R.string.plan) else stringResource(R.string.task), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

private data class MonthCell(val date: LocalDate, val label: String)
private data class MonthGrid(val title: String, val cells: List<MonthCell?>)
private val faMonths = listOf("فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور", "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند")

private fun buildMonth(anchor: LocalDate, system: CalendarSystem): MonthGrid = when (system) {
    CalendarSystem.GREGORIAN -> {
        val ym = YearMonth.from(anchor); val first = ym.atDay(1); val leading = first.dayOfWeek.value - 1
        MonthGrid("${ym.month.name.lowercase().replaceFirstChar { it.uppercase() }} ${ym.year}", List(leading) { null } + (1..ym.lengthOfMonth()).map { MonthCell(ym.atDay(it), it.toString()) })
    }
    CalendarSystem.JALALI -> {
        val j = JalaliCalendar.toJalali(anchor); val firstG = JalaliCalendar.toGregorian(JalaliDate(j.year, j.month, 1)); val leading = (firstG.dayOfWeek.value + 1) % 7
        MonthGrid("${faMonths[j.month - 1]} ${j.year}", List(leading) { null } + (1..JalaliCalendar.daysInMonth(j.year, j.month)).map { day -> MonthCell(JalaliCalendar.toGregorian(JalaliDate(j.year, j.month, day)), day.toString()) })
    }
}

private fun shiftMonth(anchor: LocalDate, system: CalendarSystem, amount: Int): LocalDate = when (system) {
    CalendarSystem.GREGORIAN -> anchor.plusMonths(amount.toLong()).withDayOfMonth(1)
    CalendarSystem.JALALI -> {
        val j = JalaliCalendar.toJalali(anchor); val zero = j.year * 12 + (j.month - 1) + amount; val y = Math.floorDiv(zero, 12); val m = Math.floorMod(zero, 12) + 1
        JalaliCalendar.toGregorian(JalaliDate(y, m, 1))
    }
}
