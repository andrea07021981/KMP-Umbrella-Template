# Contributing

Thanks for your interest in UmbrellaTemplate. Contributions from developers, teams, and organizations worldwide are welcome.

## License

This repository is released under the **[Apache License 2.0](LICENSE)**. By contributing, you agree that your contributions will be licensed under the same terms. Forking for internal use, commercial products, or open-source derivatives is explicitly allowed under the license — see [README — License](README.md#license).

## Getting started

1. Read [README.md](README.md) and [docs/TEMPLATE.md](docs/TEMPLATE.md).
2. Clone the repo and run the [verification checklist](docs/TEMPLATE.md#verification-checklist).
3. Use JDK 21 and the Kotlin/Gradle versions pinned in [gradle/libs.versions.toml](gradle/libs.versions.toml).
4. For CI parity locally, install Ruby gems once: `bundle install` (see [Fastlane CI](#fastlane-ci) below).

## How to submit a Pull Request

1. **Fork** the repository on GitHub (or open a PR from a branch in your org’s fork).
2. **Create a branch** from `master` (or the default branch), e.g. `fix/ios-spm-resolve` or `docs/wasm-troubleshooting`.
3. **Make focused changes** — one logical improvement per PR when possible.
4. **Run relevant CI locally** before opening the PR (see [Fastlane CI](#fastlane-ci)).
5. **Open the PR** with:
   - A short **summary** of what changed and why.
   - **Platforms affected** (Android, iOS, Desktop, JS, Wasm, docs, CI).
   - **How you tested** (commands run, simulators/devices if applicable).
   - Links to any related **GitHub issue**.
6. **Respond to review feedback**; keep the branch up to date with the base branch if requested.

### What we look for in PRs

- Changes that match existing **module boundaries** (`shared:di`, `platform-*`, feature `api` / `spi` / `impl`).
- **Documentation updates** when behavior, architecture, Gradle flags, or onboarding steps change.
- **No secrets** in commits (`google-services.json`, `local.properties`, signing keys, API tokens).
- **Minimal scope** — avoid unrelated refactors in the same PR.

### What not to commit

- `androidApp/google-services.json` (use [google-services.json.example](androidApp/google-services.json.example))
- `local.properties`
- `iosApp/Pods/` or CocoaPods Firebase artifacts (this repo uses Kotlin SwiftPM import for iOS)
- Machine-specific Xcode user data (`xcuserdata`)

## Platform-specific contributions

Improvements in these areas are especially valuable:

### iOS (Xcode 16+)

- SwiftPM / Kotlin `swiftPMDependencies` integration (`platform-observability-firebase`, `shared:umbrella`)
- Xcode project wiring (`integrateEmbedAndSign`, `integrateLinkagePackage`)
- [`.swiftpm-locks/`](.swiftpm-locks/) updates when SPM metadata changes
- `ShareLayerDependency` / `IosAppDependencyGraphFactory` bootstrap docs

See [docs/TEMPLATE.md — Firebase iOS](docs/TEMPLATE.md#firebase-ios) and [shared/README.md](shared/README.md) for current setup. PRs that fix `Undefined symbols` for `FIR*` / `GUL*`, SPM resolve steps, or Xcode 16+ compatibility are welcome — include the Xcode version and macOS version you tested on.

### Web (JS and Wasm)

- `webApp` Compose browser targets (`jsBrowserDistribution`, `wasmJsBrowserDistribution`)
- `kotlin-js-store` / Yarn lock updates when web dependencies change
- CI or docs for Wasm vs legacy JS browser runs

See README [Build and run — Web](README.md#web). PRs should note which target was tested (`wasmJs` and/or `js`).

### Android / Desktop

- `androidApp`, `desktopApp`, Metro graph classpath in `shared/di`
- Fastlane lanes and [`.github/workflows/ci.yml`](.github/workflows/ci.yml) parity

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

Run the lanes that match your change before opening a PR. iOS contributions require macOS for `ci_ios`.

## Code style

- Kotlin official code style (`kotlin.code.style=official` in `gradle.properties`).
- Prefer Metro aggregation (`@ContributesBinding`, `@ContributesIntoSet`, `@ContributesTo`) over duplicate explicit bindings. For multi-feature plugins, use `@ContributesIntoSet` + fold `Set<T>` on the graph; reserve `@IntoSet` for non-constructable contributions (see README “Metro DI” §4).
- Minimize scope: avoid unrelated refactors in the same PR.

## Questions and security

- **Bugs, onboarding friction, design discussions:** open a [GitHub issue](https://github.com/andrea07021981/KMP-Umbrella-Template/issues).
- **Security vulnerabilities:** do not open a public issue with exploit details — see [SECURITY.md](SECURITY.md).
