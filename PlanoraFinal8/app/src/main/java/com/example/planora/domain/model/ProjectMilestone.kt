package com.example.planora.domain.model

data class ProjectMilestone(
    val id: Long = 0,
    val planId: Long,
    val title: String,
    val description: String = "",
    val targetDateEpochMillis: Long? = null,
    val isCompleted: Boolean = false,
    val position: Int = 0,
)
