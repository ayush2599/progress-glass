# Architecture

The `app` module uses package boundaries rather than premature Gradle modules:

```
remote sheet -> data repository -> Room cache -> domain state -> widget/app UI
```

- `domain`: Kotlin-only models and repository contracts.
- `data`: Room entities, DAOs, mapping, remote sheet integration, preferences, and repository implementation.
- `feature`: Compose onboarding, home, and configurable control-room screens.
- `widget`: Responsive Glance rendering from local `WidgetState` only.
- `background`: unique WorkManager sync and rotation jobs.

`ProgressLevel` centrally owns value, display label, and fallback copy. Room entities are never exposed to UI. `ProgressRepository` is the app boundary for persisted state. Remote parsing will validate before entering a Room transaction, preserving known-good offline data on failures.

The Phase 3 `MessageSelector` accepts an injected `RandomSource`, filters enabled messages for the active level, avoids the last five IDs when alternatives exist, then applies message weights. If no cache exists for a level, the level's built-in fallback prevents an empty widget.

`ProgressSyncWorker` fetches and validates the configured sheet only when a network is available. It writes valid snapshots transactionally, immediately replaces an invalid or cross-level quote, then asks every Glance widget instance to redraw. `MessageRotationWorker` does the same local selection work without networking. The `ProgressGlanceWidget` uses `WidgetStateReader` to read Room directly, so it remains functional offline and cannot accidentally trigger HTTP work.

The project uses minSdk 26 for Java time and current AndroidX support, with compile/target SDK 35. Schedules are kept in DataStore; existing WorkManager jobs survive restarts and are replaced only when a user saves a new schedule.
