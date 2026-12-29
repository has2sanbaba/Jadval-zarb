# Implementation plan and current audit baseline

## Baseline and scope

This plan separates an earlier Android verification baseline from the active visual-learning redesign. The current source commit and its CI evidence are recorded below; historical reports and runs do not validate this branch.

| Evidence | Exact baseline | What it establishes | What it does **not** establish |
| --- | --- | --- | --- |
| Local source/test snapshot | Commit `c5457d9f7f2f000490a5488153e6d5bb651a4953` | Reviewed before visual-redesign edits; known prior API 35 profile/test matrix documented in baseline reports. | No test/build result for changes made after this commit. |
| GitHub Actions run `51465948747` | `c5457d9f7f2f000490a5488153e6d5bb651a4953`, `main`, historical run | Successful conclusion recorded for that exact SHA. | Not the current working tree, not a change-level review, and not visual/accessibility evidence. The returned creation time was later than the authoritative session date, so do not quote it as a reliable chronology. |
| Merged visual-learning implementation | PR #16 merged to `main` at `466c30e`; source commit `bb5f731` | Lesson/activity models, Home preview/review routing, the Android-test import fix, and supporting bilingual tests are in `main`. | CI run `52080538355` on PR head `b6bda6f` passed build/lint/JVM tests and all four API 35 emulator profiles; manual screenshot/accessibility review remains pending. |

The visual-learning work is merged. Release preparation is now on active branch `arena/11b32575-jadval-zarb`, based on `466c30e`; candidate `v1.0.3` (`versionCode` 4) is not public. See [`RELEASING.md`](RELEASING.md).

## Work completed in source (CI-verified; manual UX review pending)

- Put a mapped model preview using each lesson's own authored example into lesson screens, with a route to its matching activity.
- Shared one exhaustive `ActivityModelVisual` model dispatcher between lesson preview and activity sessions.
- Masked direct activity products before response; added staged reveals for selected partial products, area-box cells, written rows/carries and optional two-digit diagonal steps. Exploratory group/jump/doubling models expose the result of the learner's current construction by design.
- Added a local equal-groups model to Home; added a due-skill call to `openRecommendedSkillReview`; made compact Home statistics wrap.
- Added local EN/FA strings and source tests for all 24 lesson routes and 26 activity IDs, bilingual instructional data, exact model mapping, answer visibility/accessibility updates, the ×9 lesson example, due-skill Home routing and Home previews for new and returning learners.
- Added these audit/design documents: [`CHILD_FRIENDLY_UX_AUDIT.md`](CHILD_FRIENDLY_UX_AUDIT.md), [`CHILD_FRIENDLY_UX_AUDIT.fa.md`](CHILD_FRIENDLY_UX_AUDIT.fa.md), [`VISUAL_LEARNING_AUDIT.md`](VISUAL_LEARNING_AUDIT.md), [`VISUAL_LEARNING_AUDIT.fa.md`](VISUAL_LEARNING_AUDIT.fa.md), [`VISUAL_REDESIGN_PLAN.md`](VISUAL_REDESIGN_PLAN.md), [`VISUAL_REDESIGN_PLAN.fa.md`](VISUAL_REDESIGN_PLAN.fa.md), [`VISUAL_COMPONENTS.md`](VISUAL_COMPONENTS.md), [`VISUAL_COMPONENTS.fa.md`](VISUAL_COMPONENTS.fa.md), and [`DESIGN_SPEC.md`](DESIGN_SPEC.md)/Persian counterpart.

The scope and exact answer-visibility model are in [`DESIGN_SPEC.md`](DESIGN_SPEC.md); model-by-model findings and residuals are in [`VISUAL_LEARNING_AUDIT.md`](VISUAL_LEARNING_AUDIT.md). The bilingual route audit records the product-level rationale.

## Verification status and remaining gates

- `java`, `javac`, `sdkmanager`, and `adb` are absent from `PATH`; JDK/Android SDK environment variables are unset. Gradle build/test/lint and connected UI tests could not run locally.
- Current static checks passed: `git diff --check`; whitespace/conflict scan of 30 changed/untracked text files; XML parsing and EN/FA key/placeholder parity for 378 resources; 324 distinct `R.string` references resolved; local Markdown path targets checked (70 links across 23 docs containing local links); and tree-sitter-kotlin parsing for 47 app source/test files. These checks do not type-check Kotlin, compile Android resources, run Compose, or render the UI.
- During that static pass, a duplicate English XML tail after `</resources>` and three missing Persian lesson-model labels were found and corrected; the final XML/parity pass is clean.
- GitHub Actions run `52071518389` on earlier head `3469f0763c9f3979eef1015a4d4f3ff133d4473e` passed debug build/lint/JVM tests but failed all four API 35 jobs at `:app:compileDebugAndroidTestKotlin` due to the invalid `assertDoesNotExist` import. After removing the import, run `52079343912` on code commit `bb5f731` passed, then run `52080538355` on PR head `b6bda6f` also passed build/lint/JVM tests and all four API 35 profiles; screenshot capture and evidence artifact uploads succeeded. The screenshots have not been visually inspected manually.
- PR #16 was merged into `main` at `466c30e`; release metadata preparation is now tracked separately on active branch `arena/11b32575-jadval-zarb`. Do not dispatch the release workflow until the `v1.0.3` bump reaches `main`.

## Next gate

1. Manually inspect the screenshots captured by CI on compact phone, phone, large phone and tablet profiles in English and Persian. Check clipped text, equation direction, digit formatting, group/array density, feedback state, RTL alignment and compact statistic wrapping.
2. Manually inspect screen-reader semantics, target sizing, focus traversal, large font, contrast, keyboard/switch navigation and optional-timer/readiness behavior. Record device and API levels; passing tests do not prove visual quality.
3. Record any remaining runtime/accessibility gates explicitly. Keep the active branch identity; merge the separate `v1.0.3` metadata change before dispatching the release workflow.
