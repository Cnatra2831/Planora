package com.example.planora.calendar

data class JalaliDate(val year: Int, val month: Int, val day: Int) {
    init {
        require(month in 1..12)
        require(day in 1..JalaliCalendar.daysInMonth(year, month))
    }
}
