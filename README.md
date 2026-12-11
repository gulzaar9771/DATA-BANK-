# DataBank Android starter

A starter Android project using Kotlin, Jetpack Compose, Room and WorkManager. Firebase is not included. PostHog is intentionally not wired yet: add it only after creating a project and storing any required key securely (never commit secrets).

## Build

Open this folder in Android Studio with JDK 17 and allow Gradle sync. Then run the `app` configuration.

## Current scope

This is a starter scaffold, not a completed or device-tested application. It includes a basic Compose screen, Room entity/DAO/database/repository, a WorkManager worker placeholder, simple validation tests, and a GitHub Actions workflow. The app still needs database initialization, full UI flows, and real device/build testing.
