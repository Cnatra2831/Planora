package com.example.planora.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.planora.data.local.converter.RoomConverters
import com.example.planora.data.local.dao.*
import com.example.planora.data.local.entity.*

@Database(
    entities = [PlanEntity::class, SubtaskEntity::class, StudyTopicEntity::class, ProjectMilestoneEntity::class, PersonalGoalEntity::class, GoalDefinitionEntity::class, ProgressLogEntity::class, FocusSessionEntity::class, HabitEntity::class, HabitCheckInEntity::class, KanbanCardEntity::class, RecurrenceRuleEntity::class, PlanTemplateEntity::class],
    version = 5,
    exportSchema = true,
)
@TypeConverters(RoomConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun planDao(): PlanDao
    abstract fun subtaskDao(): SubtaskDao
    abstract fun studyTopicDao(): StudyTopicDao
    abstract fun projectMilestoneDao(): ProjectMilestoneDao
    abstract fun personalGoalDao(): PersonalGoalDao
    abstract fun progressDao(): ProgressDao
    abstract fun phase8Dao(): Phase8Dao

    companion object {
        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE plans ADD COLUMN parentPlanId INTEGER")
                db.execSQL("ALTER TABLE plans ADD COLUMN archivedAtEpochMillis INTEGER")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_plans_parentPlanId ON plans(parentPlanId)")
                db.execSQL("CREATE TABLE IF NOT EXISTS focus_sessions (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, planId INTEGER NOT NULL, startedAtEpochMillis INTEGER NOT NULL, durationMinutes INTEGER NOT NULL, completed INTEGER NOT NULL, FOREIGN KEY(planId) REFERENCES plans(id) ON DELETE CASCADE)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_focus_sessions_planId ON focus_sessions(planId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_focus_sessions_startedAtEpochMillis ON focus_sessions(startedAtEpochMillis)")
                db.execSQL("CREATE TABLE IF NOT EXISTS habits (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, linkedPlanId INTEGER, title TEXT NOT NULL, frequency TEXT NOT NULL, customDaysCsv TEXT NOT NULL, archived INTEGER NOT NULL, FOREIGN KEY(linkedPlanId) REFERENCES plans(id) ON DELETE SET NULL)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_habits_linkedPlanId ON habits(linkedPlanId)")
                db.execSQL("CREATE TABLE IF NOT EXISTS habit_check_ins (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, habitId INTEGER NOT NULL, epochDay INTEGER NOT NULL, completed INTEGER NOT NULL, FOREIGN KEY(habitId) REFERENCES habits(id) ON DELETE CASCADE)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_habit_check_ins_habitId_epochDay ON habit_check_ins(habitId,epochDay)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_habit_check_ins_epochDay ON habit_check_ins(epochDay)")
                db.execSQL("CREATE TABLE IF NOT EXISTS kanban_cards (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, planId INTEGER NOT NULL, title TEXT NOT NULL, description TEXT NOT NULL, `column` TEXT NOT NULL, position INTEGER NOT NULL, dueDateEpochMillis INTEGER, FOREIGN KEY(planId) REFERENCES plans(id) ON DELETE CASCADE)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_kanban_cards_planId ON kanban_cards(planId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_kanban_cards_planId_column_position ON kanban_cards(planId,`column`,position)")
                db.execSQL("CREATE TABLE IF NOT EXISTS recurrence_rules (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, planId INTEGER, subtaskId INTEGER, frequency TEXT NOT NULL, interval INTEGER NOT NULL, daysOfWeekCsv TEXT NOT NULL, nextOccurrenceEpochMillis INTEGER NOT NULL, FOREIGN KEY(planId) REFERENCES plans(id) ON DELETE CASCADE, FOREIGN KEY(subtaskId) REFERENCES subtasks(id) ON DELETE CASCADE)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_recurrence_rules_planId ON recurrence_rules(planId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_recurrence_rules_subtaskId ON recurrence_rules(subtaskId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_recurrence_rules_nextOccurrenceEpochMillis ON recurrence_rules(nextOccurrenceEpochMillis)")
                db.execSQL("CREATE TABLE IF NOT EXISTS plan_templates (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, title TEXT NOT NULL, description TEXT NOT NULL, type TEXT NOT NULL, cadence TEXT NOT NULL, payloadJson TEXT NOT NULL, createdAtEpochMillis INTEGER NOT NULL)")
            }
        }

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE subtasks ADD COLUMN dueDateEpochMillis INTEGER")
            }
        }
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS `goal_definitions` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `planId` INTEGER NOT NULL, `targetAmount` INTEGER NOT NULL, `unitLabel` TEXT NOT NULL, `period` TEXT NOT NULL, `createdAtEpochMillis` INTEGER NOT NULL, `updatedAtEpochMillis` INTEGER NOT NULL, FOREIGN KEY(`planId`) REFERENCES `plans`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_goal_definitions_planId` ON `goal_definitions` (`planId`)")
                db.execSQL("CREATE TABLE IF NOT EXISTS `progress_logs` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `planId` INTEGER NOT NULL, `dateEpochDay` INTEGER NOT NULL, `targetSnapshot` INTEGER NOT NULL, `actualDone` INTEGER NOT NULL, `updatedAtEpochMillis` INTEGER NOT NULL, FOREIGN KEY(`planId`) REFERENCES `plans`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_progress_logs_planId` ON `progress_logs` (`planId`)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_progress_logs_planId_dateEpochDay` ON `progress_logs` (`planId`, `dateEpochDay`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_progress_logs_dateEpochDay` ON `progress_logs` (`dateEpochDay`)")
            }
        }
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE plans ADD COLUMN tags TEXT NOT NULL DEFAULT ''")
            }
        }
    }
}
