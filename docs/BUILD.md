# Android build and release notes — V8

## Toolchain pins

- Android Gradle Plugin: 8.7.3
- Kotlin: 2.0.21
- Kotlin Compose Compiler Gradle plugin: 2.0.21
- Gradle: 8.9 (minimum required by AGP 8.7.3)
- JDK: 17
- Compile SDK: 35
- App version: 8.0 (versionCode 8)

Gradle 8.9 distribution SHA-256: `d725d707bfabd4dfdc958c624003b3c80accc03f7037b5122c4b1d0ef15cecab`. The build script verifies this before extracting Gradle.

## Why there is no committed Gradle Wrapper JAR

The V6 source archive did not contain `gradlew`, `gradlew.bat`, or `gradle/wrapper/gradle-wrapper.jar`. This V8 package avoids inventing or shipping an unverified wrapper JAR. Instead, `scripts/build-android.sh` downloads the official pinned Gradle 8.9 distribution and verifies its checksum before use. The same script is called by Codemagic.

## Debug APK

Run `./scripts/build-android.sh`. Expected output: `android/app/build/outputs/apk/debug/app-debug.apk`.

## Release APK

A release build is not signed by this workflow. Before distribution, configure a private keystore and signing credentials in Codemagic secure environment variables / code signing settings. Never commit the keystore or passwords to Git. Also use an HTTPS backend endpoint for Release builds.


## V8 compile fix

The Android settings action now uses `android.provider.Settings.ACTION_SETTINGS` rather than the nonexistent `Intent.ACTION_SETTINGS`. This resolves the Kotlin compile error in `AndroidCommandExecutor.kt` reported by the V7 Codemagic build.
