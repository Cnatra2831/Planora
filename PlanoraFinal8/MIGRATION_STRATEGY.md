# Room migration strategy

Planora currently ships database schema version 4 and registers explicit, non-destructive migrations for every historical step:

- 1 → 2: adds optional subtask due dates.
- 2 → 3: adds plan tags.
- 3 → 4: adds recurring goal definitions and time-series progress logs.

`fallbackToDestructiveMigration()` is intentionally not enabled in production. Before publishing version 1.0, the schema JSON files under `app/schemas/` should be committed to source control and every future schema change must include both a Room migration and a migration test. During pre-release development only, uninstalling the app or destructive migration is acceptable because no production user data exists yet.
