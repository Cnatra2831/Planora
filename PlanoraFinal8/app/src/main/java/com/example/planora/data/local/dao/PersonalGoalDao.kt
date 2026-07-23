package com.example.planora.data.local.dao

import androidx.room.*
import com.example.planora.data.local.entity.PersonalGoalEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PersonalGoalDao {
    @Insert(onConflict = OnConflictStrategy.ABORT) suspend fun insert(item: PersonalGoalEntity): Long
    @Update suspend fun update(item: PersonalGoalEntity)
    @Delete suspend fun delete(item: PersonalGoalEntity)
    @Query("SELECT * FROM personal_goals WHERE planId = :planId ORDER BY position, id") fun observeForPlan(planId: Long): Flow<List<PersonalGoalEntity>>
}
