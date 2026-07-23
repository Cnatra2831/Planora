package com.example.planora.di

import com.example.planora.data.repository.PlanRepositoryImpl
import com.example.planora.data.repository.PlanTypeDetailsRepositoryImpl
import com.example.planora.data.repository.SubtaskRepositoryImpl
import com.example.planora.data.repository.ProgressRepositoryImpl
import com.example.planora.data.repository.Phase8RepositoryImpl
import com.example.planora.data.settings.SettingsRepositoryImpl
import com.example.planora.data.reminder.WorkManagerReminderScheduler
import com.example.planora.domain.reminder.ReminderScheduler
import com.example.planora.domain.repository.PlanRepository
import com.example.planora.domain.repository.PlanTypeDetailsRepository
import com.example.planora.domain.repository.SubtaskRepository
import com.example.planora.domain.repository.ProgressRepository
import com.example.planora.domain.repository.Phase8Repository
import com.example.planora.domain.settings.SettingsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds @Singleton abstract fun bindPlanRepository(impl: PlanRepositoryImpl): PlanRepository
    @Binds @Singleton abstract fun bindSubtaskRepository(impl: SubtaskRepositoryImpl): SubtaskRepository
    @Binds @Singleton abstract fun bindPlanTypeDetailsRepository(impl: PlanTypeDetailsRepositoryImpl): PlanTypeDetailsRepository
    @Binds @Singleton abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository
    @Binds @Singleton abstract fun bindProgressRepository(impl: ProgressRepositoryImpl): ProgressRepository
    @Binds @Singleton abstract fun bindPhase8Repository(impl: Phase8RepositoryImpl): Phase8Repository
    @Binds @Singleton abstract fun bindReminderScheduler(impl: WorkManagerReminderScheduler): ReminderScheduler
}
