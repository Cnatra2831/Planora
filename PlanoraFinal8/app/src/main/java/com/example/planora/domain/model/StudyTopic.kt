package com.example.planora.domain.model

data class StudyTopic(
    val id: Long = 0,
    val planId: Long,
    val subject: String,
    val topic: String,
    val notes: String = "",
    val position: Int = 0,
)
