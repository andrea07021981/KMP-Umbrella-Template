# KMP Observability Provider Architecture Comparison

## How this repository is wired today (Option 3)

This template uses **dedicated provider modules** at the repo root (not under `shared/`):

| Module | Role |
|--------|------|
| [`platform-observability-firebase`](../platform-observability-firebase) | Firebase SPI adapters (`Firebase*Platform`), [`FirebaseSdkBindings`](../platform-observability-firebase/src/androidMain/kotlin/com/example/umbrellatemplate/platform/observability/firebase/di/FirebaseSdkBindings.kt), plus shared [`FirebaseObservabilityBindings`](../platform-observability-firebase/src/commonMain/kotlin/com/example/umbrellatemplate/platform/observability/firebase/di/FirebaseObservabilityBindings.kt). |
| [`platform-observability-noop`](../platform-observability-noop) | No-op `@ContributesBinding` observability types for JVM / JS / WASM. |
| [`shared:observability:api`](../shared/observability/api) | [`ObservabilityGraph`](../shared/observability/api/src/commonMain/kotlin/com/example/umbrellatemplate/observability/di/ObservabilityGraph.kt) (observability DI contract). |
| [`shared:di`](../shared/di) | Metro composition: [`BaseDependencyGraph`](../shared/di/src/commonMain/kotlin/com/example/umbrellatemplate/shared/di/BaseDependencyGraph.kt) extends `ObservabilityGraph`; platform graphs ([`AndroidDependencyGraph`](../shared/di/src/androidMain/kotlin/com/example/umbrellatemplate/shared/di/AndroidDependencyGraph.kt), [`IosDependencyGraph`](../shared/di/src/iosMain/kotlin/com/example/umbrellatemplate/shared/di/IosDependencyGraph.kt), [`NonMobileDependencyGraph`](../shared/di/src/nonMobileMain/kotlin/com/example/umbrellatemplate/shared/di/NonMobileDependencyGraph.kt)) and factories. **Android/desktop apps depend on this module, not umbrella.** |
| [`shared:umbrella`](../shared/umbrella) | **iOS-only packaging layer:** `SharedUmbrella.framework` + `export()` of shared APIs and `shared:di` (Swift sees `IosAppDependencyGraphFactory`). **Do not depend on umbrella from the JVM/Android/web app modules.** |
| [`sharedUI`](../sharedUI) | Compose Multiplatform UI library shared by all non-iOS app modules. |

**Android app:** [`androidApp`](../androidApp) → `implementation(projects.sharedUI)` + `implementation(projects.shared.di)`; [`MainActivity`](../androidApp/src/main/kotlin/com/example/umbrellatemplate/MainActivity.kt) uses [`AndroidDependencyGraphFactory`](../shared/di/src/androidMain/kotlin/com/example/umbrellatemplate/shared/di/AndroidDependencyGraphFactory.kt).

**Desktop (JVM) app:** [`desktopApp`](../desktopApp) → `projects.sharedUI` + `projects.shared.di`; [`main.kt`](../desktopApp/src/main/kotlin/com/example/umbrellatemplate/main.kt) uses [`NonMobileDependencyGraphFactory`](../shared/di/src/nonMobileMain/kotlin/com/example/umbrellatemplate/shared/di/NonMobileDependencyGraphFactory.kt).

**Web (JS + Wasm) app:** [`webApp`](../webApp) → `projects.sharedUI` + `projects.shared.di`; [`main.kt`](../webApp/src/webMain/kotlin/com/example/umbrellatemplate/main.kt) uses `NonMobileDependencyGraphFactory`.

**iOS app:** [`iosApp`](../iosApp/iosApp/ShareLayerDependency.swift) links `SharedUmbrella` and calls `IosAppDependencyGraphFactory.shared.createGraph()` ([`shared:di`](../shared/di/src/iosMain/kotlin/com/example/umbrellatemplate/shared/di/IosAppDependencyGraphFactory.kt), exported through umbrella).

**iOS Swift Package Manager (Kotlin `swiftPMDependencies`)**

