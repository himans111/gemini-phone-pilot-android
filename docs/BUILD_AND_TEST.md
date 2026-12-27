# Build and Test Guide

## Toolchain
- JDK: 17
- Android Gradle Plugin: 9.4.0
- Gradle: 9.6.0
- Android compile SDK: 37; target SDK: 36 (Android 16). CI installs platform 36 and discovers the Android 17 preview platform from SDK Manager's preview channel before selecting its package ID.
- Minimum SDK: 26
- Google Gen AI Kotlin SDK: 2.7.0
- Compose BOM: 2026.09.00

These versions are pinned to make builds reproducible. Changes must be reviewed and recorded in `DECISIONS.md`.

## Continuous integration
GitHub Actions workflow: `.github/workflows/android-ci.yml`.

On pushes and pull requests to `main`, CI runs:
1. Unit tests.
2. Android lint.
3. Debug APK assembly.
4. Debug APK artifact upload (14-day retention).

The initial CI artifact is a **debug APK**, not a release-signed APK. Release signing is a separate milestone and requires encrypted GitHub repository secrets. Never upload a keystore to Git.

## Local build
Open the repository as an Android project in a current Android Studio release with JDK 17 and Android SDK 36 installed. Sync Gradle, then run:

```bash
gradle --no-daemon :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
```

Expected APK:
`app/build/outputs/apk/debug/app-debug.apk`

## Gemini setup
1. Create a Gemini API key in Google AI Studio.
2. Install the app and paste the key into the in-app API key field.
3. Save it; the app encrypts the value at rest using Android Keystore.
4. Send a typed question or use the Android speech-recognition interface.

The app does not request a key through GitHub and no key is stored in source control.

**Security note:** Android Keystore protects the stored key at rest, but it cannot make a long-lived API key safe against a fully compromised device or a modified client. For production distribution, prefer Firebase AI Logic with App Check or a secure backend that issues short-lived Gemini Live tokens. Directly embedding API keys in a mobile app is discouraged by Google's SDK documentation.

## Current milestone scope
This initial build adds a Gemini text chat, Hindi speech-to-text through the device's speech-recognition interface, and optional text-to-speech playback. It does **not** yet perform screen reading, accessibility actions, background voice sessions, or Gemini Live streaming.

## APK verification (CI hardening)

The CI workflow now runs Android `apksigner verify --verbose --print-certs` against the assembled debug APK and writes a SHA-256 checksum file. It also uploads JUnit XML results with the APK. These additional checks should be treated as verified only after a workflow run shows all steps passed.

### CI evidence status — 2026-12-27

CI run #36 completed successfully:
- 3 JUnit tests, 0 failures/errors.
- Lint passed.
- Debug APK assembled.
- Android apksigner verification passed.
- SHA-256 checksum generated and verified after download.
- Artifact ID: `17965200642`.

This does not constitute emulator or physical phone testing. See `TEST_REPORT.md`.
