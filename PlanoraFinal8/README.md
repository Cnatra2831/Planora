# Planora — Phase 7 release candidate

Planora is a fully offline bilingual personal planning Android app built with Kotlin, Jetpack Compose, Room, Hilt, Navigation Compose, WorkManager, coroutines, StateFlow, and Clean Architecture.

## Open and run

1. Extract the project and open its root folder in the latest stable Android Studio.
2. Allow Gradle sync to finish and install the Android SDK requested by `compileSdk`.
3. Select the `app` run configuration and an emulator or device running Android 8.0 (API 26) or newer.
4. Run the app. The first launch opens onboarding for language, calendar, and theme selection.

The app makes no network calls at runtime. Gradle needs internet access only while downloading build dependencies for the first sync.

## Main structure

- `data/local`: Room database, entities, DAOs, converters, and migrations.
- `data/repository`: repository implementations.
- `data/settings`: local app preferences.
- `data/reminder`: offline WorkManager reminders.
- `domain/model`: framework-independent models.
- `domain/repository`: repository contracts.
- `domain/usecase`: CRUD and analytics logic.
- `presentation`: screen-specific Compose UIs, ViewModels, and UiState.
- `ui/components`: reusable cards, states, chips, and native Canvas charts.
- `ui/theme`: language-aware typography and Light/Dark/System themes.
- `calendar`: offline Jalali/Gregorian conversion and date pickers.

## Migration policy

The database is version 4. Explicit non-destructive migrations are registered for 1→2, 2→3, and 3→4. Production builds do not use destructive fallback. See `MIGRATION_STRATEGY.md`.

## Publication review

The core requested feature set is implemented without TODO or placeholder code. Before Play Store publication, complete these release tasks:

- Replace `com.example.planora` with a permanent application ID and signing configuration.
- Replace the generated vector launcher artwork with final brand artwork if desired.
- Add instrumented migration tests using exported Room schemas.
- Add Compose UI tests for onboarding, RTL navigation, date selection, notification permission denial, and process restoration.
- Add accessibility review with TalkBack, large font sizes, and color-contrast checks.
- Add a privacy policy and store listing. The policy can state that user data remains on-device, while accurately describing Android backup behavior.
- Decide whether `allowBackup=true` matches the final privacy promise; disable it if strictly device-local/non-backed-up storage is required.
- Enable release minification/resource shrinking after validating Room, Hilt, and WorkManager rules.
- Test exact reminder expectations under OEM battery restrictions; WorkManager reminders are reliable deferred work, not exact-to-the-minute alarms.
- Run profiling with a large synthetic dataset. Current lists have stable keys and are flow-backed; database paging is not necessary for normal personal-plan volumes, but Paging 3 should be added if tens of thousands of records become a supported use case.

## Testing

Unit tests cover Jalali conversion, analytics, streaks/trends, yearly buckets, and basic plan/subtask CRUD use-case delegation.
