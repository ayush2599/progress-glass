# Development

## Local prerequisites

Install Android Studio with JDK 17, Android SDK Platform 35, Build-Tools 35.x, Platform-Tools, Command-line Tools, and an emulator image. Set `sdk.dir` in `local.properties` if Android Studio does not create it automatically.

## Development sheet

Debug builds prefill the public development-sheet URL. Release builds leave it blank, so the production onboarding flow always asks each user to provide their own Sheet URL.

Use `./gradlew test` for local unit tests and `./gradlew assembleDebug` for an installable debug APK.
