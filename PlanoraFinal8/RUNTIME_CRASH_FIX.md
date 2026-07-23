# Runtime crash fix: Hilt ViewModel factory and localized context

## Crash

The app crashed on startup with:

```
IllegalStateException: Expected an activity context for creating a HiltViewModelFactory
but instead found: android.app.ContextImpl
```

The first failing screen was `OnboardingRoute`, but the defect affected every screen that
called `hiltViewModel()` under `ProvideLocalizedApp`.

## Root cause

`ProvideLocalizedApp` replaced Compose's `LocalContext` with the result of
`createConfigurationContext(configuration)`. That API returns a standalone `ContextImpl`.
It does not retain the hosting `MainActivity` in a `ContextWrapper` chain, so the Hilt Compose
factory cannot find the `@AndroidEntryPoint` activity.

## Fix

`Localization.kt` now uses a `ContextThemeWrapper` whose base context is the original activity
context, then applies the locale configuration through `applyOverrideConfiguration`.

This keeps localized Android resources, explicit RTL/LTR layout direction, and runtime language
switching while preserving the activity context required by Hilt.

## Scope

The fix is centralized in `ProvideLocalizedApp`, so it protects onboarding and every navigation
destination that creates a Hilt ViewModel.
