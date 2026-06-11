# Contributing

Thanks for your interest in UmbrellaTemplate.

## Getting started

1. Read [README.md](README.md) and [docs/TEMPLATE.md](docs/TEMPLATE.md).
2. Clone the repo and run the [verification checklist](docs/TEMPLATE.md#verification-checklist).
3. Use JDK 21 and the Kotlin/Gradle versions pinned in [gradle/libs.versions.toml](gradle/libs.versions.toml).
4. For CI parity locally, install Ruby gems once: `bundle install` (see [Fastlane CI](#fastlane-ci) below).

## Fastlane CI

GitHub Actions runs the same checks via [Fastlane](https://fastlane.tools/) lanes defined in [`fastlane/Fastfile`](fastlane/Fastfile). Each lane mirrors a job in [`.github/workflows/ci.yml`](.github/workflows/ci.yml).

| Lane | GitHub job | What it runs |
|------|------------|--------------|
| `ci_android` | Android | `:shared:di:compileDebugKotlinAndroid`, `:shared:di` + `:androidApp` unit tests, `:androidApp:assembleDebug` (uses `google-services.json.example` if the real file is absent) |
| `ci_desktop` | Desktop | `:shared:di:jvmTest`, `:sharedUI:jvmTest`, `:desktopApp:jar` |
| `ci_web` | Web | `:webApp:jsBrowserDistribution`, `:webApp:wasmJsBrowserDistribution` |
| `ci_ios` | iOS (macOS only) | SwiftPM fetch, KMP iOS frameworks, Xcode simulator build |
| `ci_all` | — | All of the above (`ci_ios` skipped when not on macOS) |

```shell
bundle install
bundle exec fastlane ci_android   # or ci_desktop, ci_web, ci_ios, ci_all
```

## Pull requests

- Keep changes focused; match existing module boundaries (`shared:di`, `platform-*`, `observability` api/spi/impl).
- Do not commit `androidApp/google-services.json`, `local.properties`, or `iosApp/Pods/`.
- Update docs when changing architecture, Gradle flags, or onboarding steps.
- Ensure CI-relevant tasks pass locally when possible:
  - `bundle exec fastlane ci_android` and/or `bundle exec fastlane ci_desktop`
  - `bundle exec fastlane ci_web` (macOS: `bundle exec fastlane ci_ios`)

## Code style

- Kotlin official code style (`kotlin.code.style=official` in `gradle.properties`).
- Prefer Metro aggregation (`@ContributesBinding`, `@ContributesTo`) over duplicate explicit bindings.
- Minimize scope: avoid unrelated refactors in the same PR.

## Questions

Open a GitHub issue for bugs, onboarding friction, or design discussions.
