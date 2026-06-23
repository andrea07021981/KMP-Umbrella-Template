# Using UmbrellaTemplate

Guide for cloning this repo and shipping your own KMP app.

## Kotlin version

This template pins **Kotlin 2.4.0-RC** in [`gradle/libs.versions.toml`](../gradle/libs.versions.toml) because iOS Firebase uses Kotlin **`swiftPMDependencies`**. When Kotlin 2.4 is stable, bump the version and re-verify iOS SPM + Xcode builds.

## Clone and rename

### Script (recommended)

From the repo root:

```shell
chmod +x scripts/rename-package.sh

# Preview changes first (no files modified):
./scripts/rename-package.sh --dry-run \
  com.example.umbrellatemplate \
  com.yourcompany.yourapp \
  UmbrellaTemplate \
  YourApp

# Apply:
./scripts/rename-package.sh \
  com.example.umbrellatemplate \
  com.yourcompany.yourapp \
  UmbrellaTemplate \
  YourApp
```

The script updates Kotlin/Java package paths, Gradle namespaces, `applicationId`, Xcode project settings, Compose resource packages, convention plugin IDs, and related docs. It also moves `src/**/kotlin/<package>/` directories and prunes empty leftovers.

`<old.rootName>` must match `rootProject.name` in `settings.gradle.kts` (used by `swiftPMImport.<RootName>.*` on iOS).

Then manually:

- Update Firebase console Android/iOS app IDs and bundle IDs
- Refresh `.swiftpm-locks/` after SPM package identity changes (`./gradlew :platform-observability-firebase:serializeSwiftPMDependenciesMetadataForLockFiles` if configured)
- Re-run iOS Gradle/Xcode integration (below)

### Manual checklist

- Replace `com.example.umbrellatemplate` in `*.kt`, `*.kts`, `*.swift`, namespaces, `applicationId`
- Replace `UmbrellaTemplate` in `settings.gradle.kts` `rootProject.name`, SwiftPM import paths, Xcode product names
- Update `androidApp` / `shared:umbrella` bundle IDs

## Firebase Android

1. Create a Firebase project and register an Android app with package `com.example.umbrellatemplate` (or your renamed package).
2. Download `google-services.json` or copy [`androidApp/google-services.json.example`](../androidApp/google-services.json.example) and fill in real values.
3. Place the file at **`androidApp/google-services.json`** (gitignored).

```shell
cp androidApp/google-services.json.example androidApp/google-services.json
# edit with your Firebase console values
./gradlew :androidApp:assembleDebug
```

## Firebase iOS

From the repo root:

```shell
./gradlew :platform-observability-firebase:fetchSyntheticImportProjectPackages
XCODEPROJ_PATH="$PWD/iosApp/iosApp.xcodeproj" GRADLE_PROJECT_PATH=":shared:umbrella" \
  ./gradlew :shared:umbrella:integrateEmbedAndSign
XCODEPROJ_PATH="$PWD/iosApp/iosApp.xcodeproj" GRADLE_PROJECT_PATH=":platform-observability-firebase" \
  ./gradlew :platform-observability-firebase:integrateLinkagePackage
```

Then open `iosApp` in Xcode, resolve packages if prompted, and build.

Commit [`.swiftpm-locks/`](../.swiftpm-locks/) when using lockfile serialization. Do not mix CocoaPods Firebase and SPM in the same app.

## DI usage

| Platform | Entry |
|----------|--------|
| Android | `AndroidDependencyGraphFactory.createGraph()` in `shared:di` |
| Desktop (JVM) | `NonMobileDependencyGraphFactory.createGraph()` |
| iOS (Swift) | `IosAppDependencyGraphFactory.shared.createGraph()` via `SharedUmbrella` |

Graph types: `ObservabilityGraph` → `BaseDependencyGraph` → platform `*DependencyGraph` in [`shared/di`](../shared/di).

**Do not** add `implementation(projects.shared.umbrella)` to `androidApp` / `desktopApp` / `webApp`; use `shared:di` and `sharedUI` only. Umbrella is the iOS framework layer.

Observability is always included: Firebase on Android/iOS, no-op implementations on JVM / JS / Wasm (via `platform-observability-noop`).

## Troubleshooting

| Issue | What to check |
|-------|----------------|
| `Undefined symbols` for `FIR*` / `GUL*` | No Podfile Firebase; rebuild `:shared:umbrella:linkDebugFrameworkIosSimulatorArm64`; Xcode embed script |
| Metro missing bindings | Ensure provider modules are on the graph module’s classpath; `generateContributionHints` is on in the KMP convention. Add `@ContributesBinding` / `@ContributesTo(AppScope)` in the owning module. |
| Android depends on umbrella | Use `shared:di`; Gradle guard in `androidApp` / `desktopApp` / `webApp` will fail the build if umbrella is added |
| `ShareLayerDependency.shared` crashes | Call `ShareLayerDependency.initialize()` at app launch (`iOSApp`) |

## SKIE

SKIE is wired on [`shared/umbrella`](../shared/umbrella/build.gradle.kts) via `umbrella.skie.enabled=true` in [`gradle.properties`](../gradle.properties). It turns on automatically only when Kotlin is **not** an RC/Beta/alpha build **and** SKIE supports that Kotlin version.

With **Kotlin 2.4.0-RC** (required for Firebase SwiftPM), SKIE 0.10.12 stays off (max supported Kotlin is 2.3.21). After you move to **Kotlin 2.4 stable** and SKIE adds 2.4.x support, rebuild the umbrella framework — SKIE will enable without further changes.

## Verification checklist

```shell
bundle install
bundle exec fastlane ci_android
bundle exec fastlane ci_desktop
bundle exec fastlane ci_web
bundle exec fastlane ci_ios   # macOS only
```

Equivalent Gradle-only commands are listed in [CONTRIBUTING.md](../CONTRIBUTING.md#fastlane-ci).

Xcode: build `iosApp` scheme on a simulator after the steps above.