Firebase on iOS is integrated via Kotlin **SwiftPM import** in [`platform-observability-firebase`](../platform-observability-firebase/build.gradle.kts) (`swiftPMDependencies { swiftPackage(...) }`, Firebase iOS SDK **12.13.0**). Kotlin uses `import swiftPMImport.UmbrellaTemplate.platform.observability.firebase.*` (not `cocoapods.*`). The Xcode app links Firebase through the generated local package [`iosApp/KotlinMultiplatformLinkedPackage`](../iosApp/KotlinMultiplatformLinkedPackage) (`integrateLinkagePackage`).

- **Resolve SPM after dependency changes:** `./gradlew :platform-observability-firebase:fetchSyntheticImportProjectPackages` (or Xcode **File → Packages → Resolve Package Versions** on `iosApp`).
- **Re-wire Xcode after Gradle/Xcode integration changes:** from the repo root,  
  `XCODEPROJ_PATH="$PWD/iosApp/iosApp.xcodeproj" GRADLE_PROJECT_PATH=":shared:umbrella" ./gradlew :shared:umbrella:integrateEmbedAndSign` and  
  `XCODEPROJ_PATH="$PWD/iosApp/iosApp.xcodeproj" GRADLE_PROJECT_PATH=":platform-observability-firebase" ./gradlew :platform-observability-firebase:integrateLinkagePackage`
