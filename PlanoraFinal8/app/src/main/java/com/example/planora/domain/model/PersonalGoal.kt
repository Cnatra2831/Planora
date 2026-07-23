package com.example.planora.domain.model

data class PersonalGoal(
    val id: Long = 0,
    val planId: Long,
    val title: String,
    val notes: String = "",
    val isCompleted: Boolean = false,
    val position: Int = 0,
)
