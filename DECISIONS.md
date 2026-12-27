# Architecture & Engineering Decisions

Status values: **Proposed**, **Accepted**, **Superseded**. Decisions are changed only with a dated rationale.

## ADR-001 — Native Android implementation
- **Date:** 2026-12-27
- **Status:** Accepted
- **Decision:** Build a native Kotlin Android application with Jetpack Compose.
- **Reason:** AccessibilityService, MediaProjection, notification actions, Quick Settings tiles, foreground services, and Android permission flows require platform-native integration and lifecycle handling.
- **Consequence:** Android Studio/Gradle project; no Vercel dependency.

## ADR-002 — Modular separation of AI and device actions
- **Date:** 2026-12-27
- **Status:** Accepted
- **Decision:** Keep UI, Gemini transport/session, voice input/output, screen capture, accessibility automation, permission state, and task orchestration in separate modules/packages.
- **Reason:** Reduce coupling, allow safe testing, and make permission failures and AI errors observable.

## ADR-003 — Public repository secret handling
- **Date:** 2026-12-27
- **Status:** Accepted
- **Decision:** Never commit Gemini API keys, GitHub tokens, keystores, or signing passwords. Use GitHub Actions encrypted secrets for CI signing. The runtime Gemini credential strategy must explicitly document the risk of client-embedded keys.
- **Reason:** Repository visibility is Public and APK contents can be inspected by recipients.
- **Consequence:** A backend/proxy is the stronger production security option; it is outside the current no-Vercel preference and must be separately evaluated. A bring-your-own-key option, if implemented, must explain that local key storage is not an absolute security boundary.

## ADR-004 — Permission and user-consent model
- **Date:** 2026-12-27
- **Status:** Accepted
- **Decision:** Accessibility and screen-capture features are opt-in, explained, and user-revocable. Screen capture must use Android's official user-consent flow and supported session lifecycle. Sensitive actions require confirmation or remain unavailable.
- **Reason:** Android platform security and user privacy.
- **Prohibited:** Bypassing lock screens, OTP/biometric protections, protected/secure content, or silently controlling sensitive financial/security workflows.

## ADR-005 — Build and release strategy
- **Date:** 2026-12-27
- **Status:** Accepted
- **Decision:** Add GitHub Actions CI for reproducible builds. Start with an unsigned/debug verification build. Release signing is added only after secrets are configured; never put a keystore in Git.
- **Reason:** A repeatable build and verifiable release process is required before APK delivery.
