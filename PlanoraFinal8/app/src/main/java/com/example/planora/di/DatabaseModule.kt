package com.example.planora.di

import android.content.Context
import androidx.room.Room
import com.example.planora.data.local.AppDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides @Singleton fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "planora.db")
            .addMigrations(AppDatabase.MIGRATION_1_2, AppDatabase.MIGRATION_2_3, AppDatabase.MIGRATION_3_4, AppDatabase.MIGRATION_4_5)
            .build()
    @Provides fun providePlanDao(db: AppDatabase) = db.planDao()
    @Provides fun provideSubtaskDao(db: AppDatabase) = db.subtaskDao()
    @Provides fun provideStudyTopicDao(db: AppDatabase) = db.studyTopicDao()
    @Provides fun provideProjectMilestoneDao(db: AppDatabase) = db.projectMilestoneDao()
    @Provides fun providePersonalGoalDao(db: AppDatabase) = db.personalGoalDao()
    @Provides fun provideProgressDao(db: AppDatabase) = db.progressDao()
    @Provides fun providePhase8Dao(db: AppDatabase) = db.phase8Dao()
}
