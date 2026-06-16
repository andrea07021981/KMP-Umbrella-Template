# Feature Scaffolding Prompt — Option 2 (adapters in each platform app)

Copy everything in the code block below into your AI assistant to scaffold a new feature
using **provider Option 2** from [`shared/README.md`](../../shared/README.md): each platform app
owns its vendor/platform adapters; the shared layer stays fully vendor-neutral.

See [`docs/prompts/README.md`](README.md) for how the three options differ.

```markdown
You are scaffolding a NEW feature module in this Kotlin Multiplatform project
(Metro DI, Compose Multiplatform; targets: Android, iOS, Desktop/JVM, JS, Wasm).

FIRST read the repo's own docs and mirror them exactly:
- README.md → "Metro DI" and "Adding a new feature module".
- shared/README.md → provider options (this prompt implements OPTION 2).
- In-repo reference feature: `shared/observability` (api / spi / impl) and the Firebase/noop
  provider modules listed in README "Where to look in this repo".

PROVIDER PLACEMENT — OPTION 2: each platform APP owns its vendor/platform adapters and SDK
bindings; the shared layer stays 100% vendor-neutral. Choose this when platforms may use
different providers and infra ownership belongs to the app teams.

STEP 1 — Ask me for every detail before writing code. Collect:
- Feature name and base package.
- One-line description and user-facing capability.
- Domain models: names + fields; result type KMPResult<Success, Error>.
- Repository: interface name + each method signature.
- Data sources: source of truth per platform; which vendor/SDK each app uses (may differ per app).
- Is an SPI required? (For Option 2 this is almost always YES, since the app supplies the
  implementation.) List each SPI interface + methods.
- Use cases: list each, input/output, what it orchestrates.
- Presentation: `XxxModel` interface + `XxxUiState` fields + intent functions; expose
  `StateFlow<UiState>` plus `subscribe(onState): () -> Unit` for iOS.
- DI: runtime params the graph factory must provide per app (Context/config); singletons.
- Per-app provider matrix: androidApp → which adapter; iosApp → which adapter; desktopApp/webApp →
  which adapter or no-op.
Ask follow-ups for anything missing; never assume vendors.

STEP 2 — Produce the shared feature slices (vendor-neutral), like `shared/observability`:
- shared/<feature>/api: domain models, `XxxRepository`, use-case interfaces, `XxxModel` +
  `XxxUiState`, `di/XxxGraph`. Depends only on shared/core/domain/api + coroutines.
- shared/<feature>/spi: `XxxDataSource` + platform hook interfaces (REQUIRED here, since apps
  implement them). Depends on api.
- shared/<feature>/impl: `DefaultXxxRepository`, `DefaultXxxModel`, `Default<UseCase>` with
  `@Inject @ContributesBinding(AppScope::class, binding = binding<Interface>())`; singletons
  `@SingleIn(AppScope::class)`; `XxxImplBindings` (`@ContributesTo @BindingContainer`) for
  non-constructable types. Depends on api + spi. NOTE: impl contains NO vendor code.

STEP 3 — OPTION 2 provider placement (the distinguishing part):
- Implement the SPI adapters INSIDE each platform app module:
  - androidApp/src/main/...: `<Vendor>XxxDataSource` (+ platform hooks) implementing the SPI,
    annotated `@ContributesBinding(AppScope::class, binding = binding<SpiInterface>())`, plus a
    `@ContributesTo @BindingContainer object` with `@Provides` for the SDK entry points
    (same shapes as FirebaseAnalyticsPlatform and FirebaseSdkBindings).
  - iosApp: contribute iOS adapters through the app's Kotlin source set; document the iOS path
    through SharedUmbrella / IosAppDependencyGraphFactory.
  - desktopApp/webApp: provide no-op SPI implementations (also `@ContributesBinding`).
- Update each app's build.gradle.kts to add ONLY that app's vendor SDK dependency.
- App-local contributions are aggregated by the platform graph automatically.

STEP 4 — Metro DI integration (separated, maintainable, isolated):
- `XxxGraph` (vals for repository/model/use cases) in api/di; `BaseDependencyGraph` extends it
  (the same way it already extends ObservabilityGraph).
- shared/di stays vendor-neutral: it carries `implementation(projects.shared.<feature>.impl)` but
  NOT any provider; the app modules put the adapters on the classpath.
- Provide runtime params via `@Provides` on the platform graph `@DependencyGraph.Factory`.
- Rely on aggregation + `generateContributionHints`; no manual binding lists on the graph.

STEP 5 — Wiring + deliverables:
- settings.gradle.kts includes for any new shared modules.
- commonTest contract tests + a non-mobile graph smoke test (mirroring NonMobileDependencyGraphTest)
  using the no-op app adapters.
- App entry points read the feature off the graph (`graph.<feature>Model`, etc.), like
  `graph.analyticsLogger`.

GUARDRAILS:
- shared/api, shared/spi, shared/impl import ZERO vendor SDKs (the whole point of Option 2).
- App modules still must NOT depend on :shared:umbrella (umbrella is iOS packaging only).
- One binding per type. api defines contracts; spi defines seams; apps supply implementations.
- Output: file tree, full file contents, per-app build.gradle.kts changes, settings.gradle.kts
  diff, and a "trade-offs for Option 2 (possible adapter duplication across apps)" note.
```
