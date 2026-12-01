# Feature Scaffolding Prompts

Reusable AI prompts for scaffolding a new feature module in this template, following the
clean-architecture + Metro DI approach documented in the root [`README.md`](../../README.md)
("Metro DI" and "Adding a new feature module") and the provider options in
[`shared/README.md`](../../shared/README.md).

Each prompt produces the same layered feature (api / spi / impl with a repository, use cases,
and a presentation state-holder "Model"), wired into Metro so bindings stay separated,
maintainable, and isolated. The prompts differ only in **where the vendor/platform adapters
physically live**.

## Prompts

| Prompt | Provider placement | Best for |
|--------|--------------------|----------|
| [Option 1 — umbrella](option-1-umbrella.md) | adapters in `shared/umbrella/<platform>Main` | single-vendor MVPs; simplicity over isolation |
| [Option 2 — apps](option-2-app.md) | adapters in each platform app | different providers per platform; app-team ownership |
| [Option 3 — provider modules](option-3-provider-modules.md) | dedicated `platform-<feature>-*` modules | multi-app / white-label (the repo's current style) |

## What they share

- **Layering** (mirrors `shared/observability`): `api` (domain models, repository, use-case
  interfaces, presentation Model + UiState, `di/XxxGraph`) → `spi` (data source + platform hooks)
  → `impl` (`Default*` `@ContributesBinding` types + a `@BindingContainer` for non-constructable
  types).
- **Data layer**: an `XxxDataSource` (SPI) and a `DefaultXxxRepository` that delegates to it.
- **Use cases**: interactor interfaces in `api`, `Default*` implementations in `impl`.
- **Presentation**: an `XxxModel` state-holder exposing `StateFlow<UiState>` plus a
  `subscribe(onState)` callback for iOS/Swift.
- **Metro DI**: a feature `XxxGraph` interface folded into `BaseDependencyGraph`; bindings
  aggregated via `@ContributesBinding` / `@ContributesTo` (`generateContributionHints` is enabled
  by the convention plugin) — no manual binding lists on the graph. For multi-feature plugins
  (e.g. screen/`PresenterRegistration`-style registries), prefer `@ContributesIntoSet(Scope)` per
  feature impl and fold `Set<T>` in a graph `@Provides` (`firstNotNullOfOrNull`); use `@IntoSet`
  only for non-constructable contributions — see root README “Metro DI” §4.

## What differs

Only the **provider/data-source placement and the Gradle wiring**:

- **Option 1** puts adapters and SDK `@Provides` in `shared/umbrella` (umbrella becomes
  vendor-aware).
- **Option 2** puts adapters in each app module (shared stays vendor-neutral; adapters may be
  duplicated across apps).
- **Option 3** puts adapters in dedicated `platform-<feature>-<vendor>` modules plus a
  `platform-<feature>-noop`, wired per source set in `shared/di/build.gradle.kts`.

## How to use

1. Pick the option that matches your needs (Option 3 is the repo default).
2. Copy the fenced prompt from that file into your AI assistant.
3. Answer the STEP 1 questionnaire (feature name, models, repository, SPI, use cases,
   presentation, DI params, targets/providers).
4. Review the generated modules against the guardrails in the prompt before building.
