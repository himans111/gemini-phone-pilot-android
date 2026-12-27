# Gemini Phone Pilot

AI-powered Android 16 voice assistant — built natively with Kotlin and Jetpack Compose.

Repository: https://github.com/himans111/gemini-phone-pilot-android

## Current build status

**Milestone 0.1.0 — initial app foundation**

Implemented in source:
- Native Android app shell and polished dark Compose interface.
- Runtime Gemini API key entry; the key is encrypted at rest with Android Keystore.
- Hindi-first speech input through Android's system speech-recognition interface.
- Gemini text responses through Google's official Kotlin Gen AI SDK.
- Optional Hindi text-to-speech playback.
- GitHub Actions workflow for Android lint, unit-test task, debug APK assembly, and artifact upload.

Not yet implemented or verified:
- Gemini Live continuous audio streaming and interruption handling.
- Accessibility-based device actions and on-screen element inspection.
- MediaProjection screen understanding.
- Quick Settings tile, persistent notification controls, or optional overlay.
- Release signing and a production update channel.
- Physical Android 16 device verification.

Do not interpret an item as complete merely because it appears in a roadmap. The `PROJECT_LOG.md` and `TEST_REPORT.md` distinguish implementation from verified behaviour.

## Project records

| File | Purpose |
|---|---|
| [PROJECT_LOG.md](PROJECT_LOG.md) | Chronological record of actions, failures, fixes, and milestones |
| [DECISIONS.md](DECISIONS.md) | Architecture and security decision register |
| [CHANGELOG.md](CHANGELOG.md) | Delivered changes |
| [TEST_REPORT.md](TEST_REPORT.md) | Build, test, and defect evidence |
| [SECURITY.md](SECURITY.md) | Secret-handling and permission policy |
| [docs/BUILD_AND_TEST.md](docs/BUILD_AND_TEST.md) | Toolchain and build instructions |

## Build

Toolchain versions are pinned in Gradle:
- JDK 17
- Android Gradle Plugin 9.4.0
- Gradle 9.6.0
- Android SDK 36 (Android 16)
- Google Gen AI Kotlin SDK 2.7.0
- Compose BOM 2026.09.00

Open this repository in a compatible Android Studio release with Android SDK 36 installed, sync Gradle, then run:

```bash
gradle --no-daemon :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
```

CI debug APK artifacts are uploaded by the `Android CI` workflow. The first milestone produces a **debug APK only**, not a release-signed APK.

## Gemini API key and security

1. Create a Gemini API key in Google AI Studio.
2. Run the app, paste the key into the Gemini API key field, and save it.
3. The app stores the encrypted value locally using Android Keystore.

**Never commit an API key, token, password, or keystore.** This repository is Public. The Android Keystore design protects a saved key at rest, but it does not make a client-side long-lived credential fully safe on a compromised device. Google's SDK documentation recommends Firebase AI Logic with App Check for public mobile clients; a secure backend issuing short-lived Live API tokens is another production-grade direction.

## Privacy and Android controls

Accessibility, microphone, screen capture, and overlay capabilities will be opt-in and explained before activation. Screen capture will use Android's official consent flow. Protected windows, lock screens, OTP and biometric safeguards, and security-sensitive banking flows will not be bypassed. High-impact actions will require user confirmation.

## License

No license has been selected yet. Until one is added, do not assume this repository grants general reuse rights.

### Current build artifact

The first debug APK was generated successfully by GitHub Actions run #35 (artifact ID `17965340394`). It is a debug build, not a release build, and has not yet been installed/launched on a physical phone. A later CI workflow commit adds `apksigner` verification and a checksum file; see `TEST_REPORT.md` for the exact verification status.

### Latest CI verification

CI run #36 passed unit tests, lint, debug APK assembly, Android `apksigner` verification, SHA-256 generation, and artifact upload. The uploaded JUnit report records 3 tests with 0 failures. This is a debug APK; emulator and physical Android 16 install/launch testing remain open. See `TEST_REPORT.md`.