- **Lockfiles:** commit [`.swiftpm-locks/`](../.swiftpm-locks/) (Gradle `serializeSwiftPMDependenciesMetadataForLockFiles`). Do **not** mix Firebase across CocoaPods and SPM in the same app.
- **`Undefined symbols` for `FIR*` / `GUL*`:** ensure `iosApp` does not still use a `Podfile` for Firebase; rebuild `:shared:umbrella:linkDebugFrameworkIosSimulatorArm64` and the Xcode **Compile Kotlin Framework** phase (`embedAndSignAppleFrameworkForXcode`). The firebase module keeps **`-ObjC`** linker options.
- **Intermittent `ld` / compiler-cache failures:** see [Disable native compiler caches](https://kotl.in/disable-native-cache) and clean `build/` + derived data.

---

## Overview

There are 3 common approaches for integrating platform observability providers (Firebase, Dynatrace, Datadog, OpenTelemetry, etc.) into a Kotlin Multiplatform architecture.

This document compares:

1. Platform adapters inside `shared/umbrella/<platform>Main`
2. Platform adapters directly inside each platform app
3. Dedicated provider modules (`platform-observability-firebase`, etc.)

---

# Option 1 — Platform Adapters Inside `shared/umbrella/<platform>Main`

## Example

```text
shared
└── umbrella
    ├── commonMain
    ├── androidMain
    │    └── FirebaseAnalyticsPlatform
    ├── iosMain
    │    └── FirebaseAnalyticsPlatform
    └── wasmJsMain
         └── DynatraceAnalyticsPlatform
```

---

## Characteristics

* Shared module owns:

    * provider adapters
    * platform implementations
    * graph composition
* App owns:

    * SDK initialization
    * runtime startup
    * singleton retrieval

---

## Pros

| Advantage                                   | Description                   |
| ------------------------------------------- | ----------------------------- |
| Simple architecture                         | Fewer Gradle modules          |
| Easier onboarding                           | Everything is close to shared |
| Good for small/medium teams                 | Less organizational overhead  |
| Platform source sets already exist          | Natural KMP placement         |
| Shared graph composition is straightforward | Easier Metro integration      |
| Fast implementation                         | Less ceremony                 |

---

## Cons

| Drawback                        | Description                                             |
| ------------------------------- | ------------------------------------------------------- |
| Shared becomes provider-aware   | Umbrella imports Firebase/Dynatrace SDKs                |
| Harder provider swapping        | Shared tied to vendor SDKs                              |
| Vendor leakage risk             | Firebase classes visible in umbrella                    |
| Less reusable shared foundation | Shared not fully vendor-neutral                         |
| Harder white-labeling           | Different clients may require different providers       |
| Build impact                    | Provider SDK changes may trigger umbrella recompilation |

---

## Best For

* Single app products
* Small/medium teams
* Firebase-only apps
* MVPs
* Faster delivery
* Organizations without dedicated platform teams

---

## Scalability

| Dimension                           | Rating |
| ----------------------------------- | ------ |
| Team scalability                    | Medium |
| Build scalability                   | Medium |
| Multi-provider scalability          | Medium |
| White-label scalability             | Low    |
| Long-term modularity                | Medium |
| Cross-platform provider flexibility | Medium |

---

## Recommendation

Recommended when:

* simplicity is preferred
* there is only one observability provider
* provider independence is not a major concern

---

# Option 2 — Platform Adapters Inside Platform Apps

## Example

```text
androidApp
├── (optional extra app-level @Provides)
└── depends on platform-observability-firebase   ← Firebase*Platform bindings live here in this repo

iosApp
└── IosAppDependencyGraphFactory → IosDependencyGraph (shared:di + platform-observability-firebase; Swift via shared:umbrella export)

jsApp
└── DynatraceAnalyticsPlatform   ← or depend on platform-observability-dynatrace when you add it
```

---

## Characteristics

* Shared remains completely provider-neutral
* Each app owns:

    * provider adapters
    * SDK bindings
    * runtime infrastructure
    * graph composition

---

## Pros

| Advantage                       | Description                           |
| ------------------------------- | ------------------------------------- |
| Shared remains pure             | No Firebase/Dynatrace leakage         |
| Maximum provider flexibility    | Every app can choose its own provider |
| Very strong boundaries          | Infrastructure belongs to apps        |
| Simplified shared Gradle graph  | Shared has no provider dependencies   |
| Easier provider experimentation | Per-app customization                 |
| Better platform ownership       | Apps control their runtime stack      |

---

## Cons

| Drawback                            | Description                           |
| ----------------------------------- | ------------------------------------- |
| Adapter duplication possible        | Android/iOS apps may duplicate logic  |
| Repeated DI setup                   | Similar bindings per app              |
| Less reusable provider integrations | Shared provider logic not centralized |
| Larger app modules                  | Infra code grows inside apps          |
| More setup across targets           | JS/JVM/Wasm each configure separately |

---

## Best For

* Multi-platform ecosystems
* Different providers per platform
* Strong app ownership
* Runtime infrastructure isolation
* Vendor-neutral shared platforms

---

## Scalability

| Dimension                           | Rating    |
| ----------------------------------- | --------- |
| Team scalability                    | High      |
| Build scalability                   | High      |
| Multi-provider scalability          | Very High |
| White-label scalability             | High      |
| Long-term modularity                | High      |
| Cross-platform provider flexibility | Very High |

---

## Recommendation

Recommended when:

* platforms use different providers
* infrastructure ownership belongs to platform teams
* shared must remain fully vendor-neutral

---

# Option 3 — Dedicated Provider Modules

## Example

```text
platform-observability-firebase
platform-observability-dynatrace
platform-observability-datadog
```

This template’s Firebase provider module is laid out as follows:

```text
platform-observability-firebase
│
├── src
│   │
│   ├── commonMain
│   │
│   ├── androidMain
│   │   │
│   │   ├── analytics
│   │   │    └── FirebaseAnalyticsPlatform.kt
│   │   │
│   │   ├── crash
│   │   │    └── FirebaseCrashPlatform.kt
│   │   │
│   │   ├── breadcrumbs
│   │   │    └── FirebaseBreadcrumbPlatform.kt
│   │   │
│   │   ├── performance
│   │   │    └── FirebasePerformancePlatform.kt
│   │   │
│   │   ├── remoteconfig
│   │   │    └── FirebaseRemoteConfigPlatform.kt
│   │   │
│   │   └── di
│   │        ├── FirebaseSdkBindings.kt          (@ContributesTo + @Provides)
│   │        └── FirebaseObservabilityBindings.kt
│   │
│   └── iosMain
│       │
│       ├── analytics
│       ├── crash
│       ├── breadcrumbs
│       ├── performance
│       ├── remoteconfig
│       └── di
│
└── build.gradle.kts
```

---

## Characteristics

* Provider integrations become reusable plugins/modules
* Shared remains provider-neutral
* Apps assemble providers through dependency composition

---

## Pros

| Advantage                         | Description                                 |
| --------------------------------- | ------------------------------------------- |
| Maximum modularity                | Providers isolated into independent modules |
| Reusable provider plugins         | Multiple apps can share integrations        |
| Excellent provider swapping       | Add/remove providers easily                 |
| Strongest architecture boundaries | Clean separation of concerns                |
| Best for platform organizations   | Dedicated ownership possible                |
| Easy multi-provider composition   | Firebase + Datadog + Dynatrace together     |
| Excellent white-label support     | Different clients use different modules     |
| Better testability                | Provider modules mock independently         |

---

## Cons

| Drawback                    | Description               |
| --------------------------- | ------------------------- |
| More Gradle modules         | Increased repo complexity |
| More architectural ceremony | Higher learning curve     |
| More DI composition setup   | Additional graph layers   |
| Potential over-engineering  | Too much for small teams  |
| Slightly slower onboarding  | More moving pieces        |

---

## Best For

* Enterprise organizations
* Platform teams
* Multi-app ecosystems
* White-label apps
* Large KMP organizations
* Long-lived platforms
* Multi-provider observability strategies

---

## Scalability

| Dimension                           | Rating    |
| ----------------------------------- | --------- |
| Team scalability                    | Very High |
| Build scalability                   | Very High |
| Multi-provider scalability          | Excellent |
| White-label scalability             | Excellent |
| Long-term modularity                | Excellent |
| Cross-platform provider flexibility | Excellent |

---

## Recommendation

Recommended when:

* many apps share infrastructure
* providers evolve independently
* vendor swapping matters
* observability becomes a platform capability

---

# Final Comparison Summary

| Architecture                  | Simplicity | Scalability | Vendor Isolation | Best For                          |
| ----------------------------- | ---------- | ----------- | ---------------- | --------------------------------- |
| Platform adapters in umbrella | High       | Medium      | Medium           | Small/medium KMP apps             |
| Platform adapters in apps     | Medium     | High        | High             | Multi-platform ecosystems         |
| Dedicated provider modules    | Lower      | Excellent   | Excellent        | Enterprise platform organizations |

---

# Final Recommendation

## Small/Medium Product Teams

Prefer:

```text
shared/umbrella/<platform>Main
```

because simplicity wins.

**Note:** this repository has moved Firebase adapters out of `shared/umbrella` into `platform-observability-firebase` (see [How this repository is wired today](#how-this-repository-is-wired-today-option-3)); the table above still describes the lighter-weight Option 1 style when you do not want separate provider Gradle modules.

---

## Multi-Platform Product Ecosystems

Prefer:

```text
platform app ownership
```

because infrastructure differs per platform.

---

## Enterprise Platform Organizations

Prefer:

```text
platform-observability-*
```

because providers become reusable infrastructure plugins.

## Testing

For this architecture, we recommend using the **`commonTest`** source set within each submodule (api, impl, spi) rather than creating dedicated `:tests` modules for every feature. This keeps tests close to the code they verify and simplifies internal visibility testing.

### Where to put your tests

| Module Type | Primary Test Location | Responsibility |
| :--- | :--- | :--- |
| **api** | `commonTest` | Verify data models, serialization, and extension functions. |
| **impl** | `commonTest` | **Primary Unit Testing.** Mock the SPI and verify business logic orchestration. |
| **spi** | `commonTest` | Verify platform-neutral contracts and shared SPI logic. |
| **platform-*** | `androidMain/test` & `iosTest` | Integration tests: Verify DI graph health and SDK mapping logic. |

### Integration Tests & Test Utilities

Create dedicated testing modules (e.g., `:shared:core:testing`) only when you need to share "Fakes" or "Mocks" across multiple independent features, or when performing full end-to-end integration tests that span multiple `impl` modules.
