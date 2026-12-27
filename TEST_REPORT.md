# Test & Verification Report

This report distinguishes code review, automated build, unit tests, emulator testing, and physical-device testing.

## Current baseline — 2026-12-27

| Check | Result | Evidence / Notes |
|---|---|---|
| Repository accessible through GitHub integration | PASS | Repository metadata and files retrieved |
| README / .gitignore inspection | PASS | Initial baseline inspected |
| Native Android project scaffold | PASS — files committed | Gradle settings, app module, manifest and launcher source exist |
| Compose UI source | IMPLEMENTED — build pending | Initial chat and API-key setup UI committed |
| Android Keystore credential encryption | IMPLEMENTED — runtime test pending | AES/GCM helper committed |
| Gemini Kotlin SDK adapter | IMPLEMENTED — API call not tested | Official SDK 2.7.0 dependency and adapter committed |
| Speech input / TTS | IMPLEMENTED — device test pending | Android system speech intent and TTS committed |
| GitHub Actions workflow | PASS — workflow triggered | Android CI run #2 |
| Gradle/Kotlin compilation | Failed in run #12 | Reached Kotlin compilation; CODE-001 invalid explicit Compose weight import fixed, retry pending |
| Unit tests | NOT VERIFIED | No meaningful unit-test suite added yet |
| Android lint | NOT RUN | Run #12 stopped at Kotlin compile failure before lint |
| Debug APK assembly | NOT RUN | Run #12 stopped at Kotlin compile failure before assemble |
| APK artifact download/install | NOT RUN | Depends on successful CI artifact |
| Gemini request with user's key | NOT RUN | User must provide API key locally inside the app |
| Emulator / Android 16 physical-device test | NOT RUN | No device session available |
| Release APK signing | NOT RUN | Release signing milestone not configured |

## CI run observed

- Workflow: Android CI
- Run number: 2
- Run ID: 52080271770
- Source commit: `af42bfcf2d128bde56477a77c5751eebe8768b8c`
- Final state: **FAILURE** at `Set up Android SDK`; diagnostic `Failed to find package 'tools'`.
- Gradle did not start, so this run provides no evidence about Kotlin compilation, lint, or APK assembly.
- Root cause recorded as CI-001; workflow updated to Android setup action v4. A new run must verify the correction.

## Defect register

| ID | Date | Defect | Severity | Status | Fix / Evidence |
|---|---|---|---|---|---|
| BASE-001 | 2026-12-27 | Repository initially had no Android/Gradle project | Blocking | Resolved in source | Added Android Gradle project and app scaffold; CI build pending |

## Test levels required before release

1. **Static checks:** Gradle configuration, Kotlin compilation, lint, manifest/permission review, secret scan.
2. **Unit tests:** action policy, command validation, state transitions, error handling, and session management.
3. **Instrumentation/emulator:** first launch, onboarding, permission denial/grant/revocation, rotation/resizing, process recreation, foreground/background behaviour, microphone and screen-capture lifecycle.
4. **Physical Android 16 device:** install/upgrade, voice interaction, accessibility action reporting, screen-capture consent, interruption/stop behaviour, heat/battery/network error handling.
5. **Release verification:** signed APK identity, signature verification, checksum, clean install, upgrade install, and GitHub release artifact check.

## Release gate

No APK may be described as "working" or "tested" until the relevant checks above have actual evidence. If physical-device testing cannot be performed from the available environment, state that clearly and provide the user with a device-test checklist.

## Defect register (updated)

| ID | Date | Defect | Severity | Status | Fix / Evidence |
|---|---|---|---|---|---|
| BASE-001 | 2026-12-27 | Repository initially had no Android/Gradle project | Blocking | Resolved in source | Android project scaffold committed |
| CI-001 | 2026-12-27 | Android SDK setup action requested removed `tools` package | Blocking CI | Fixed in workflow; retest pending | Upgrade setup-android v3 → v4; run #2 log confirmed root cause |

## Defect register (latest)

