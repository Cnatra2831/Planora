package com.example.planora.domain.model

data class GoalDefinition(val id:Long=0,val planId:Long,val targetAmount:Int,val unitLabel:String,val period:TargetPeriod,val createdAtEpochMillis:Long=System.currentTimeMillis(),val updatedAtEpochMillis:Long=System.currentTimeMillis())
data class ProgressLog(val id:Long=0,val planId:Long,val dateEpochDay:Long,val targetSnapshot:Int,val actualDone:Int,val updatedAtEpochMillis:Long=System.currentTimeMillis())
data class DayProgress(val epochDay:Long,val target:Int,val actual:Int){ val rate:Double get()=if(target<=0)0.0 else actual.toDouble()/target; val met:Boolean get()=target>0&&actual>=target }
data class PeriodStats(val startEpochDay:Long,val endEpochDay:Long,val totalActual:Int,val totalTarget:Int,val metDays:Int,val trackedDays:Int,val completionRate:Double,val currentStreak:Int,val longestStreak:Int,val trendPercent:Double?)
data class MonthStat(val year:Int,val month:Int,val totalActual:Int,val completionRate:Double,val metDays:Int,val trackedDays:Int)
data class PlanInsight(val plan:Plan,val goal:GoalDefinition?,val stats:PeriodStats,val days:List<DayProgress>,val months:List<MonthStat>)
