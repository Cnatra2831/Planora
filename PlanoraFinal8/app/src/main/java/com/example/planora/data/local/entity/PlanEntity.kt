package com.example.planora.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.planora.domain.model.PlanType
import com.example.planora.domain.model.Priority

@Entity(tableName = "plans", indices = [androidx.room.Index("parentPlanId")])
data class PlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: PlanType,
    val title: String,
    val description: String,
    val tags: String,
    val startDateEpochMillis: Long?,
    val dueDateEpochMillis: Long?,
    val priority: Priority,
    val progress: Int,
    val isArchived: Boolean,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
    val parentPlanId: Long? = null,
    val archivedAtEpochMillis: Long? = null,
)