| ID | Date | Defect | Severity | Status | Fix / Evidence |
|---|---|---|---|---|---|
| BASE-001 | 2026-12-27 | Android/Gradle project absent at repository baseline | Blocking | Resolved in source | Android project scaffold committed |
| CI-001 | 2026-12-27 | Android SDK setup action requested removed `tools` package | Blocking CI | Fixed and setup verified | setup-android v4; run #11 passed setup |
| CI-002 | 2026-12-27 | Compose 1.12.1 requires compileSdk API 37; app used 36 | Blocking CI | Fixed in source; retry pending | compileSdk 37; targetSdk remains 36; CI installs API 37 |

| CODE-001 | 2026-12-27 | Explicit import of Compose weight scope extension blocked Kotlin compile | Blocking source compile | Fixed in source; retry pending | Removed import; CI run #12 compiler output confirms exact line/diagnostic |

## CI workflow validation follow-up

- Runs #20 and #21 were reported as failures without job records in the available job listing.
- Suspected workflow definition parsing issue: unquoted colon in a step's plain-text `name` scalar.
- Simplified the step name and committed a corrected workflow.
- Status: **RETEST PENDING**. Do not infer compilation or APK status from these workflow-level failures.

## CI defect CI-004 — Android preview SDK package lookup

- Run #25 failed in the SDK package installation step because `platforms;android-37` was not found in the default channel.
- The step is now split: stable API 36 + Build Tools install first, followed by a preview-channel package inventory.
- **Status:** diagnosis pending. No APK was generated by run #25.

## CI run #34 — policy tests, lint, APK packaging

- Run ID: `52081423107`
- Job ID: `161038857013`
- SDK setup / Android 16 platform / Gradle: PASS.
- Kotlin compilation: PASS.
- JUnit unit-test task: PASS with the new test-source file present (three `DeviceActionPolicyTest` methods).
- Android lint: PASS.
- APK assembly: FAIL at `:app:mergeDebugJavaResource`.
- Duplicate resource `META-INF/DEPENDENCIES` came from:
  - `org.apache.httpcomponents:httpclient:4.5.14`
  - `org.apache.httpcomponents:httpcore:4.4.16`
- Earlier `META-INF/INDEX.LIST` collision was no longer reported.
- APK upload: SKIPPED; no artifact was produced.

### Follow-up correction
- Added `META-INF/DEPENDENCIES` to `packaging.resources.excludes`.
- Commit: `96bc322339b0554a4c9d8783bec741177f995427`.
- Retry pending.

## Latest defects

| ID | Date | Defect | Severity | Status | Evidence / Fix |
|---|---|---|---|---|---|
| CI-005 | 2026-12-27 | Duplicate META-INF/INDEX.LIST from Google Auth jars | APK packaging | Exclusion added | Run #29 log; first exclusion in commit e9f98f8 |
| CI-006 | 2026-12-27 | Duplicate META-INF/DEPENDENCIES from Apache HttpClient/HttpCore | APK packaging | Exclusion added; retest pending | Run #34 log; exclusion in commit 96bc322 |
| TEST-001 | 2026-12-27 | Unit-test task initially had no source | Quality gap | Three tests added and run task passed in #34 | `DeviceActionPolicyTest.kt` |

## CI run #35 — duplicate metadata packaging retest (in progress)

- Run ID: `52081632983`
- Job ID: `161039586016`
- Source commit: `96bc322339b0554a4c9d8783bec741177f995427`
- SDK setup, Android 16 platform/Build Tools, preview-channel inventory, Gradle 9.6.0 setup: PASS.
- Unit-test + lint step: IN PROGRESS when last checked.
- APK assembly: NOT YET REACHED.
- Artifact upload: NOT YET REACHED.
- Final build status: PENDING. Do not claim the APK is available until the artifact is listed.

## CI run #35 — successful debug APK build

- Run ID: `52081632983`; job ID: `161039586016`.
- Final job conclusion: **SUCCESS**.
- Android SDK setup / Android 16 platform / Gradle 9.6.0: PASS.
- Kotlin source compilation: PASS (compile task up-to-date/previously passed on the same source).
- `:app:testDebugUnitTest`: PASS. In run #34 this task executed; in #35 Gradle restored the same successful test task output from cache.
- `:app:lintDebug`: PASS.
- `:app:assembleDebug`: PASS.
- Artifact upload: PASS.

### Artifact

