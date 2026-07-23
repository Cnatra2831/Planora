package com.example.planora.domain.repository

import com.example.planora.domain.model.*
import kotlinx.coroutines.flow.Flow

interface PlanTypeDetailsRepository {
    fun observeStudyTopics(planId: Long): Flow<List<StudyTopic>>
    suspend fun addStudyTopic(item: StudyTopic): Long
    suspend fun updateStudyTopic(item: StudyTopic)
    suspend fun deleteStudyTopic(item: StudyTopic)
    fun observeProjectMilestones(planId: Long): Flow<List<ProjectMilestone>>
    suspend fun addProjectMilestone(item: ProjectMilestone): Long
    suspend fun updateProjectMilestone(item: ProjectMilestone)
    suspend fun deleteProjectMilestone(item: ProjectMilestone)
    fun observePersonalGoals(planId: Long): Flow<List<PersonalGoal>>
    suspend fun addPersonalGoal(item: PersonalGoal): Long
    suspend fun updatePersonalGoal(item: PersonalGoal)
    suspend fun deletePersonalGoal(item: PersonalGoal)
}
