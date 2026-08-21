# Progress Glass product brief

Progress Glass is an Android-only, personality-driven progress quote widget. A published Google Sheet supplies the current progress level (1–7) and optional progress metadata, plus weighted messages for each level. The widget is the primary experience; the app configures the sheet, previews the cached state, and exposes only a few settings.

The app must remain useful offline after its first successful sync. Source synchronization and local quote rotation are separate WorkManager jobs. A progress-level change immediately replaces the displayed quote; the widget never fetches from the network.

V1 deliberately excludes accounts, OAuth, Firebase, manual refresh/shuffle, analytics, notifications, and dashboards.
