package com.example.planora.data.local.converter

import androidx.room.TypeConverter
import com.example.planora.domain.model.PlanType
import com.example.planora.domain.model.Priority
import com.example.planora.domain.model.TargetPeriod
import com.example.planora.domain.model.*

class RoomConverters {
    @TypeConverter fun planTypeToString(value: PlanType): String = value.name
    @TypeConverter fun stringToPlanType(value: String): PlanType = PlanType.valueOf(value)
    @TypeConverter fun priorityToString(value: Priority): String = value.name
    @TypeConverter fun stringToPriority(value: String): Priority = Priority.valueOf(value)
    @TypeConverter fun targetPeriodToString(value: TargetPeriod): String = value.name
    @TypeConverter fun stringToTargetPeriod(value: String): TargetPeriod = TargetPeriod.valueOf(value)
    @TypeConverter fun habitFrequencyToString(value: HabitFrequency)=value.name
    @TypeConverter fun stringToHabitFrequency(value:String)=HabitFrequency.valueOf(value)
    @TypeConverter fun kanbanColumnToString(value: KanbanColumn)=value.name
    @TypeConverter fun stringToKanbanColumn(value:String)=KanbanColumn.valueOf(value)
    @TypeConverter fun recurrenceToString(value: RecurrenceFrequency)=value.name
    @TypeConverter fun stringToRecurrence(value:String)=RecurrenceFrequency.valueOf(value)
}
