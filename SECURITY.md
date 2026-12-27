# Security Policy

## Secrets
- Never commit Gemini API keys, GitHub tokens, passwords, keystores, or signing credentials.
- Do not paste secrets into issues, chat logs, source code, README files, or screenshots.
- CI signing secrets must be stored as encrypted GitHub Actions repository secrets.
- A public APK is inspectable. Any API key packaged inside it must be treated as extractable, even when obfuscated.

## Android permissions and automation
- Explain why microphone, accessibility, and screen-capture access are requested.
- Obtain consent through Android's standard system flows.
- Provide a clear way to stop ongoing automation and revoke access.
- Never bypass secure windows, lock-screen protections, OTP, biometric prompts, or security controls.
- Require confirmation for externally visible, destructive, financial, or otherwise high-impact actions.

## Reporting
Report security concerns privately to the repository maintainer rather than posting credentials or exploit details in public issues.
