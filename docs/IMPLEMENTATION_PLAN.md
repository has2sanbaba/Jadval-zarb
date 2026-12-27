# Implementation plan and current audit baseline

## Baseline and scope

This plan separates an earlier Android verification baseline from the active visual-learning redesign. Historical reports and GitHub runs do not validate uncommitted changes.

| Evidence | Exact baseline | What it establishes | What it does **not** establish |
| --- | --- | --- | --- |
| Local source/test snapshot | Commit `c5457d9f7f2f000490a5488153e6d5bb651a4953` | Reviewed before visual-redesign edits; known prior API 35 profile/test matrix documented in baseline reports. | No test/build result for changes made after this commit. |
| GitHub Actions run `51465948747` | `c5457d9f7f2f000490a5488153e6d5bb651a4953`, `main`, historical run | Successful conclusion recorded for that exact SHA. | Not the current working tree, not a change-level review, and not visual/accessibility evidence. The returned creation time was later than the authoritative session date, so do not quote it as a reliable chronology. |
| Current working tree | Active branch `arena/caedb280-jadval-zarb`, based on `c5457d9…` | Source and tests for a child-centered lesson/activity model, Home preview and due-skill route have been authored; English/Persian audits/specs were added. | No post-edit build, lint, JVM/Compose test, emulator, screenshot, TalkBack or manual device evidence. |

The last observed GitHub check showed no open PR at that time. That observation may become stale; inspect the active branch and PR state again before any integration decision. No PR/merge/release was requested here.

## Work completed in source (not runtime-verified)

- Put a mapped model preview using each lesson's own authored example into lesson screens, with a route to its matching activity.
- Shared one exhaustive `ActivityModelVisual` model dispatcher between lesson preview and activity sessions.
- Masked direct activity products before response; added staged reveals for selected partial products, area-box cells, written rows/carries and optional two-digit diagonal steps. Exploratory group/jump/doubling models expose the result of the learner's current construction by design.
- Added a local equal-groups model to Home; added a due-skill call to `openRecommendedSkillReview`; made compact Home statistics wrap.
- Added local EN/FA strings and source tests for all 24 lesson routes and 26 activity IDs, bilingual instructional data, exact model mapping, answer visibility/accessibility updates, the ×9 lesson example, due-skill Home routing and the fresh-learner preview.
- Added these audit/design documents: [`CHILD_FRIENDLY_UX_AUDIT.md`](CHILD_FRIENDLY_UX_AUDIT.md), [`CHILD_FRIENDLY_UX_AUDIT.fa.md`](CHILD_FRIENDLY_UX_AUDIT.fa.md), [`VISUAL_LEARNING_AUDIT.md`](VISUAL_LEARNING_AUDIT.md), [`VISUAL_LEARNING_AUDIT.fa.md`](VISUAL_LEARNING_AUDIT.fa.md), [`VISUAL_REDESIGN_PLAN.md`](VISUAL_REDESIGN_PLAN.md), [`VISUAL_REDESIGN_PLAN.fa.md`](VISUAL_REDESIGN_PLAN.fa.md), [`VISUAL_COMPONENTS.md`](VISUAL_COMPONENTS.md), [`VISUAL_COMPONENTS.fa.md`](VISUAL_COMPONENTS.fa.md), and [`DESIGN_SPEC.md`](DESIGN_SPEC.md)/Persian counterpart.

The scope and exact answer-visibility model are in [`DESIGN_SPEC.md`](DESIGN_SPEC.md); model-by-model findings and residuals are in [`VISUAL_LEARNING_AUDIT.md`](VISUAL_LEARNING_AUDIT.md). The bilingual route audit records the product-level rationale.

## Current verification blockers

- `java`, `javac`, `sdkmanager`, and `adb` are absent from `PATH`; JDK/Android SDK environment variables are unset. Gradle build/test/lint and connected UI tests could not run locally.
- Final static checks passed: `git diff --check`; XML parsing and duplicate-name checks; EN/FA equality for 378 named resources and all format placeholders; resolution of 324 distinct `R.string` references; local Markdown link targets across 35 files; and tree-sitter-kotlin syntax parsing for 9 changed source/test files. These checks do not type-check Kotlin, compile Android resources, run Compose, or render the UI.
- During that static pass, a duplicate English XML tail after `</resources>` and three missing Persian lesson-model labels were found and corrected; the final XML/parity pass is clean.
- Prior baseline screenshots are not evidence for the new renderer. An attempted download of the old `zarbiqo-release-test-evidence` artifact ended with `EOF`; the images were not inspected.
- The task does not request a release, merge, PR or push. Do not start the publication workflow or infer a completed review from historical CI.

## Next gate

From a JDK 17 + Android SDK/API 35 environment:

1. Check `git status --short`, `git diff --check`, and review the full source/string/test diff.
2. Run `./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:connectedDebugAndroidTest` and report each task's actual result.
3. Capture current code on compact phone, phone, large phone and tablet profiles in English and Persian. Inspect clipped text, equation direction, digit formatting, group/array density, feedback state, RTL alignment and compact statistic wrapping.
4. Manually inspect screen-reader semantics, target sizing, focus traversal, large font, contrast, keyboard/switch navigation and optional-timer/readiness behavior. Record device and API levels; tests alone do not prove visual quality.
5. Only after these gates, decide whether to request source review/integration. Preserve current branch identity and release safety rules.
