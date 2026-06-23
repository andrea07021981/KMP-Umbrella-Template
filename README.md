# UmbrellaTemplate

> **Advanced KMP starter** — modular observability (api / spi / impl), Metro DI, and Firebase (Android + iOS SPM). Not a minimal blank Compose app; see [shared/README.md](shared/README.md) for architecture rationale.

Kotlin Multiplatform starter with **modular observability** (api / spi / impl), **Metro DI** composition in [`shared:di`](shared/di), and an **iOS-only** [`shared:umbrella`](shared/umbrella) framework. Targets Android, iOS, Desktop (JVM), JS, and Wasm.

For architecture decisions and provider options, see **[shared/README.md](shared/README.md)**. For broader modularization context, see [Android at scale @Square](https://ralf-wondratschek.com/presentation/android-at-scale-at-square.html). For clone/setup/rename/Firebase, see **[docs/TEMPLATE.md](docs/TEMPLATE.md)**. To contribute, see **[CONTRIBUTING.md](CONTRIBUTING.md)**.

> **Kotlin 2.4.0-RC** is required today for iOS Firebase via Kotlin `swiftPMDependencies`. Upgrade to stable 2.4.x in [`gradle/libs.versions.toml`](gradle/libs.versions.toml) when available.

## Prerequisites

- **JDK 21**
- **Android Studio** (latest stable)
- **Xcode 16+** (for iOS)
- Firebase Android config: [`androidApp/google-services.json`](androidApp/google-services.json) (copy from [`androidApp/google-services.json.example`](androidApp/google-services.json.example); the real file is gitignored)

## Module map

This project follows the [new JetBrains KMP default structure](https://blog.jetbrains.com/kotlin/2026/05/new-kmp-default-structure/): one shared UI library + per-platform entry-point modules.

| Module | Role |
|--------|------|
| [`sharedUI`](sharedUI) | Compose Multiplatform UI library — consumed by `androidApp`, `desktopApp`, `webApp` |
| [`androidApp`](androidApp) | Android application entry point (Firebase plugins applied here) |
| [`desktopApp`](desktopApp) | Desktop (JVM) Compose application |
| [`webApp`](webApp) | Browser (JS + Wasm) Compose application |
| [`iosApp`](iosApp) | Xcode/SwiftUI application; links `SharedUmbrella.framework` |
| [`shared:di`](shared/di) | Metro graphs and factories — **use on Android/desktop/web** |
| [`shared:umbrella`](shared/umbrella) | `SharedUmbrella.framework` + API exports — **iOS only; the app modules must not depend on it** |
| [`platform-observability-firebase`](platform-observability-firebase) | Firebase SPI adapters and bindings |
| [`platform-observability-noop`](platform-observability-noop) | No-op observability for JVM / JS / Wasm |
| [`shared/observability`](shared/observability) | `api`, `spi`, `impl` feature slices |
| [`shared/core`](shared/core) | Domain, foundation, logger modules |
| [`build-logic`](build-logic) | Convention plugins |

## Architecture (short)

- **Android / JVM / JS / Wasm app modules** depend on `sharedUI` (Compose UI) **+** `shared:di` (Metro graphs); feature code uses `observability-api` types via `sharedUI`'s `api` exposure.
- **iOS:** `iosApp` links `SharedUmbrella`; Swift calls `IosAppDependencyGraphFactory` (exported from `shared:di` through umbrella).
- **Providers** (`platform-observability-*`) supply bindings only; they do not own the app graph.

Each app module (`androidApp`, `desktopApp`, `webApp`) has a Gradle guard that prevents accidental dependencies on `:shared:umbrella`.

## Metro DI

This template uses [Metro](https://zacsweers.github.io/metro/latest/) with **aggregation** (Anvil-style): implementations in feature/provider modules **contribute** into a single app scope graph in [`shared:di`](shared/di). The KMP convention plugin enables `generateContributionHints` so bindings merge across modules without listing every class on the graph.

Official docs: [Quick Start](https://zacsweers.github.io/metro/latest/quickstart/) · [Aggregation](https://zacsweers.github.io/metro/latest/aggregation/)

### Mental model

| Piece | Role in this repo |
|-------|-------------------|
| `@DependencyGraph(scope = …)` | Declares the app graph; Metro merges all contributions for that scope |
| `@ContributesBinding` | “This **class** is the implementation of interface X” |
| `@ContributesTo` + `@BindingContainer` | “This **module object** provides things Metro cannot construct from a constructor” (`@Provides`) |
| `@Inject` | Optional on `@ContributesBinding` types (implicit inject is on by default); required when you have multiple constructors |
| `binding<Interface>()` | Use when the bound type is not the only supertype, or you need an explicit binding target |

**Rule of thumb:** prefer `@ContributesBinding` on your own types; use `@ContributesTo` + `@Provides` only for third-party SDKs, factories, or conditional wiring.

### 1. App graph (`shared:di`)

The graph declares **scope only** — no `bindingContainers` list. Platform-specific graphs pick up whatever is on their compile classpath (Firebase on Android/iOS, noop on JVM/JS/Wasm).

```kotlin
@DependencyGraph(scope = AppScope::class)
interface AndroidDependencyGraph : BaseDependencyGraph {

    @DependencyGraph.Factory
    fun interface Factory {
        fun create(): AndroidDependencyGraph
    }
}
```

Expose dependencies via graph interfaces ([`ObservabilityGraph`](shared/observability/api/src/commonMain/kotlin/com/example/umbrellatemplate/observability/di/ObservabilityGraph.kt), [`BaseDependencyGraph`](shared/di/src/commonMain/kotlin/com/example/umbrellatemplate/shared/di/BaseDependencyGraph.kt)), then create the graph from the app:

```kotlin
val graph = AndroidDependencyGraphFactory.createGraph()
graph.analyticsLogger.track(myEvent)
```

### 2. `@ContributesBinding` — your implementations

Use on classes you own: feature **impl** (`DefaultAnalyticsLogger`), **platform** adapters (`FirebaseAnalyticsPlatform`), or no-ops (`NoOpAnalyticsLogger`).

Metro injects constructor parameters automatically; `@Inject` is optional unless you need to be explicit.

```kotlin
@ContributesBinding(
    scope = AppScope::class,
    binding = binding<AnalyticsLogger>(),
)
class DefaultAnalyticsLogger(
    private val platform: AnalyticsPlatform,
) : AnalyticsLogger { /* … */ }
```

Platform adapter (SPI) — same pattern; Firebase SDK types come from a `@Provides` container (below):

```kotlin
@ContributesBinding(
    scope = AppScope::class,
    binding = binding<AnalyticsPlatform>(),
)
class FirebaseAnalyticsPlatform(
    private val firebase: FirebaseAnalytics,
) : AnalyticsPlatform { /* … */ }
```

Use `binding<SomeInterface>()` when the implementation has **multiple supertypes** or you bind to an interface that is not the only parent.

### 3. `@ContributesTo` + `@BindingContainer` + `@Provides` — manual wiring

Use when there is **no injectable constructor**: third-party SDK entry points, `object` factories, or **choosing between qualified bindings**.

```kotlin
@ContributesTo(AppScope::class)
@BindingContainer
object FirebaseSdkBindings {

    @Provides
    fun provideFirebaseAnalytics(): FirebaseAnalytics = Firebase.analytics
}
```

Debug vs release selection (qualifiers `@Debug` / `@Release` on contributed `CrashPlatform` types):

```kotlin
@ContributesTo(AppScope::class)
@BindingContainer
object FirebaseObservabilityBindings {

    @Provides
    fun provideCrashPlatform(
        @Debug debugVersion: CrashPlatform,
        @Release releaseVersion: CrashPlatform,
    ): CrashPlatform = if (isDebug) debugVersion else releaseVersion
}
```

Kermit `Logger` is provided here; `DefaultKMPLogger` is a `@ContributesBinding` that receives it — see [`LoggerBindings`](shared/core/logger/impl/src/commonMain/kotlin/com/example/umbrellatemplate/core/logger/di/LoggerBindings.kt).

### 4. Scoping and singletons

```kotlin
@SingleIn(AppScope::class)
@ContributesBinding(scope = AppScope::class, binding = binding<KMPLogger>())
class DefaultKMPLogger(private val logger: Logger) : KMPLogger
```

### 5. Adding a new feature module

1. Define API in `shared/<feature>/api` (interfaces the graph exposes).
2. Implement with `@ContributesBinding(AppScope::class)` in `impl` (or in a `platform-*` module for platform code).
3. Add `implementation(projects.shared.<feature>.impl)` (or the platform module) to the matching source set in [`shared/di/build.gradle.kts`](shared/di/build.gradle.kts).
4. Extend `BaseDependencyGraph` / `ObservabilityGraph` with new `val` properties — Metro will require bindings for them at compile time.

Do **not** duplicate the same binding with both `@ContributesBinding` and `@Provides` for the same type.

For ready-to-use AI prompts that scaffold a full feature (api / spi / impl with data layer, use cases, presentation, and Metro wiring) for each provider option, see [`docs/prompts`](docs/prompts/README.md).

### 6. Where to look in this repo

| Pattern | Example |
|---------|---------|
| Graph + factory | [`shared/di`](shared/di) |
| Feature facade `@ContributesBinding` | [`shared/observability/impl`](shared/observability/impl) |
| Firebase SDK `@Provides` | [`FirebaseSdkBindings`](platform-observability-firebase/src/androidMain/kotlin/com/example/umbrellatemplate/platform/observability/firebase/di/FirebaseSdkBindings.kt) |
| Platform `@ContributesBinding` | [`FirebaseAnalyticsPlatform`](platform-observability-firebase/src/androidMain/kotlin/com/example/umbrellatemplate/platform/observability/firebase/analytics/FirebaseAnalyticsPlatform.kt) |
| JVM/JS/Wasm no-ops | [`platform-observability-noop`](platform-observability-noop) |

## Quickstart

1. Clone the repo.
2. Copy `androidApp/google-services.json.example` → `androidApp/google-services.json` and replace placeholders with your Firebase Android app config.
3. **Android:** `./gradlew :androidApp:assembleDebug`
4. **Desktop:** `./gradlew :desktopApp:run`
5. **iOS:** See [docs/TEMPLATE.md — Firebase iOS](docs/TEMPLATE.md#firebase-ios) (SPM resolve + Xcode).

Optional: rename package with [`scripts/rename-package.sh`](scripts/rename-package.sh) (see TEMPLATE.md).

## Build and run

### Android

```shell
./gradlew :androidApp:assembleDebug
```

### Desktop (JVM)

```shell
./gradlew :desktopApp:run
```

### Web

Wasm (recommended):

```shell
./gradlew :webApp:wasmJsBrowserDevelopmentRun
```

JS (older browsers):

```shell
./gradlew :webApp:jsBrowserDevelopmentRun
```

### iOS

Open [`iosApp`](iosApp) in Xcode and run, after resolving Kotlin frameworks (see [docs/TEMPLATE.md](docs/TEMPLATE.md)).

## CI (Fastlane)

CI is orchestrated with [Fastlane](https://fastlane.tools/) lanes (build/test only, no store deploy). Install once with `bundle install`, then run the same checks as GitHub Actions:

```shell
bundle exec fastlane ci_android
bundle exec fastlane ci_desktop
bundle exec fastlane ci_web
bundle exec fastlane ci_ios    # macOS only
bundle exec fastlane ci_all    # all platforms; skips iOS off macOS
```

See [CONTRIBUTING.md — Fastlane CI](CONTRIBUTING.md#fastlane-ci) for the lane ↔ job mapping.

## Learn more

- [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html)
- [Compose Multiplatform](https://github.com/JetBrains/compose-multiplatform/)
- [Metro](https://zacsweers.github.io/metro/latest/)
- [Contributing](CONTRIBUTING.md) · [Security](SECURITY.md)

## License

This project is licensed under the **[Apache License 2.0](LICENSE)**.

You may use, modify, and distribute this template — including in **proprietary commercial applications** — as long as you comply with the license (retain copyright notices, state changes where required, and include a copy of the license in distributions that ship the licensed code). No additional permission is required from the maintainer.

See [LICENSE](LICENSE) for the full legal text.
