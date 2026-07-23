package com.example.planora.data.local.entity

import androidx.room.*
import com.example.planora.domain.model.*

@Entity(tableName="focus_sessions", foreignKeys=[ForeignKey(entity=PlanEntity::class,parentColumns=["id"],childColumns=["planId"],onDelete=ForeignKey.CASCADE)], indices=[Index("planId"),Index("startedAtEpochMillis")])
data class FocusSessionEntity(@PrimaryKey(autoGenerate=true) val id:Long=0,val planId:Long,val startedAtEpochMillis:Long,val durationMinutes:Int,val completed:Boolean)

@Entity(tableName="habits", foreignKeys=[ForeignKey(entity=PlanEntity::class,parentColumns=["id"],childColumns=["linkedPlanId"],onDelete=ForeignKey.SET_NULL)], indices=[Index("linkedPlanId")])
data class HabitEntity(@PrimaryKey(autoGenerate=true) val id:Long=0,val linkedPlanId:Long?,val title:String,val frequency:HabitFrequency,val customDaysCsv:String,val archived:Boolean=false)

@Entity(tableName="habit_check_ins", foreignKeys=[ForeignKey(entity=HabitEntity::class,parentColumns=["id"],childColumns=["habitId"],onDelete=ForeignKey.CASCADE)], indices=[Index(value=["habitId","epochDay"],unique=true),Index("epochDay")])
data class HabitCheckInEntity(@PrimaryKey(autoGenerate=true) val id:Long=0,val habitId:Long,val epochDay:Long,val completed:Boolean=true)

@Entity(tableName="kanban_cards", foreignKeys=[ForeignKey(entity=PlanEntity::class,parentColumns=["id"],childColumns=["planId"],onDelete=ForeignKey.CASCADE)], indices=[Index("planId"),Index(value=["planId","column","position"])])
data class KanbanCardEntity(@PrimaryKey(autoGenerate=true) val id:Long=0,val planId:Long,val title:String,val description:String,val column:KanbanColumn,val position:Int,val dueDateEpochMillis:Long?)

@Entity(tableName="recurrence_rules", foreignKeys=[ForeignKey(entity=PlanEntity::class,parentColumns=["id"],childColumns=["planId"],onDelete=ForeignKey.CASCADE),ForeignKey(entity=SubtaskEntity::class,parentColumns=["id"],childColumns=["subtaskId"],onDelete=ForeignKey.CASCADE)], indices=[Index("planId"),Index("subtaskId"),Index("nextOccurrenceEpochMillis")])
data class RecurrenceRuleEntity(@PrimaryKey(autoGenerate=true) val id:Long=0,val planId:Long?,val subtaskId:Long?,val frequency:RecurrenceFrequency,val interval:Int,val daysOfWeekCsv:String,val nextOccurrenceEpochMillis:Long)

@Entity(tableName="plan_templates")
data class PlanTemplateEntity(@PrimaryKey(autoGenerate=true) val id:Long=0,val title:String,val description:String,val type:PlanType,val cadence:TargetPeriod,val payloadJson:String,val createdAtEpochMillis:Long)
