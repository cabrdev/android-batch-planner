# Android Batch Planner

A small native Android sample in Kotlin. Track a fictional batch of butter rolls from weighing to packing. Mark or unmark tasks, see progress, and reset the checklist for a new batch. Checked state stays on the device after the app closes.

This portfolio sample uses the Android View toolkit with no third-party runtime dependencies, sign-in, backend, analytics, or real business data.

## Run it

Use Android Studio with Android SDK 36 and JDK 17 or newer. Open this directory, sync Gradle, then run the **app** configuration on an emulator or device running Android 7.0 (API 24) or newer. Use the bundled Gradle wrapper; the first build needs network access to download build dependencies.

```sh
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

On Windows, use `gradlew.bat :app:assembleDebug :app:testDebugUnitTest`.

## How it works

- **BatchPlan** tracks completed task IDs and derives the count and progress. It is plain Kotlin, so the unit tests run without an emulator.
- **MainActivity** renders native views and saves the checked IDs through SharedPreferences. Stable IDs let it safely ignore entries for tasks that no longer exist.
- **BatchPlanTest** covers restoring saved state, toggling tasks, reset, invalid IDs, and empty lists.

The checklist is intentionally fixed. For managing multiple batches with editable tasks, use a database such as Room instead of SharedPreferences.
