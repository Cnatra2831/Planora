package com.example.planora.data.local.entity

import androidx.room.*
import com.example.planora.domain.model.TargetPeriod

@Entity(tableName="goal_definitions",foreignKeys=[ForeignKey(entity=PlanEntity::class,parentColumns=["id"],childColumns=["planId"],onDelete=ForeignKey.CASCADE)],indices=[Index(value=["planId"],unique=true)])
data class GoalDefinitionEntity(@PrimaryKey(autoGenerate=true) val id:Long=0,val planId:Long,val targetAmount:Int,val unitLabel:String,val period:TargetPeriod,val createdAtEpochMillis:Long,val updatedAtEpochMillis:Long)
@Entity(tableName="progress_logs",foreignKeys=[ForeignKey(entity=PlanEntity::class,parentColumns=["id"],childColumns=["planId"],onDelete=ForeignKey.CASCADE)],indices=[Index(value=["planId"]),Index(value=["planId","dateEpochDay"],unique=true),Index(value=["dateEpochDay"])])
data class ProgressLogEntity(@PrimaryKey(autoGenerate=true) val id:Long=0,val planId:Long,val dateEpochDay:Long,val targetSnapshot:Int,val actualDone:Int,val updatedAtEpochMillis:Long)
