package com.example.planora.data.local.dao

import androidx.room.*
import com.example.planora.data.local.entity.*
import com.example.planora.domain.model.KanbanColumn
import kotlinx.coroutines.flow.Flow

@Dao interface Phase8Dao {
 @Insert suspend fun insertFocus(entity: FocusSessionEntity):Long
 @Query("SELECT * FROM focus_sessions WHERE planId=:planId ORDER BY startedAtEpochMillis DESC") fun observeFocus(planId:Long):Flow<List<FocusSessionEntity>>
 @Insert suspend fun insertHabit(entity:HabitEntity):Long
 @Update suspend fun updateHabit(entity:HabitEntity)
 @Query("SELECT * FROM habits WHERE archived=0 ORDER BY id DESC") fun observeHabits():Flow<List<HabitEntity>>
 @Insert(onConflict=OnConflictStrategy.REPLACE) suspend fun upsertCheckIn(entity:HabitCheckInEntity):Long
 @Query("DELETE FROM habit_check_ins WHERE habitId=:habitId AND epochDay=:day") suspend fun removeCheckIn(habitId:Long,day:Long)
 @Query("SELECT * FROM habit_check_ins WHERE habitId=:habitId ORDER BY epochDay") fun observeCheckIns(habitId:Long):Flow<List<HabitCheckInEntity>>
 @Insert suspend fun insertCard(entity:KanbanCardEntity):Long
 @Update suspend fun updateCard(entity:KanbanCardEntity)
 @Delete suspend fun deleteCard(entity:KanbanCardEntity)
 @Query("SELECT * FROM kanban_cards WHERE planId=:planId ORDER BY column, position") fun observeCards(planId:Long):Flow<List<KanbanCardEntity>>
 @Query("UPDATE kanban_cards SET `column`=:column, position=:position WHERE id=:id") suspend fun moveCard(id:Long,column:KanbanColumn,position:Int)
 @Insert(onConflict=OnConflictStrategy.REPLACE) suspend fun upsertRule(entity:RecurrenceRuleEntity):Long
 @Query("SELECT * FROM recurrence_rules WHERE nextOccurrenceEpochMillis<=:until") suspend fun dueRules(until:Long):List<RecurrenceRuleEntity>
 @Query("UPDATE recurrence_rules SET nextOccurrenceEpochMillis=:next WHERE id=:id") suspend fun updateNext(id:Long,next:Long)
 @Insert suspend fun insertTemplate(entity:PlanTemplateEntity):Long
 @Delete suspend fun deleteTemplate(entity:PlanTemplateEntity)
 @Query("SELECT * FROM plan_templates ORDER BY createdAtEpochMillis DESC") fun observeTemplates():Flow<List<PlanTemplateEntity>>
 @Query("SELECT * FROM focus_sessions") suspend fun allFocus():List<FocusSessionEntity>
 @Query("SELECT * FROM habits") suspend fun allHabits():List<HabitEntity>
 @Query("SELECT * FROM habit_check_ins") suspend fun allCheckIns():List<HabitCheckInEntity>
 @Query("SELECT * FROM kanban_cards") suspend fun allCards():List<KanbanCardEntity>
 @Query("SELECT * FROM recurrence_rules") suspend fun allRules():List<RecurrenceRuleEntity>
 @Query("SELECT * FROM plan_templates") suspend fun allTemplates():List<PlanTemplateEntity>
}
