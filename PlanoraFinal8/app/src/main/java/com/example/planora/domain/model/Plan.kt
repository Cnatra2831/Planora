package com.example.planora.domain.model

data class Plan(
    val id: Long = 0,
    val type: PlanType,
    val title: String,
    val description: String = "",
    val tags: String = "",
    val startDateEpochMillis: Long? = null,
    val dueDateEpochMillis: Long? = null,
    val priority: Priority = Priority.MEDIUM,
    val progress: Int = 0,
    val isArchived: Boolean = false,
    val createdAtEpochMillis: Long = System.currentTimeMillis(),
    val updatedAtEpochMillis: Long = System.currentTimeMillis(),
    val parentPlanId: Long? = null,
    val archivedAtEpochMillis: Long? = null,
)