- Name: `Gemini-Phone-Pilot-debug`
- Artifact ID: `17965340394`
- ZIP size: 15,946,869 bytes.
- Extracted APK size: 16,469,986 bytes.
- APK SHA-256 (locally calculated): `7dc0f366e3c753ecc9a385e4f1b249d36fc87814fe3c86d0a42f037626f11c88`.
- Retention expiry: 2027-01-10 08:31 UTC.
- Variant: **debug**, not release-signed.
- APK archive was downloaded and inspected; Android installation or first-launch has **not** been performed in an emulator or physical phone.

### Additional CI verification

Workflow commit `6cfdb4aa9482622baf3729bb8521adacb1404584` adds Android `apksigner verify`, SHA-256 file generation, and upload of JUnit XML test reports alongside the APK. The next run must verify these steps.

## Current defects / limitations

| ID | Item | Status |
|---|---|---|
| CI-005 | Duplicate META-INF/INDEX.LIST | Resolved by Gradle packaging exclude; APK build passed in #35 |
| CI-006 | Duplicate META-INF/DEPENDENCIES | Resolved by Gradle packaging exclude; APK build passed in #35 |
| TEST-001 | No unit test source at baseline | Addressed: three policy test methods added; test task passed |
| RELEASE-001 | No release signing configuration | Open |
| DEVICE-001 | No emulator/physical-device install and launch test | Open |
| FEATURE-001 | Gemini Live streaming, AccessibilityService actions, MediaProjection and UI observation not yet implemented | Open |

## CI run #36 — signature and checksum verification (in progress)

- Run ID: `52081944361`; job ID: `161040558325`.
- Workflow commit: `6cfdb4aa9482622baf3729bb8521adacb1404584`.
- SDK setup, Android 16 platform/Build Tools, Gradle setup: PASS.
- Unit-test + lint: IN PROGRESS at last observation.
- APK assembly, `apksigner`, checksum generation, and upload: PENDING.
- Do not treat signature verification as passed until the step reports success.

## CI run #36 — verified debug APK (SUCCESS)

- Run ID: `52081944361`
- Job ID: `161040558325`
- Final conclusion: **SUCCESS**; every workflow step completed successfully.

| Verification | Result | Evidence |
|---|---|---|
| Android/JDK/Gradle setup | PASS | Run #36 job steps |
| JUnit tests | PASS | XML report: 3 tests, 0 failures, 0 errors, 0 skipped |
| Android lint | PASS | `:app:lintDebug` completed |
| Debug APK assembly | PASS | `:app:assembleDebug` completed |
| APK signature | PASS | `apksigner verify --verbose --print-certs` completed |
| SHA-256 generation | PASS | APK checksum file included |
| Artifact upload | PASS | GitHub artifact ID `17965200642` |
| Local checksum verification | PASS | `sha256sum -c app-debug.apk.sha256` |

### Verified artifact details

- Name: `Gemini-Phone-Pilot-debug`
- Artifact ID: `17965200642`
- ZIP size: 15,947,794 bytes.
- APK size: 16,469,986 bytes.
- APK SHA-256: `1e8c863dae623f307c8aaebf1aa6600a8489a99b6fc655555104efbcaa2b7e80`.
- Artifact expires: 2027-01-10 08:33:41 UTC.
- Build variant: **debug**, with debug signing verified by `apksigner`.

### JUnit report

File: `TEST-app.geminiphonepilot.mobile.core.DeviceActionPolicyTest.xml`

- `tests="3"`
- `failures="0"`
- `errors="0"`
- `skipped="0"`

Executed test methods:
1. `lowRiskNavigationAndInspectionAreAllowed`
2. `externallyVisibleOrDestructiveActionsRequireConfirmation`
3. `authenticationSecretsAndLockScreenBypassAreBlocked`

### Not yet tested

- Emulator installation and launch.
- Physical Android 16 phone installation and launch.
- Gemini network request with a user-owned API key.
- Any phone-control, screen-capture, or continuous Gemini Live feature; these are not present in this first debug build.
- Release APK signing with a private release keystore and GitHub secrets.

## Current status

A debug APK has been built, debug signature verified, checksum verified locally, and test report uploaded. This is not yet a release APK and is not yet a device-tested app.
