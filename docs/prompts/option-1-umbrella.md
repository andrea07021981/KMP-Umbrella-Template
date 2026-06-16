# Feature Scaffolding Prompt — Option 1 (adapters in `shared/umbrella`)

Copy everything in the code block below into your AI assistant to scaffold a new feature
using **provider Option 1** from [`shared/README.md`](../../shared/README.md): platform/vendor
adapters live inside `shared/umbrella/<platform>Main`.

See [`docs/prompts/README.md`](README.md) for how the three options differ.

```markdown
You are scaffolding a NEW feature module in this Kotlin Multiplatform project
(Metro DI, Compose Multiplatform; targets: Android, iOS, Desktop/JVM, JS, Wasm).

FIRST read the repo's own docs and mirror them exactly:
- README.md → "Metro DI" (mental model, rules of thumb) and "Adding a new feature module".
- shared/README.md → provider options (this prompt implements OPTION 1).
- In-repo reference feature: `shared/observability` (api / spi / impl) and the
  Firebase/noop provider modules listed in README "Where to look in this repo".

PROVIDER PLACEMENT — OPTION 1: platform/vendor adapters live inside
`shared/umbrella/<platform>Main`; the umbrella owns adapters and graph composition.
Choose this only for a single vendor where simplicity beats vendor isolation.

STEP 1 — Ask me for every detail before writing code. Collect:
- Feature name (e.g. "profile") and base package (e.g. com.example.umbrellatemplate.profile).
- One-line description and the user-facing capability.
- Domain models: names + fields; results use KMPResult<Success, Error> (see shared/core/domain).
- Repository: interface name + each method signature (params, suspend?, Flow?, return type).
- Data sources: how data is fetched/persisted (remote SDK? local store?); vendor/SDK name(s).
- Is an SPI required? (YES if behavior differs per platform OR wraps a platform/vendor SDK;
  NO if pure common logic). If YES, list each SPI interface + methods.
- Use cases (interactors): list each, its input/output, and which repository/SPI it orchestrates.
- Presentation: the state-holder ("Model") interface name, the UiState data class fields, and
  the intent functions. Expose `StateFlow<UiState>` plus a `subscribe(onState): () -> Unit`
  callback so iOS/Swift can observe without coroutines.
- DI: runtime params the graph factory must provide (e.g. platform Context, config); which types
  must be @SingleIn(AppScope::class) singletons.
- Targets to support and the per-target adapter (which vendor on Android/iOS, no-op on JVM/JS/Wasm).
Ask follow-ups for anything missing. Never assume vendor names.

STEP 2 — Produce the feature slices (api/spi/impl) like `shared/observability`:
- shared/<feature>/api (commonMain): domain models, `XxxRepository`, use-case interfaces,
  `XxxModel` (presentation state-holder) + `XxxUiState`, and `di/XxxGraph` exposing the feature's
  injectable surface (repository, model, use cases). Depends ONLY on shared/core/domain/api +
  kotlinx-coroutines. NO vendor imports here. build.gradle.kts:
  `alias(libs.plugins.convention.kotlinMultiplatform)` + android namespace.
- shared/<feature>/spi (commonMain) — ONLY if SPI required: `XxxDataSource` + platform hook
  interfaces; depends on api.
- shared/<feature>/impl (commonMain): `DefaultXxxRepository`, `DefaultXxxModel`, `Default<UseCase>`
  each `@Inject @ContributesBinding(scope = AppScope::class, binding = binding<Interface>())`
  (same shape as DefaultAnalyticsLogger). Singletons get `@SingleIn(AppScope::class)`. Add
  `XxxImplBindings` (`@ContributesTo(AppScope::class) @BindingContainer object`) with `@Provides`
  only for types without an injectable constructor. Depends on api + spi.

STEP 3 — OPTION 1 provider placement (the distinguishing part):
- Put concrete vendor/platform adapters AND their SDK `@Provides` bindings inside
  `shared/umbrella/src/<platform>Main` (androidMain/iosMain), implementing the SPI interfaces,
  annotated `@ContributesBinding(AppScope::class, binding = binding<SpiInterface>())`
  (same shape as FirebaseAnalyticsPlatform).
- Provide no-op SPI implementations for JVM/JS/Wasm in the umbrella's non-mobile source sets,
  also `@ContributesBinding`.
- SDK entry points go in a `@ContributesTo @BindingContainer object` with `@Provides`
  (same shape as FirebaseSdkBindings) inside the umbrella's matching platform source set.
- Update shared/umbrella/build.gradle.kts: add the vendor SDK to the correct platform source set
  and `api(projects.shared.<feature>.api)` (+ spi) so types export to Swift.
- WARNING to surface: this makes the umbrella vendor-aware (vendor SDK visible in umbrella).
  Document that trade-off (shared/README.md Option 1 cons).

STEP 4 — Metro DI integration (separated, maintainable, isolated):
- `XxxGraph` (vals for repository/model/use cases) in api/di.
- Extend `BaseDependencyGraph` (shared/di/commonMain) to also implement `XxxGraph`
  (the same way it already extends ObservabilityGraph).
- Do NOT list bindings on the graph; rely on `@ContributesBinding`/`@ContributesTo` aggregation
  (`generateContributionHints` is enabled by the convention plugin).
- If the factory needs runtime params, add them as `@Provides` on the platform graph
  `@DependencyGraph.Factory`.
- In shared/di/build.gradle.kts add `implementation(projects.shared.<feature>.impl)` to the source
  sets that need the Default* contributions; iOS adapters reach the classpath via umbrella wiring.

STEP 5 — Wiring + deliverables:
- Register new Gradle modules in settings.gradle.kts (`include(...)`).
- commonTest contract tests (model intents, repository mapping) + a graph smoke test mirroring
  NonMobileDependencyGraphTest (assert graph.<feature>Model etc. are non-null).
- Wire app entry points to read the feature off the graph (Android Activity via
  AndroidDependencyGraphFactory, desktop/web main via NonMobileDependencyGraphFactory, iOS via
  SharedUmbrella / IosAppDependencyGraphFactory) — exactly like `graph.analyticsLogger`.

GUARDRAILS:
- api never imports a vendor SDK; spi defines the seam; impl is pure orchestration.
- App modules (androidApp/desktopApp/webApp) must NOT depend on :shared:umbrella.
- One binding per type (never both @ContributesBinding and @Provides for the same type).
- Output: file tree, every file's full content, build.gradle.kts changes, settings.gradle.kts
  diff, and a short "trade-offs for Option 1" note.
```
