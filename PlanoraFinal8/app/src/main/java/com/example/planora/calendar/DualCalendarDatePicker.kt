package com.example.planora.calendar

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.planora.R
import com.example.planora.domain.settings.CalendarSystem
import com.example.planora.localization.withPersianDigits
import com.example.planora.util.toEpochMillis
import com.example.planora.util.toLocalDate
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

private val jalaliMonthNames = listOf(
    "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
    "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند",
)
private val persianWeekdays = listOf("ش", "ی", "د", "س", "چ", "پ", "ج")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DualCalendarDatePickerDialog(
    initialDateMillis: Long?,
    calendarSystem: CalendarSystem,
    locale: Locale,
    usePersianDigits: Boolean,
    onDismiss: () -> Unit,
    onDateSelected: (Long) -> Unit,
) {
    val initialGregorian = initialDateMillis?.toLocalDate() ?: LocalDate.now()
    var selectedGregorian by remember(initialDateMillis, calendarSystem) { mutableStateOf(initialGregorian) }
    var displayedGregorianMonth by remember(initialDateMillis, calendarSystem) {
        mutableStateOf(YearMonth.from(initialGregorian))
    }
    var displayedJalaliYearMonth by remember(initialDateMillis, calendarSystem) {
        val j = JalaliCalendar.toJalali(initialGregorian)
        mutableStateOf(j.year to j.month)
    }

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { onDateSelected(selectedGregorian.toEpochMillis()) }) {
                Text(stringResource(R.string.ok))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    ) {
        when (calendarSystem) {
            CalendarSystem.GREGORIAN -> GregorianCalendarGrid(
                displayedMonth = displayedGregorianMonth,
                selectedDate = selectedGregorian,
                locale = locale,
                usePersianDigits = usePersianDigits,
                onPrevious = { displayedGregorianMonth = displayedGregorianMonth.minusMonths(1) },
                onNext = { displayedGregorianMonth = displayedGregorianMonth.plusMonths(1) },
                onSelect = { selectedGregorian = it },
            )
            CalendarSystem.JALALI -> JalaliCalendarGrid(
                year = displayedJalaliYearMonth.first,
                month = displayedJalaliYearMonth.second,
                selectedDate = JalaliCalendar.toJalali(selectedGregorian),
                usePersianDigits = usePersianDigits,
                onPrevious = {
                    val (y, m) = displayedJalaliYearMonth
                    displayedJalaliYearMonth = if (m == 1) y - 1 to 12 else y to m - 1
                },
                onNext = {
                    val (y, m) = displayedJalaliYearMonth
                    displayedJalaliYearMonth = if (m == 12) y + 1 to 1 else y to m + 1
                },
                onSelect = { selectedGregorian = JalaliCalendar.toGregorian(it) },
            )
        }
    }
}

@Composable
private fun GregorianCalendarGrid(
    displayedMonth: YearMonth,
    selectedDate: LocalDate,
    locale: Locale,
    usePersianDigits: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSelect: (LocalDate) -> Unit,
) {
    val title = "${displayedMonth.month.getDisplayName(TextStyle.FULL, locale)} ${displayedMonth.year}"
    CalendarHeader(title.withPersianDigits(usePersianDigits), onPrevious, onNext)
    val weekdays = (0..6).map { DayOfWeek.MONDAY.plus(it.toLong()).getDisplayName(TextStyle.NARROW, locale) }
    CalendarBody(
        weekdays = weekdays,
        leadingBlankCount = displayedMonth.atDay(1).dayOfWeek.value - 1,
        daysInMonth = displayedMonth.lengthOfMonth(),
        selectedDay = if (YearMonth.from(selectedDate) == displayedMonth) selectedDate.dayOfMonth else null,
        usePersianDigits = usePersianDigits,
        onDayClick = { onSelect(displayedMonth.atDay(it)) },
    )
}

@Composable
private fun JalaliCalendarGrid(
    year: Int,
    month: Int,
    selectedDate: JalaliDate,
    usePersianDigits: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSelect: (JalaliDate) -> Unit,
) {
    val firstGregorian = JalaliCalendar.toGregorian(JalaliDate(year, month, 1))
    val saturdayBasedIndex = (firstGregorian.dayOfWeek.value + 1) % 7
    CalendarHeader("${jalaliMonthNames[month - 1]} $year".withPersianDigits(usePersianDigits), onPrevious, onNext)
    CalendarBody(
        weekdays = persianWeekdays,
        leadingBlankCount = saturdayBasedIndex,
        daysInMonth = JalaliCalendar.daysInMonth(year, month),
        selectedDay = if (selectedDate.year == year && selectedDate.month == month) selectedDate.day else null,
        usePersianDigits = usePersianDigits,
        onDayClick = { onSelect(JalaliDate(year, month, it)) },
    )
}

@Composable
private fun CalendarHeader(title: String, onPrevious: () -> Unit, onNext: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        IconButton(onClick = onPrevious) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, stringResource(R.string.previous_month)) }
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        IconButton(onClick = onNext) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, stringResource(R.string.next_month)) }
    }
}

@Composable
private fun CalendarBody(
    weekdays: List<String>,
    leadingBlankCount: Int,
    daysInMonth: Int,
    selectedDay: Int?,
    usePersianDigits: Boolean,
    onDayClick: (Int) -> Unit,
) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)) {
        Row(Modifier.fillMaxWidth()) {
            weekdays.forEach { Text(it, Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center, style = MaterialTheme.typography.labelMedium) }
        }
        val totalCells = ((leadingBlankCount + daysInMonth + 6) / 7) * 7
        repeat(totalCells / 7) { week ->
            Row(Modifier.fillMaxWidth()) {
                repeat(7) { column ->
                    val day = week * 7 + column - leadingBlankCount + 1
                    Box(Modifier.weight(1f).aspectRatio(1f), contentAlignment = Alignment.Center) {
                        if (day in 1..daysInMonth) {
                            val selected = day == selectedDay
                            Surface(
                                shape = MaterialTheme.shapes.extraLarge,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.clickable { onDayClick(day) },
                            ) {
                                Box(Modifier.padding(10.dp), contentAlignment = Alignment.Center) {
                                    Text(day.toString().withPersianDigits(usePersianDigits))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
