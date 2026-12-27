# Changelog

All notable project changes are recorded here. Entries describe delivered code or documentation, not future intentions.

## [0.1.0-foundation] — 2026-12-27

### Added
- Native Kotlin / Jetpack Compose Android project scaffold.
- Initial Gemini Phone Pilot conversation interface.
- Official Google Gen AI Kotlin SDK text-response adapter.
- Android Keystore-backed AES/GCM encryption for user-entered API key storage.
- Hindi-first system speech-recognition input.
- Optional TextToSpeech playback.
- Android manifest, app theme, Gradle configuration, and build guide.
- GitHub Actions CI workflow for unit-test task, lint, debug APK build, and artifact upload.
- Professional project activity, decisions, security, changelog, and test records.

### Security
- No API key or signing secret is stored in source control.
- Repository Public status is recorded; runtime credential is user-supplied.
- App documentation explains that Android Keystore protects data at rest but does not make a long-lived client-side API key impossible to extract.

### Verification
- CI run #2 was started and observed in progress. Compilation, lint, and APK artifact results remain pending until GitHub Actions reports its final status.

### Not included in this milestone
- Gemini Live streaming / barge-in.
- Accessibility-based phone control.
- MediaProjection screen understanding.
- Quick Settings tile, widget, notification controls, or overlay.
- Release signing and in-app updates.

### CI maintenance
- Identified why the first Android CI run failed before compilation: setup-android v3 attempted to install the removed `tools` SDK package.
- Upgraded the workflow to setup-android v4; the retry must still be verified.

### Build compatibility fix
- Compose 1.12.1 Android artifacts require compileSdk API 37.
- Raised compileSdk to 37 while retaining targetSdk 36 for Android 16 runtime behavior; CI installs both SDK platforms.
- Retry build result is pending.

### Kotlin compile correction
- Removed the invalid explicit import for Compose `Modifier.weight`; Row/Column scope receivers provide the extension.
- Awaiting the next CI run to verify full compilation.

### CI workflow definition
- Simplified an Android SDK installation step name to avoid ambiguous YAML scalar punctuation.
- Awaiting confirmation that a new Actions run creates its build job successfully.

### SDK installation diagnostics
- Split stable Android 16 SDK installation from Android 17 preview package discovery.
- Added preview-channel package inventory to CI to avoid guessing SDK Manager identifiers.

### CI run #34 and packaging correction
- Added and ran three device-action policy unit tests; unit-test and lint steps passed in CI run #34.
- APK packaging revealed a duplicate Apache HTTP `META-INF/DEPENDENCIES` resource after the earlier `INDEX.LIST` collision was excluded.
- Added `META-INF/DEPENDENCIES` to packaging exclusions. Retest pending.

### CI run #35
- Started verification of the second duplicate metadata exclusion (`META-INF/DEPENDENCIES`) in addition to `INDEX.LIST`.
- CI run #35 setup and Gradle configuration succeeded; test/lint is running; APK artifact not yet confirmed.

### First successful debug APK — 2026-12-27
- CI run #35 passed unit-test task, lint, debug APK assembly, and artifact upload.
- Debug artifact ID: `17965340394`; extracted APK size 16,469,986 bytes.
- Added Gradle excludes for duplicate `META-INF/INDEX.LIST` and `META-INF/DEPENDENCIES`.
- APK is a debug build. Device installation and launch remain untested.

### Verification hardening
- Added CI APK signature verification using Android `apksigner`.
- Added SHA-256 checksum generation and JUnit XML report upload.
- Workflow commit `6cfdb4aa9482622baf3729bb8521adacb1404584`; verification pending.

### APK verification workflow
- Added Android `apksigner` verification, SHA-256 checksum generation, and JUnit XML results to the Actions artifact.
- Run #36 is in progress; this additional verification is not yet confirmed.

### Verified debug build — CI run #36
- Android apksigner verification passed.
- SHA-256 checksum generated and independently checked.
- JUnit XML report uploaded: 3 tests, 0 failures.
- Debug APK and evidence artifact uploaded successfully (artifact ID `17965200642`).
- APK/device acceptance testing and production release signing remain open.
