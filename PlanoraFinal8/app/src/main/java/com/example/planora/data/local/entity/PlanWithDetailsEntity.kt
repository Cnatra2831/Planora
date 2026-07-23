package com.example.planora.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation

data class PlanWithDetailsEntity(
    @Embedded val plan: PlanEntity,
    @Relation(parentColumn = "id", entityColumn = "planId") val subtasks: List<SubtaskEntity>,
    @Relation(parentColumn = "id", entityColumn = "planId") val studyTopics: List<StudyTopicEntity>,
    @Relation(parentColumn = "id", entityColumn = "planId") val projectMilestones: List<ProjectMilestoneEntity>,
    @Relation(parentColumn = "id", entityColumn = "planId") val personalGoals: List<PersonalGoalEntity>,
)
