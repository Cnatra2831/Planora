# Complete build fixes applied

This revision combines the earlier static audit with a compiler-driven repair pass.

## Gradle and Android build configuration

- Added a complete Gradle 8.13 wrapper: `gradlew`, `gradlew.bat`, wrapper JAR, and wrapper properties.
- Kept Java source/target compatibility at JVM 17.
- Set the Kotlin compiler target to JVM 17.
- Removed the forced `jvmToolchain(17)` requirement, so Android Studio may run Gradle with its bundled newer JDK while still generating JVM 17 bytecode.
- Added the AndroidX Hilt compiler through KSP for `@HiltWorker` generation.

## Android resources and manifest

- Escaped the ASCII apostrophe in the widget title for AAPT.
- Normalized the application label through string resources.
- Validated every resource XML and the Android manifest.
- Verified exact English/Persian resource-key parity.
- Verified that every Kotlin `R.string` reference resolves.
- Added localized `urgent` and `unable_load_insights` resources.

## Kotlin and Compose

- Added missing `rememberSaveable` imports.
- Added required Material 3 experimental API opt-ins.
- Fixed malformed analytics generic declarations.
- Rebuilt Navigation Compose calls with named callback parameters so trailing lambdas cannot bind to default ViewModel parameters.
- Replaced an invalid generic `UiState.Success` constructor reference with an explicit typed lambda.
- Updated the Snackbar call to the current named-argument Material 3 overload.
- Replaced the inaccessible Material 3 `Typography(defaultFontFamily = …)` constructor usage.
- Added the missing `Priority.URGENT` localization branch.
- Replaced the nonexistent `UiText.Dynamic` reference with the project’s resource-backed `UiText` type.

## WorkManager, persistence, and services

- Fixed WorkManager `Operation` objects being returned from methods declared as `Unit`.
- Fixed invalid early returns when cancelling completed, disabled, expired, or undated reminders.
- Corrected named arguments used by progress logging.
- Made backup input/output streams null-safe.

## Validation

A completed compiler verification run passed:

- `:app:compileDebugKotlin`
- `:app:testDebugUnitTest`

The final reconstructed archive was additionally checked for XML validity, locale parity, unresolved string references, known broken source patterns, wrapper completeness, JVM target alignment, and Hilt worker compiler configuration.

## Localized Context / Hilt runtime crash

- Replaced the bare context returned by `createConfigurationContext()` with an
  activity-backed `ContextThemeWrapper` in `ProvideLocalizedApp`.
- This prevents `hiltViewModel()` from receiving `ContextImpl` and crashing on onboarding or
  any other localized navigation destination.
