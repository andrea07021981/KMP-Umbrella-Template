# Security

## Reporting a vulnerability

If you believe you have found a security issue in this template (not in Firebase, Kotlin, or other third-party SDKs), please **do not** open a public GitHub issue with exploit details.

Instead, contact the repository maintainer privately with:

- A description of the issue
- Steps to reproduce
- Impact assessment (if known)

## Secrets and configuration

When using this template:

- Never commit `androidApp/google-services.json` (use [google-services.json.example](androidApp/google-services.json.example)).
- Never commit API keys, signing keystores, or `local.properties` with machine-specific paths containing secrets.
- Rotate Firebase and other credentials if they were accidentally pushed.

## Dependencies

This project pulls dependencies from Maven Central, Google Maven, Gradle Plugin Portal, and (for iOS) the Firebase iOS SDK via SwiftPM. Keep dependencies updated and review release notes for security fixes.
