package com.example.planora.util

import com.example.planora.calendar.JalaliCalendar
import com.example.planora.domain.settings.CalendarSystem
import com.example.planora.localization.withPersianDigits
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val persianMonths = listOf(
    "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
    "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند",
)

fun Long.toLocalDate(): LocalDate = Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault()).toLocalDate()

fun LocalDate.toEpochMillis(): Long = atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

fun Long?.formatDate(
    locale: Locale,
    usePersianDigits: Boolean,
    notSet: String,
    calendarSystem: CalendarSystem,
): String {
    val value = this ?: return notSet
    val localDate = value.toLocalDate()
    val result = when (calendarSystem) {
        CalendarSystem.GREGORIAN -> localDate.format(DateTimeFormatter.ofPattern("MMM d, yyyy", locale))
        CalendarSystem.JALALI -> {
            val jalali = JalaliCalendar.toJalali(localDate)
            "${jalali.day} ${persianMonths[jalali.month - 1]} ${jalali.year}"
        }
    }
    return result.withPersianDigits(usePersianDigits)
}
