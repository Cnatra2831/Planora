package com.example.planora.calendar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class JalaliCalendarTest {
    @Test
    fun nowruz_1403_converts_both_directions() {
        val gregorian = LocalDate.of(2024, 3, 20)
        val jalali = JalaliDate(1403, 1, 1)
        assertEquals(jalali, JalaliCalendar.toJalali(gregorian))
        assertEquals(gregorian, JalaliCalendar.toGregorian(jalali))
    }

    @Test
    fun jalali_year_boundary_is_correct() {
        assertEquals(JalaliDate(1402, 12, 29), JalaliCalendar.toJalali(LocalDate.of(2024, 3, 19)))
        assertEquals(JalaliDate(1403, 1, 1), JalaliCalendar.toJalali(LocalDate.of(2024, 3, 20)))
    }

    @Test
    fun gregorian_leap_day_round_trips() {
        val leapDay = LocalDate.of(2024, 2, 29)
        val jalali = JalaliCalendar.toJalali(leapDay)
        assertEquals(JalaliDate(1402, 12, 10), jalali)
        assertEquals(leapDay, JalaliCalendar.toGregorian(jalali))
    }

    @Test
    fun jalali_leap_year_allows_esfand_30() {
        assertTrue(JalaliCalendar.isLeapYear(1399))
        assertEquals(30, JalaliCalendar.daysInMonth(1399, 12))
        assertEquals(LocalDate.of(2021, 3, 20), JalaliCalendar.toGregorian(JalaliDate(1399, 12, 30)))
    }

    @Test
    fun common_jalali_year_has_29_days_in_esfand() {
        assertFalse(JalaliCalendar.isLeapYear(1400))
        assertEquals(29, JalaliCalendar.daysInMonth(1400, 12))
    }

    @Test
    fun month_end_boundaries_round_trip() {
        val cases = listOf(
            JalaliDate(1402, 1, 31),
            JalaliDate(1402, 2, 1),
            JalaliDate(1402, 6, 31),
            JalaliDate(1402, 7, 1),
            JalaliDate(1402, 11, 30),
            JalaliDate(1402, 12, 1),
        )
        cases.forEach { date -> assertEquals(date, JalaliCalendar.toJalali(JalaliCalendar.toGregorian(date))) }
    }

    @Test
    fun gregorian_year_boundaries_round_trip() {
        listOf(
            LocalDate.of(1999, 12, 31),
            LocalDate.of(2000, 1, 1),
            LocalDate.of(2000, 2, 29),
            LocalDate.of(2023, 12, 31),
            LocalDate.of(2024, 1, 1),
        ).forEach { date -> assertEquals(date, JalaliCalendar.toGregorian(JalaliCalendar.toJalali(date))) }
    }
}
