package com.example.planora.domain.usecase
import com.example.planora.domain.model.HabitCheckIn
import org.junit.Assert.assertEquals
import org.junit.Test
class Phase8UseCasesTest {
 @Test fun streaksHandleGapsAndCurrentDay(){val stats=HabitStreakUseCase()(listOf(HabitCheckIn(habitId=1,epochDay=10),HabitCheckIn(habitId=1,epochDay=11),HabitCheckIn(habitId=1,epochDay=13),HabitCheckIn(habitId=1,epochDay=14)),14);assertEquals(2,stats.currentStreak);assertEquals(2,stats.longestStreak)}
 @Test fun emptyHistoryHasNoStreak(){assertEquals(0,HabitStreakUseCase()(emptyList(),20).currentStreak)}
}
