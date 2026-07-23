package com.example.planora.domain.usecase

import com.example.planora.domain.model.DayProgress
import com.example.planora.domain.model.MonthStat
import com.example.planora.domain.model.PeriodStats
import com.example.planora.domain.model.ProgressLog
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import javax.inject.Inject

class ProgressAnalytics @Inject constructor() {
    fun stats(logs: List<ProgressLog>, start: LocalDate, end: LocalDate): PeriodStats {
        require(!end.isBefore(start)) { "End date must not be before start date" }

        val logsByDay = logs.associateBy { it.dateEpochDay }
        val days = generateSequence(start) { current ->
            if (current < end) current.plusDays(1) else null
        }.map { date ->
            logsByDay[date.toEpochDay()]?.let { log ->
                DayProgress(log.dateEpochDay, log.targetSnapshot, log.actualDone)
            } ?: DayProgress(date.toEpochDay(), 0, 0)
        }.toList()

        val trackedDays = days.filter { it.target > 0 }
        val metDays = trackedDays.count { it.met }
        val totalActual = trackedDays.sumOf { it.actual }
        val totalTarget = trackedDays.sumOf { it.target }
        val completionRate = if (totalTarget == 0) 0.0 else totalActual.toDouble() / totalTarget
        val (currentStreak, longestStreak) = streaks(days)

        val periodLength = ChronoUnit.DAYS.between(start, end) + 1
        val previousStart = start.minusDays(periodLength)
        val previousEnd = start.minusDays(1)
        val previousLogs = logs.filter {
            it.dateEpochDay in previousStart.toEpochDay()..previousEnd.toEpochDay()
        }
        val previousTarget = previousLogs.sumOf { it.targetSnapshot }
        val previousRate = if (previousTarget == 0) {
            0.0
        } else {
            previousLogs.sumOf { it.actualDone }.toDouble() / previousTarget
        }
        val trendPercent = if (previousRate == 0.0) {
            null
        } else {
            (completionRate - previousRate) / previousRate * 100
        }

        return PeriodStats(
            startEpochDay = start.toEpochDay(),
            endEpochDay = end.toEpochDay(),
            totalActual = totalActual,
            totalTarget = totalTarget,
            metDays = metDays,
            trackedDays = trackedDays.size,
            completionRate = completionRate.coerceAtMost(9.99),
            currentStreak = currentStreak,
            longestStreak = longestStreak,
            trendPercent = trendPercent,
        )
    }

    private fun streaks(days: List<DayProgress>): Pair<Int, Int> {
        var running = 0
        var longest = 0
        for (day in days) {
            if (day.met) {
                running++
                longest = maxOf(longest, running)
            } else {
                running = 0
            }
        }

        var current = 0
        for (day in days.asReversed()) {
            if (day.met) current++ else break
        }
        return current to longest
    }

    fun months(logs: List<ProgressLog>, year: Int): List<MonthStat> =
        (1..12).map { month ->
            val start = LocalDate.of(year, month, 1)
            val end = start.withDayOfMonth(start.lengthOfMonth())
            val stats = stats(logs, start, end)
            MonthStat(
                year = year,
                month = month,
                totalActual = stats.totalActual,
                completionRate = stats.completionRate,
                metDays = stats.metDays,
                trackedDays = stats.trackedDays,
            )
        }
}
