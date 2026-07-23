package com.example.planora.data.repository

import androidx.room.withTransaction
import com.example.planora.data.local.AppDatabase
import com.example.planora.data.local.dao.Phase8Dao
import com.example.planora.data.local.entity.*
import com.example.planora.domain.model.*
import com.example.planora.domain.repository.Phase8Repository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.time.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton class Phase8RepositoryImpl @Inject constructor(private val db:AppDatabase,private val dao:Phase8Dao):Phase8Repository {
 override fun observeFocusSessions(planId:Long)=dao.observeFocus(planId).map{it.map{e->FocusSession(e.id,e.planId,e.startedAtEpochMillis,e.durationMinutes,e.completed)}}
 override suspend fun logFocusSession(session:FocusSession)=dao.insertFocus(FocusSessionEntity(session.id,session.planId,session.startedAtEpochMillis,session.durationMinutes,session.completed))
 override fun observeHabits()=dao.observeHabits().map{it.map{e->Habit(e.id,e.linkedPlanId,e.title,e.frequency,e.customDaysCsv,e.archived)}}
 override suspend fun addHabit(habit:Habit)=dao.insertHabit(HabitEntity(habit.id,habit.linkedPlanId,habit.title,habit.frequency,habit.customDaysCsv,habit.archived))
 override suspend fun setHabitCheckIn(habitId:Long,epochDay:Long,completed:Boolean){if(completed) dao.upsertCheckIn(HabitCheckInEntity(habitId=habitId,epochDay=epochDay)) else dao.removeCheckIn(habitId,epochDay)}
 override fun observeHabitCheckIns(habitId:Long)=dao.observeCheckIns(habitId).map{it.map{e->HabitCheckIn(e.id,e.habitId,e.epochDay,e.completed)}}
 override fun observeKanban(planId:Long)=dao.observeCards(planId).map{it.map{e->KanbanCard(e.id,e.planId,e.title,e.description,e.column,e.position,e.dueDateEpochMillis)}}
 override suspend fun addKanbanCard(card:KanbanCard)=dao.insertCard(KanbanCardEntity(card.id,card.planId,card.title,card.description,card.column,card.position,card.dueDateEpochMillis))
 override suspend fun moveKanbanCard(id:Long,column:KanbanColumn,position:Int)=dao.moveCard(id,column,position)
 override suspend fun saveRecurrence(rule:RecurrenceRule)=dao.upsertRule(RecurrenceRuleEntity(rule.id,rule.planId,rule.subtaskId,rule.frequency,rule.interval.coerceAtLeast(1),rule.daysOfWeekCsv,rule.nextOccurrenceEpochMillis))
 override suspend fun materializeDueRecurrences(now:Long){ db.withTransaction { dao.dueRules(now).forEach { r ->
   val current=Instant.ofEpochMilli(r.nextOccurrenceEpochMillis).atZone(ZoneId.systemDefault())
   val next=when(r.frequency){RecurrenceFrequency.DAILY->current.plusDays(r.interval.toLong());RecurrenceFrequency.WEEKLY->current.plusWeeks(r.interval.toLong());RecurrenceFrequency.CUSTOM->current.plusDays(r.interval.toLong());else->current.plusYears(100)}
   r.planId?.let { id -> db.planDao().getById(id)?.let { source ->
      val duration=(source.dueDateEpochMillis?:source.startDateEpochMillis?:r.nextOccurrenceEpochMillis)-(source.startDateEpochMillis?:r.nextOccurrenceEpochMillis)
      db.planDao().insert(source.copy(id=0,startDateEpochMillis=r.nextOccurrenceEpochMillis,dueDateEpochMillis=r.nextOccurrenceEpochMillis+duration,createdAtEpochMillis=now,updatedAtEpochMillis=now,isArchived=false,archivedAtEpochMillis=null))
   } }
   r.subtaskId?.let { id -> db.subtaskDao().getById(id)?.let { source -> db.subtaskDao().insert(source.copy(id=0,dueDateEpochMillis=r.nextOccurrenceEpochMillis,isCompleted=false)) } }
   dao.updateNext(r.id,next.toInstant().toEpochMilli())
 } } }
 override fun observeTemplates()=dao.observeTemplates().map{it.map{e->PlanTemplate(e.id,e.title,e.description,e.type,e.cadence,e.payloadJson,e.createdAtEpochMillis)}}
 override suspend fun saveTemplate(template:PlanTemplate)=dao.insertTemplate(PlanTemplateEntity(template.id,template.title,template.description,template.type,template.cadence,template.payloadJson,template.createdAtEpochMillis))
 override suspend fun archivePlan(planId:Long,archived:Boolean){db.planDao().setArchived(planId,archived,if(archived) System.currentTimeMillis() else null)}
 override suspend fun exportJson():String { val root=JSONObject().put("formatVersion",1)
  fun arr(items:List<JSONObject>)=JSONArray().also{a->items.forEach { item -> a.put(item) }}
  root.put("plans",arr(db.planDao().getAllIncludingArchived().map{e->JSONObject().put("id",e.id).put("type",e.type.name).put("title",e.title).put("description",e.description).put("tags",e.tags).put("start",e.startDateEpochMillis).put("due",e.dueDateEpochMillis).put("priority",e.priority.name).put("progress",e.progress).put("archived",e.isArchived).put("parentId",e.parentPlanId)}))
  root.put("habits",arr(dao.allHabits().map{e->JSONObject().put("id",e.id).put("linkedPlanId",e.linkedPlanId).put("title",e.title).put("frequency",e.frequency.name).put("customDays",e.customDaysCsv)}))
  root.put("focusSessions",arr(dao.allFocus().map{e->JSONObject().put("id",e.id).put("planId",e.planId).put("startedAt",e.startedAtEpochMillis).put("minutes",e.durationMinutes).put("completed",e.completed)}))
  return root.toString(2)
 }
 override suspend fun importJson(json:String){ val root=JSONObject(json); require(root.optInt("formatVersion")==1){"Unsupported backup format"}; db.withTransaction {
   val plans=root.optJSONArray("plans")?:JSONArray(); for(i in 0 until plans.length()){val o=plans.getJSONObject(i); db.planDao().insert(PlanEntity(type=PlanType.valueOf(o.getString("type")),title=o.getString("title"),description=o.optString("description"),tags=o.optString("tags"),startDateEpochMillis=o.optLongOrNull("start"),dueDateEpochMillis=o.optLongOrNull("due"),priority=Priority.valueOf(o.getString("priority")),progress=o.optInt("progress"),isArchived=o.optBoolean("archived"),createdAtEpochMillis=System.currentTimeMillis(),updatedAtEpochMillis=System.currentTimeMillis(),parentPlanId=o.optLongOrNull("parentId"))) }
 } }
 private fun JSONObject.optLongOrNull(name:String):Long?=if(isNull(name)||!has(name)) null else getLong(name)
}
