package com.example.planora.data.mapper

import com.example.planora.data.local.entity.*
import com.example.planora.domain.model.*

fun Plan.toEntity() = PlanEntity(id, type, title, description, tags, startDateEpochMillis, dueDateEpochMillis, priority, progress.coerceIn(0, 100), isArchived, createdAtEpochMillis, updatedAtEpochMillis)
fun PlanEntity.toDomain() = Plan(id, type, title, description, tags, startDateEpochMillis, dueDateEpochMillis, priority, progress, isArchived, createdAtEpochMillis, updatedAtEpochMillis)
fun Subtask.toEntity() = SubtaskEntity(id, planId, title, isCompleted, position, dueDateEpochMillis, createdAtEpochMillis)
fun SubtaskEntity.toDomain() = Subtask(id, planId, title, isCompleted, position, dueDateEpochMillis, createdAtEpochMillis)
fun StudyTopic.toEntity() = StudyTopicEntity(id, planId, subject, topic, notes, position)
fun StudyTopicEntity.toDomain() = StudyTopic(id, planId, subject, topic, notes, position)
fun ProjectMilestone.toEntity() = ProjectMilestoneEntity(id, planId, title, description, targetDateEpochMillis, isCompleted, position)
fun ProjectMilestoneEntity.toDomain() = ProjectMilestone(id, planId, title, description, targetDateEpochMillis, isCompleted, position)
fun PersonalGoal.toEntity() = PersonalGoalEntity(id, planId, title, notes, isCompleted, position)
fun PersonalGoalEntity.toDomain() = PersonalGoal(id, planId, title, notes, isCompleted, position)
fun PlanWithDetailsEntity.toDomain() = PlanDetails(plan.toDomain(), subtasks.map { it.toDomain() }, studyTopics.map { it.toDomain() }, projectMilestones.map { it.toDomain() }, personalGoals.map { it.toDomain() })
