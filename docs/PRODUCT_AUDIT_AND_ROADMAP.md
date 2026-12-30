# ARVAN HOOK ENGINE — Offline Premium Product Audit

Audit baseline: main at `c81bf8da88a5212f7e7d1306efcf0768f3651145` (2026-12-30)
Working development branch: `feature/offline-campaign-backup`

## Product decisions

- Android-first Kotlin / Jetpack Compose application.
- Core product must work fully offline.
- No required API key, paid inference endpoint, cloud server, or always-on computer.
- Retired modules remain retired: Story Studio, hook notes, and hook history.

## Current repository inventory

- Application ID: `com.arvan.hookengine`
- minSdk: 24; targetSdk: 35; compileSdk: 35
- Version on main baseline: 3.2 (versionCode 6)
- User-facing modules: hook generator, academy, formula bank, campaign workshop, scenario studio, scenario pattern bank, anti-cliché creative lab, campaign idea lab.
- Main navigation and several Compose screens remain concentrated in `MainActivity.kt`; gradual modularization is still needed.
- Shared campaign models and local SQLite persistence are present.
- Seven bundled Persian font files and license notices are present.

## Confirmed foundation

### Domain and engines

- Typed models: `CampaignProject`, `ProductBrief`, `AvatarProfile`, `CampaignEvidence`, `CampaignDayPlan`, and campaign enums.
- Extracted pure Kotlin cores exist for hook generation, campaign idea generation, campaign strategy, scenario generation, and hook quality/cliché analysis.
- The current engines are deterministic and rule-based. Their scores are internal heuristics, not predictions of sales, conversion, or engagement.
- Campaign idea generation does not replace customer interviews, market research, or competitor research.

### Local persistence

- `CampaignProjectRepository` stores versioned JSON project payloads in SQLite.
- Save, get, list, and delete operations exist.
- The repository includes instrumentation coverage for persistence operations.
- A separate development branch adds versioned JSON backup export and atomic restore. The restore validates the full payload before writing, merges by project ID by default, and has an explicit replace-all mode.
- Android document-picker integration is being added in the same branch. Until CI passes and the PR is merged, this must be treated as pending work, not a released feature.

### Education and formula content

- Advanced lesson and formula catalogs are present alongside legacy content.
- Content coverage includes audience research, awareness levels, hook structures, pain/desire, story hooks, angle variation, natural language, anti-cliché practice, campaign sequencing, ethical persuasion, offer design, objections, CTA, and KPI.
- The next audit should verify that every lesson/formula is reachable, searchable where applicable, and has adequate exercise/feedback behavior.

## QA status

- Main build workflow run `52794145295` completed successfully for commit `c81bf8d`.
- Main Android emulator smoke workflow run `52794145291` failed in the UI test path after APK build/install. The available prior diagnostics indicated a transient Pixel Launcher ANR system dialog covering the app; instrumentation persistence tests had passed. This is not sufficient evidence to mark full UI QA successful.
- PR #10 adds resilience to the emulator test harness by dismissing the transient system ANR dialog and removing duplicate deep-test invocation. Its emulator workflow is still pending final conclusion.
- PR #11 adds offline backup/restore and document-picker integration. Build/unit and Android instrumentation workflows must pass before merge.
- No claim is made that every module has passed end-to-end testing.

## Remaining engineering priorities

1. Complete PR #10 emulator validation; inspect screenshots and logs before merge.
2. Complete PR #11 build and instrumentation validation; fix failures before merge.
3. Add end-to-end UI tests for each module's successful generation path, not only navigation and empty-input validation.
4. Verify project context is consistently consumed by hook, campaign, scenario, and creative modules.
5. Add backup edge-case tests: oversized input, malformed nested arrays, duplicate IDs, empty project arrays, and schema migration policy.
6. Audit lesson/formula navigation, progress persistence, Persian RTL layout, font rendering, accessibility, and small-screen behavior.
7. Refactor large Compose screens into feature modules and move UI state into testable ViewModels where appropriate.
8. Verify offline operation with network disabled and test app process death/restart.

## Release acceptance criteria

A release is not called premium-complete until:
- Every module's primary and secondary actions have executable tests.
- Each engine has deterministic regression fixtures and documented scoring behavior.
- Projects and user progress survive process death and app restart.
- The app works with network disabled.
- UI tests cover successful and failure paths for every module.
- No fatal exceptions, ANRs, broken navigation, or unhandled empty states remain in the test matrix.
- A reproducible release APK is built and its artifact, version, and hash are recorded.

## Explicit non-claims

This audit does not claim market validation, sales conversion, human copywriting equivalence, or that a rule-based offline engine can infer real customer behavior without supplied evidence.
