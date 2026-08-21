# Progress Glass

> Your momentum, reflected.

**Progress Glass** is a native Android app and resizable home-screen widget that turns a public Google Sheet into a focused, slightly dramatic daily progress signal. It shows the level you are at, the work left to do, and a rotating line of encouragement—or gentle pressure.

![Progress Glass beacon artwork](app/src/main/res/drawable-nodpi/progress_glass_beacon.png)

## Why it exists

Most trackers ask you to open an app before they remind you what matters. Progress Glass keeps the signal on your home screen. Update a simple Google Sheet; the app validates it, caches it, and keeps the widget current even when you are offline.

## Highlights

- **Google Sheet as the source of truth** — connect any public Sheet that follows the small `STATUS` + `MESSAGES` contract.
- **Offline-first** — the last valid data is stored on-device with Room, so the widget does not go blank without internet.
- **Messages with personality** — weighted, level-specific messages rotate while avoiding recent repeats where possible.
- **Control room** — change the connected Sheet, set sync/rotation intervals, or trigger a manual sync.
- **Resizable widget** — copy hierarchy and font size respond to compact, wide, and tall widget layouts.
- **Native Android stack** — Kotlin, Jetpack Compose, Material 3, Glance, Hilt, Room, DataStore, WorkManager, coroutines, and OkHttp.

## How it works

```text
Public Google Sheet
       │
       ▼
CSV fetch + validation ──► Room cache ──► Compose app and Glance widget
       │                       ▲                     │
       └── WorkManager sync ───┴── message rotation ──┘
```

The app only persists a fresh snapshot after both the progress data and messages pass validation. Background work redraws every widget after sync or rotation. No network work happens inside the widget itself.

## Quick start

### Prerequisites

- Android Studio with its bundled JDK (Java 17-compatible)
- Android SDK Platform 35, Build Tools, Platform Tools, and an Android 8.0+ emulator/device
- Internet access for initial Gradle dependency download and Sheet sync

### Run it

1. Clone or open `E:\Dev Projects\progress-glass` in Android Studio.
2. Let Android Studio sync Gradle.
3. Start an emulator, then run the `app` configuration.
4. On first launch, connect a public Google Sheet URL. Debug builds prefill the project development sheet; release builds start empty.

Or build from PowerShell at the repository root:

```powershell
.\gradlew.bat test
.\gradlew.bat assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Google Sheet format

The sheet must be accessible without Google sign-in and contain two tabs:

| Tab | Purpose |
| --- | --- |
| `STATUS` | Current level plus optional progress, label, note, and timestamp |
| `MESSAGES` | Level-specific message library with optional tone, weight, and enabled flag |

See [the complete Sheet schema](docs/SHEET_SCHEMA.md), or start with the examples in [`templates/`](templates/).

## Build and release

| Command | Use |
| --- | --- |
| `.\gradlew.bat test` | Run unit tests |
| `.\gradlew.bat lint` | Run Android static analysis |
| `.\gradlew.bat assembleDebug` | Build installable debug APK |
| `.\gradlew.bat assembleRelease` | Build unsigned release APK |

The handoff release is at [`release/ProgressGlass-v0.1.0-unsigned.apk`](release/ProgressGlass-v0.1.0-unsigned.apk). It is intentionally unsigned: use Android Studio’s **Build → Generate Signed Bundle / APK** with your own keystore for a distributable build. Prefer an `.aab` for Google Play.

## Project guide

- [Project structure map](docs/PROJECT_STRUCTURE.md) — where every important file lives.
- [Developer guide](docs/DEVELOPER_GUIDE.md) — how to modify the app, Kotlin patterns used, and release workflow.
- [Architecture](docs/ARCHITECTURE.md) — data flow and boundaries.
- [Implementation milestones](docs/MILESTONES.md) — completed project scope.

## Status

Version `0.1.0` is built and emulator-smoke-tested on API 35. Unit tests pass. Lint reports only dependency/tooling update warnings; there are no lint errors.

---

Built with intention by Ayush.
