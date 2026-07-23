package com.example.planora.domain.usecase

import com.example.planora.domain.model.ProgressLog
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class ProgressAnalyticsTest {
    private val analytics = ProgressAnalytics()

    @Test fun streaks_and_completion_are_derived_from_daily_history() {
        val start = LocalDate.of(2026, 7, 1)
        val logs = listOf(5, 5, 2, 5, 5, 5).mapIndexed { index, actual ->
            ProgressLog(planId = 1, dateEpochDay = start.plusDays(index.toLong()).toEpochDay(), targetSnapshot = 5, actualDone = actual)
        }
        val stats = analytics.stats(logs, start, start.plusDays(5))
        assertEquals(5, stats.metDays)
        assertEquals(3, stats.currentStreak)
        assertEquals(3, stats.longestStreak)
        assertEquals(27, stats.totalActual)
        assertEquals(30, stats.totalTarget)
        assertEquals(.9, stats.completionRate, .0001)
    }

    @Test fun period_trend_compares_equal_length_previous_period() {
        val currentStart = LocalDate.of(2026, 7, 8)
        val logs = buildList {
            repeat(7) { add(ProgressLog(planId=1,dateEpochDay=currentStart.minusDays(7).plusDays(it.toLong()).toEpochDay(),targetSnapshot=10,actualDone=5)) }
            repeat(7) { add(ProgressLog(planId=1,dateEpochDay=currentStart.plusDays(it.toLong()).toEpochDay(),targetSnapshot=10,actualDone=6)) }
        }
        val stats = analytics.stats(logs, currentStart, currentStart.plusDays(6))
        assertEquals(20.0, stats.trendPercent!!, .0001)
    }

    @Test fun yearly_months_always_returns_twelve_buckets() {
        val months = analytics.months(emptyList(), 2026)
        assertEquals(12, months.size)
        assertTrue(months.all { it.completionRate == 0.0 })
    }
}
