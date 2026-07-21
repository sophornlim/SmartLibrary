# Implementation Plan - Fix Kotlin and kotlinx.serialization Version Mismatch

The project is currently using Kotlin 1.9.0, but some dependencies (likely Ktor 3.0.0 and Supabase 3.0.0) are pulling in `kotlinx.serialization` 1.7.3, which requires Kotlin 2.0.0 or higher. This plan outlines the steps to upgrade the project to Kotlin 2.0.21 and update related plugins (KSP and Compose Compiler).

## User Review Required

> [!IMPORTANT]
> This update involves moving to Kotlin 2.0.21. This includes the new K2 compiler. While mostly backward compatible, it's a major version update.
> The Compose Compiler is now handled by a new Gradle plugin `org.jetbrains.kotlin.plugin.compose` and is bundled with Kotlin.

## Proposed Changes

### Build Configuration

#### [MODIFY] [root build.gradle.kts](file:///D:/Software%20Engineering/Develop%20Mobile%20Application/SmartLibrary/build.gradle.kts)
- Update Kotlin version to `2.0.21`.
- Update KSP version to `2.0.21-1.0.28`.
- Update Kotlin Serialization version to `2.0.21`.
- Add `id("org.jetbrains.kotlin.plugin.compose") version "2.0.21" apply false`.

#### [MODIFY] [app build.gradle.kts](file:///D:/Software%20Engineering/Develop%20Mobile%20Application/SmartLibrary/android/app/build.gradle.kts)
- Apply `id("org.jetbrains.kotlin.plugin.compose")`.
- Remove `composeOptions { kotlinCompilerExtensionVersion = "1.5.1" }` as it is no longer needed with the new plugin.
- (Optional) Update `kotlinx-serialization-json` to `1.7.3` for consistency, though it should be pulled in automatically.

## Verification Plan

### Automated Tests
- Run `./gradlew :app:compileDebugKotlin` to verify the build error is resolved.
- Run `./gradlew :app:assembleDebug` to ensure the entire app builds correctly.

### Manual Verification
- Verify that the app can be deployed and runs correctly (if a device is available).
