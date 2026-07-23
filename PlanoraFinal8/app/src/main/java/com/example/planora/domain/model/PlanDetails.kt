package com.example.planora.domain.model

data class PlanDetails(
    val plan: Plan,
    val subtasks: List<Subtask> = emptyList(),
    val studyTopics: List<StudyTopic> = emptyList(),
    val projectMilestones: List<ProjectMilestone> = emptyList(),
    val personalGoals: List<PersonalGoal> = emptyList(),
)
