package com.example.planora.domain.model

data class Subtask(
    val id: Long = 0,
    val planId: Long,
    val title: String,
    val isCompleted: Boolean = false,
    val position: Int = 0,
    val dueDateEpochMillis: Long? = null,
    val createdAtEpochMillis: Long = System.currentTimeMillis(),
)
