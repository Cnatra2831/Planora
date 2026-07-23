package com.example.planora.domain.repository

import com.example.planora.domain.model.*
import kotlinx.coroutines.flow.Flow

interface Phase8Repository {
 fun observeFocusSessions(planId:Long):Flow<List<FocusSession>>
 suspend fun logFocusSession(session:FocusSession):Long
 fun observeHabits():Flow<List<Habit>>
 suspend fun addHabit(habit:Habit):Long
 suspend fun setHabitCheckIn(habitId:Long,epochDay:Long,completed:Boolean)
 fun observeHabitCheckIns(habitId:Long):Flow<List<HabitCheckIn>>
 fun observeKanban(planId:Long):Flow<List<KanbanCard>>
 suspend fun addKanbanCard(card:KanbanCard):Long
 suspend fun moveKanbanCard(id:Long,column:KanbanColumn,position:Int)
 suspend fun saveRecurrence(rule:RecurrenceRule):Long
 suspend fun materializeDueRecurrences(now:Long)
 fun observeTemplates():Flow<List<PlanTemplate>>
 suspend fun saveTemplate(template:PlanTemplate):Long
 suspend fun archivePlan(planId:Long,archived:Boolean)
 suspend fun exportJson():String
 suspend fun importJson(json:String)
}
