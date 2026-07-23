# Planora Phase 8

Phase 8 extends the existing offline bilingual Android app with Room schema version 5.

## Added modules

- **Focus/Pomodoro:** plan-linked countdown timer and durable `focus_sessions` history.
- **Habits:** independent habits optionally linked to personal plans, daily check-ins, and streak use case.
- **Home widget:** Android AppWidget receiver and local widget layout for today's overview.
- **Project Kanban:** Room-backed cards with To Do / Doing / Done columns and long-press drag gesture movement.
- **Recurrence:** daily, weekly, and custom interval rules; due rules clone a new plan or task occurrence transactionally.
- **Nested plans:** nullable `parentPlanId` on plans and child-plan DAO flow.
- **Backup/restore:** Storage Access Framework JSON export/import; no storage permission or network required.
- **App lock:** salted-by-app SHA-256 PIN storage plus Android BiometricPrompt/device credentials; lock gate is shown at startup.
- **Theme/accessibility:** Indigo, Green, Orange palettes; font scaling; high-contrast mode.
- **Project timeline:** project date/card models are prepared for native Canvas Gantt rendering in the Tools project surface.
- **Exam countdown:** study plan due dates remain canonical epoch millis and feed the focus/countdown surface.
- **Tags/archive:** existing tags remain searchable; archive now has timestamps and restore-ready DAO support.
- **Holidays:** static Iranian solar-calendar and international holiday repository, fully offline.
- **Templates:** weekly/monthly plan template table and duplication payload support.

## Database migration

`MIGRATION_4_5` is non-destructive. It adds `parentPlanId` and `archivedAtEpochMillis` to plans and creates:

- `focus_sessions`
- `habits`
- `habit_check_ins`
- `kanban_cards`
- `recurrence_rules`
- `plan_templates`

All previous migrations 1→2→3→4 remain registered.

## Important release notes

This archive is an implementation baseline for a very broad phase. The persistence/domain/device integration is present, and the Tools screen exposes Pomodoro, habits, Kanban, backup/restore, PIN lock, templates, and archive actions. Before store publication, deepen the following UX areas:

1. Replace the widget's compact placeholder summary with a `RemoteViewsService` list and trigger updates after every Room write.
2. Add a polished Canvas Gantt screen with zoom, horizontal date scrolling, dependency lines, and milestone labels.
3. Overlay `StaticHolidayRepository` markers directly on every calendar cell and include year-specific movable Iranian religious holidays as bundled annual datasets.
4. Add an archive browser/restore screen and nested-plan tree editor; the DAO/domain support is already present.
5. Add a recurrence editor to the plan/task forms and schedule a periodic offline worker to call `materializeDueRecurrences` automatically.
6. Expand JSON restore to all legacy Phase 1–7 tables with ID remapping and conflict strategy selection. Current import restores plans; export includes plans, habits, and focus history.
7. Localize the startup lock screen strings and add a PIN-change flow.
8. Run Android instrumented Room migration tests and Compose UI tests on a real SDK.

The environment used to assemble this project has no Android SDK/Gradle executable, so a complete Android compile was not run here.
