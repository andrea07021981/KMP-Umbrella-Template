# Feature Scaffolding Prompt — Option 3 (dedicated provider modules)

Copy everything in the code block below into your AI assistant to scaffold a new feature
using **provider Option 3** from [`shared/README.md`](../../shared/README.md): dedicated
`platform-<feature>-<vendor>` / `platform-<feature>-noop` modules own all vendor adapters.
This matches how this repo already wires observability and is the recommended default.

See [`docs/prompts/README.md`](README.md) for how the three options differ.

```markdown
You are scaffolding a NEW feature module in this Kotlin Multiplatform project
(Metro DI, Compose Multiplatform; targets: Android, iOS, Desktop/JVM, JS, Wasm).

FIRST read the repo's own docs and mirror them exactly:
- README.md → "Metro DI" (mental model, rules of thumb) and "Adding a new feature module".
- shared/README.md → provider options (this prompt implements OPTION 3, the repo's current style).
- In-repo reference modules: `shared/observability` (api / spi / impl),
  `platform-observability-firebase` (vendor adapters + SDK @Provides), and
  `platform-observability-noop` (JVM/JS/Wasm no-ops). See README "Where to look in this repo".

PROVIDER PLACEMENT — OPTION 3: dedicated provider modules
(`platform-<feature>-<vendor>`, `platform-<feature>-noop`) own all vendor/platform adapters;
the shared layer is fully vendor-neutral. Prefer this for multi-app, multi-provider, or
white-label scenarios. It matches how this repo already wires observability.

STEP 1 — Ask me for every detail before writing code. Collect:
- Feature name and base package (feature: com.example.umbrellatemplate.<feature>;
  providers: com.example.umbrellatemplate.platform.<feature>.<vendor>).
- One-line description and user-facing capability.
- Domain models: names + fields; result type KMPResult<Success, Error>.
- Repository: interface name + each method signature (suspend/Flow/return).
- Data sources: backing source(s) and the vendor/SDK for each.
- Is an SPI required? (YES if wrapping a platform/vendor SDK or per-platform behavior — required
  here so providers can implement it.) List each SPI interface + methods.
- Use cases (interactors): each one's input/output and what it orchestrates.
- Presentation: `XxxModel` interface, `XxxUiState` fields, intent functions; expose
  `StateFlow<UiState>` plus `subscribe(onState): () -> Unit` for iOS; note if the model is @SingleIn.
- DI runtime params for the graph factory (Context/config); which types are @SingleIn(AppScope).
- Provider matrix: which `platform-<feature>-<vendor>` module(s) to create, which targets each
  supports, and a `platform-<feature>-noop` for JVM/JS/Wasm.
Ask follow-ups for anything missing; never assume vendors.

STEP 2 — Produce the shared feature slices (vendor-neutral), like `shared/observability`:
- shared/<feature>/api: domain models, `XxxRepository`, use-case interfaces, `XxxModel` +
  `XxxUiState`, `di/XxxGraph` (vals: repository, model, use cases). Depends only on
  shared/core/domain/api + coroutines.
- shared/<feature>/spi: `XxxDataSource` + platform hooks. Depends on api.
- shared/<feature>/impl: `DefaultXxxRepository` (delegates to `XxxDataSource`), `DefaultXxxModel`
  (state holder: MutableStateFlow + intents + an init block that collects repository flows),
  `Default<UseCase>` — all `@Inject @ContributesBinding(AppScope, binding<Interface>())`;
  `@SingleIn(AppScope)` for the model/singletons; `XxxImplBindings`
  (`@ContributesTo @BindingContainer`) only for non-constructable types. Depends on api + spi.

STEP 3 — OPTION 3 provider placement (the distinguishing part):
- Create `platform-<feature>-<vendor>` at repo root with `src/commonMain` + platform source sets:
  - `<Vendor>XxxDataSource` implements `XxxDataSource`, annotated
    `@Inject @ContributesBinding(AppScope, binding<XxxDataSource>())`.
  - Platform hook adapters (androidMain/iosMain) implement SPI hooks with `@ContributesBinding`,
    plus a `@ContributesTo @BindingContainer object <Vendor>SdkBindings` with `@Provides` for SDK
    entry points (same shapes as FirebaseAnalyticsPlatform and FirebaseSdkBindings).
  - build.gradle.kts: `alias(libs.plugins.convention.kotlinMultiplatform)`,
    `api(projects.shared.<feature>.spi)`, vendor SDK deps in the right source set, android namespace.
- Create `platform-<feature>-noop` with `@ContributesBinding` no-op SPI implementations for
  JVM/JS/Wasm (mirror platform-observability-noop).

STEP 4 — Metro DI integration (separated, maintainable, isolated):
- `XxxGraph` in api/di; extend `BaseDependencyGraph` (shared/di/commonMain) to also implement
  `XxxGraph` (the same way it already extends ObservabilityGraph).
- The graph declares scope only; do NOT list bindings — Metro aggregates `@ContributesBinding`/
  `@ContributesTo` across modules (`generateContributionHints` from the convention plugin).
- Add runtime params via `@Provides` on each platform graph `@DependencyGraph.Factory` if needed.
- In shared/di/build.gradle.kts, wire modules per source set EXACTLY like the observability wiring:
  - androidMain/appleMain: `implementation(projects.platform<Feature><Vendor>)` +
    `implementation(projects.shared.<feature>Impl)`
  - nonMobileMain: `implementation(projects.platform<Feature>Noop)` +
    `implementation(projects.shared.<feature>Impl)`
- iOS export: add `api(projects.shared.<feature>Api)` (+ spi if Swift needs it) to
  shared/umbrella/build.gradle.kts `commonMain` and the framework `export(...)` list so Swift
  sees the feature graph types through SharedUmbrella.

STEP 5 — Wiring + deliverables:
- settings.gradle.kts: `include(":shared:<feature>:api", ":shared:<feature>:spi",
  ":shared:<feature>:impl", ":platform-<feature>-<vendor>", ":platform-<feature>-noop")`.
- Tests: commonTest contract tests (model intents + repository->datasource mapping) and a
  NonMobile graph smoke test asserting `graph.<feature>Model`, `graph.<feature>Repository`,
  and each use case are non-null (mirror NonMobileDependencyGraphTest).
- App entry points read the feature off the graph: Android (AndroidDependencyGraphFactory),
  desktop/web (NonMobileDependencyGraphFactory), iOS via SharedUmbrella
  (IosAppDependencyGraphFactory) — exactly like the template's `graph.analyticsLogger`.

GUARDRAILS:
- api/spi/impl import ZERO vendor SDKs; only the platform-<feature>-* modules touch SDKs.
- App modules (androidApp/desktopApp/webApp) must NOT depend on :shared:umbrella.
- One binding per type (never both @ContributesBinding and @Provides for the same type).
- Output: full file tree, every file's content, all build.gradle.kts changes, the
  settings.gradle.kts diff, and a "trade-offs for Option 3 (more modules / more ceremony)" note.
```
