package com.example.planora.domain.settings

enum class ReminderAdvance(val minutes: Long) {
    AT_TIME(0),
    FIFTEEN_MINUTES(15),
    ONE_HOUR(60),
    ONE_DAY(1_440),
    THREE_DAYS(4_320),
}
