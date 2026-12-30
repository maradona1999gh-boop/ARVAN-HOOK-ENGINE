# ARVAN HOOK ENGINE — Offline Premium Product Audit

Audit baseline: `main` at `ff2190c7a3ff84337093382f415daf0701eaa44e` (2026-12-30)

## Product decisions

- Android-first application.
- Core product must work fully offline.
- No required API key, paid inference endpoint, cloud server, or always-on computer.
- Scope includes every existing module and shared infrastructure.
- Retired modules remain retired: Story Studio, hook notes, and hook history.

## Current repository inventory

The current app is a Kotlin / Jetpack Compose Android application (applicationId `com.arvan.hookengine`, minSdk 24, targetSdk 35, versionName 3.1).

Current user-facing modules found in `MainActivity.kt`:
1. Hook generator
2. Academy
3. Formula bank
4. Campaign workshop
5. Scenario studio
6. Scenario pattern bank
7. Anti-cliché creative lab
8. Campaign idea lab

Source files currently present:
- `MainActivity.kt` — 629 lines; contains app navigation, theme, home UI, hook generation/scoring, academy/formula UI, and campaign workshop logic.
- `AdvancedAcademy.kt` — 29-lesson content extension.
- `AdvancedFormulas.kt` — formula content extension.
- `CampaignIdeaLab.kt` — campaign idea lab UI and rule-based prompts.
- `CreativeLab.kt` — anti-cliché learning and rule-based ideation UI.
- `ScenarioStudio.kt` — scenario studio and scenario pattern bank.
- Seven bundled Persian font files and their license notices are present.

## Confirmed technical findings

### Architecture and maintainability
- Core business logic and presentation are substantially coupled in a large Compose activity file.
- The current implementation has no clearly separated domain/use-case/repository layers.
- The inspected repository tree contains no `app/src/test` or `app/src/androidTest` suite and no Gradle wrapper scripts.
- Module-local UI state is used for several tools; a shared campaign/project model and consistent persistence layer are not yet evident.
- Existing app preferences persist theme and academy completion. The retired hook-history preference is explicitly cleared.

### Engine maturity
- Hook generation, scoring, and similarity calculations currently live in the activity source file.
- Several outputs are generated through predefined rules and patterns. The creative lab's angle list is fixed rather than a generative language model.
- The campaign idea lab explicitly describes itself as offline and rule-based and does not claim live market or competitor research.
- These constraints are compatible with the offline decision, but the engines need richer structured knowledge, deterministic scoring, diversity controls, and automated quality tests.

### QA status
- The latest main-branch CI run (run 52616647568) completed successfully.
- The previous deep UI run (run 52616247151) failed after APK installation and launch. The failure was in the test assertion: it could not find the expected home-screen text `مرکز فرماندهی` within the test timeout. The available artifact contained only the package-install record. This is not evidence that all modules passed, nor is it by itself proof of an app crash.
- Existing deep test currently covers navigation to eight modules, one incomplete-input validation path, and theme toggle only. It does not exercise complete generation flows, persistence, edge cases, or output quality.
- Therefore the current app is not yet fully verified.

## Target offline architecture

Refactor incrementally; preserve working behavior while moving responsibilities into testable layers:

- `core/model`: typed campaign, avatar, product, evidence, hook, scenario, and evaluation models.
- `core/engine`: pure Kotlin hook, angle, anti-cliché, campaign, scenario, offer, and quality engines.
- `core/rules`: versioned Persian language/rule dictionaries, cliché patterns, claim-risk rules, and campaign-stage constraints.
- `data/local`: local database/repositories, project persistence, migration/versioning, and export/import.
- `feature/*`: isolated Compose screens and view models for each module.
- `designsystem`: typography, spacing, color tokens, components, accessibility, and responsive layouts.
- `test`: unit, property, regression, integration, and Android UI tests.

No online service is required by this architecture. Any future online enhancement is out of scope unless the product owner changes the offline decision.

## Development gates

1. **Foundation:** create typed domain models, local persistence contract, dependency boundaries, and a reliable test/build pipeline.
2. **Hook engine:** extract current logic; implement input validation, candidate generation, semantic angle diversity heuristics, cliché detection, claim safety, explainable scoring, and regression fixtures.
3. **Campaign intelligence:** introduce reusable product/avatar/project context and connect all modules to the same project.
4. **Scenario engine:** build day-by-day state progression, warm-up restrictions, evidence-aware trust, offer/value stack, scarcity validation, CTA-stage rules, and continuity checks.
5. **Creative and education:** upgrade exercises, critique feedback, formula bank, lesson progress, and structured evaluation.
6. **Design system:** rebuild screens consistently with Persian typography, accessibility, responsive layouts, and polished motion.
7. **Verification:** test all actions, empty/invalid/large inputs, persistence, navigation, offline operation, engine regressions, and supported Android screen sizes.

## Release acceptance criteria

A release is not called premium-complete until:
- Every module's primary and secondary actions have executable tests.
- Each engine has deterministic regression fixtures and documented scoring behavior.
- Projects and user progress survive process death and app restart.
- The app works with network disabled.
- UI tests cover successful and failure paths for every module.
- No fatal exceptions, ANRs, broken navigation, or unhandled empty states remain in the test matrix.
- A release APK is reproducibly built and its artifact/version/hash are recorded.

## Explicit non-claims

This audit does not claim market validation, sales conversion, human copywriting equivalence, or that a rule-based offline engine can infer real customer behavior without supplied evidence.
