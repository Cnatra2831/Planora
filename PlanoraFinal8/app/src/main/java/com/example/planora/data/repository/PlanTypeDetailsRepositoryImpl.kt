package com.example.planora.data.repository

import com.example.planora.data.local.dao.*
import com.example.planora.data.mapper.*
import com.example.planora.domain.model.*
import com.example.planora.domain.repository.PlanTypeDetailsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class PlanTypeDetailsRepositoryImpl @Inject constructor(
    private val studyDao: StudyTopicDao,
    private val milestoneDao: ProjectMilestoneDao,
    private val goalDao: PersonalGoalDao,
) : PlanTypeDetailsRepository {
    override fun observeStudyTopics(planId: Long): Flow<List<StudyTopic>> = studyDao.observeForPlan(planId).map { list -> list.map { it.toDomain() } }
    override suspend fun addStudyTopic(item: StudyTopic) = studyDao.insert(item.toEntity())
    override suspend fun updateStudyTopic(item: StudyTopic) = studyDao.update(item.toEntity())
    override suspend fun deleteStudyTopic(item: StudyTopic) = studyDao.delete(item.toEntity())
    override fun observeProjectMilestones(planId: Long): Flow<List<ProjectMilestone>> = milestoneDao.observeForPlan(planId).map { list -> list.map { it.toDomain() } }
    override suspend fun addProjectMilestone(item: ProjectMilestone) = milestoneDao.insert(item.toEntity())
    override suspend fun updateProjectMilestone(item: ProjectMilestone) = milestoneDao.update(item.toEntity())
    override suspend fun deleteProjectMilestone(item: ProjectMilestone) = milestoneDao.delete(item.toEntity())
    override fun observePersonalGoals(planId: Long): Flow<List<PersonalGoal>> = goalDao.observeForPlan(planId).map { list -> list.map { it.toDomain() } }
    override suspend fun addPersonalGoal(item: PersonalGoal) = goalDao.insert(item.toEntity())
    override suspend fun updatePersonalGoal(item: PersonalGoal) = goalDao.update(item.toEntity())
    override suspend fun deletePersonalGoal(item: PersonalGoal) = goalDao.delete(item.toEntity())
}
