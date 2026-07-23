package com.example.planora.domain.model

enum class RecurrenceFrequency { NONE, DAILY, WEEKLY, CUSTOM }
enum class KanbanColumn { TODO, DOING, DONE }
enum class HabitFrequency { DAILY, WEEKDAYS, CUSTOM }
enum class HolidayCalendar { IRANIAN, INTERNATIONAL }

data class FocusSession(val id: Long = 0, val planId: Long, val startedAtEpochMillis: Long, val durationMinutes: Int, val completed: Boolean)
data class Habit(val id: Long = 0, val linkedPlanId: Long? = null, val title: String, val frequency: HabitFrequency = HabitFrequency.DAILY, val customDaysCsv: String = "", val archived: Boolean = false)
data class HabitCheckIn(val id: Long = 0, val habitId: Long, val epochDay: Long, val completed: Boolean = true)
data class KanbanCard(val id: Long = 0, val planId: Long, val title: String, val description: String = "", val column: KanbanColumn = KanbanColumn.TODO, val position: Int = 0, val dueDateEpochMillis: Long? = null)
data class RecurrenceRule(val id: Long = 0, val planId: Long? = null, val subtaskId: Long? = null, val frequency: RecurrenceFrequency, val interval: Int = 1, val daysOfWeekCsv: String = "", val nextOccurrenceEpochMillis: Long)
data class PlanTemplate(val id: Long = 0, val title: String, val description: String = "", val type: PlanType, val cadence: TargetPeriod, val payloadJson: String, val createdAtEpochMillis: Long = System.currentTimeMillis())
data class Holiday(val epochDay: Long, val calendar: HolidayCalendar, val englishName: String, val persianName: String)
data class FocusSummary(val totalMinutes: Int, val sessions: Int)
data class HabitStats(val currentStreak: Int, val longestStreak: Int)
