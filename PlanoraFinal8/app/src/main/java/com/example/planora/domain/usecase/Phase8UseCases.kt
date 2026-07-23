package com.example.planora.domain.usecase
import com.example.planora.domain.model.*
import com.example.planora.domain.repository.Phase8Repository
import java.time.LocalDate
import javax.inject.Inject
class StartFocusSessionUseCase @Inject constructor(private val r:Phase8Repository){suspend operator fun invoke(planId:Long,minutes:Int)=r.logFocusSession(FocusSession(planId=planId,startedAtEpochMillis=System.currentTimeMillis(),durationMinutes=minutes.coerceIn(1,180),completed=true))}
class ToggleHabitTodayUseCase @Inject constructor(private val r:Phase8Repository){suspend operator fun invoke(habitId:Long,completed:Boolean)=r.setHabitCheckIn(habitId,LocalDate.now().toEpochDay(),completed)}
class MoveKanbanCardUseCase @Inject constructor(private val r:Phase8Repository){suspend operator fun invoke(id:Long,column:KanbanColumn,position:Int)=r.moveKanbanCard(id,column,position)}
class ArchivePlanUseCase @Inject constructor(private val r:Phase8Repository){suspend operator fun invoke(id:Long,archived:Boolean=true)=r.archivePlan(id,archived)}
class HabitStreakUseCase @Inject constructor(){operator fun invoke(checkIns:List<HabitCheckIn>,today:Long=LocalDate.now().toEpochDay()):HabitStats{val days=checkIns.filter{it.completed}.map{it.epochDay}.toSet();var current=0;var d=today;while(d in days){current++;d--};var longest=0;var run=0;var prev:Long?=null;for(day in days.sorted()){run=if(prev!=null&&day==prev+1)run+1 else 1;longest=maxOf(longest,run);prev=day};return HabitStats(current,longest)}}
