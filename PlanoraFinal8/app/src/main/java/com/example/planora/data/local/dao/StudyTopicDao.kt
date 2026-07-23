package com.example.planora.data.local.dao

import androidx.room.*
import com.example.planora.data.local.entity.StudyTopicEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyTopicDao {
    @Insert(onConflict = OnConflictStrategy.ABORT) suspend fun insert(item: StudyTopicEntity): Long
    @Update suspend fun update(item: StudyTopicEntity)
    @Delete suspend fun delete(item: StudyTopicEntity)
    @Query("SELECT * FROM study_topics WHERE planId = :planId ORDER BY position, id") fun observeForPlan(planId: Long): Flow<List<StudyTopicEntity>>
}
