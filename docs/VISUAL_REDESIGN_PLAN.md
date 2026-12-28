# Child-first visual learning redesign plan

**Branch:** `arena/f8521c80-jadval-zarb` (active)<br>
**Baseline:** `c5457d9f7f2f000490a5488153e6d5bb651a4953` (`main` was at the same SHA at task start)<br>
**Status:** visual-learning code commit `bb5f731` was merged to `main` through PR #16 at `466c30e`. CI run `52080538355` passed build/lint/JVM and all four API 35 emulator profiles; screenshots were captured and uploaded. Manual screenshot/device/accessibility review remains pending. Release preparation is separate on active branch `arena/11b32575-jadval-zarb`, where `v1.0.3` is a candidate awaiting merge.

## 1. Product goals

1. Make multiplication visible in a lesson, not only described in prose or hidden behind an activity-library route.
2. Give children a low-pressure way to build, turn, count, split, compare, and inspect mathematical models.
3. Keep a meaningful answer attempt: show the final result after a choice, with an explanatory solution for both correct and incorrect responses.
4. Make Home show a concrete local model, direct learners with due skill evidence to a relevant review, and keep compact statistics readable.
5. Deliver equivalent English LTR and Persian RTL copy/number formatting while keeping equations explicitly LTR.
6. Preserve brand, application identity, correct math, offline/privacy, local preferences/progress, existing release tags, and non-speed-based mastery rules.

## 2. Non-negotiable guardrails

- Keep `com.zarbiqo.app`, Zarbiqo branding, all 24 lesson IDs, all 26 activity IDs, `Fact` arithmetic, preference fields, fact/skill progress keys, and local persistence behavior.
- Do not reset or migrate away learner progress. Do not change the four-foundation readiness rule: at least 10 fact answers, at least 80% accuracy, and mastery of all four foundation skills before optional timed practice. Speed never determines mastery.
- Preserve offline-first operation, existing privacy posture, and content that works without audio or internet. No remote image, service, account, ads, analytics, tracking, SDK, or dependency is part of this change.
- Keep line-intersection optional and restricted to two-digit factors. Do not claim Gamma alignment without a real comparison; no Gamma wording or image is copied here.
- Preserve historical `v1.0.0`; do not run publication workflows, create/replace releases or tags, rewrite history, force-push, or change branches.

## 3. Design decisions

### A. One lesson, one visible model, one next action

`LessonModelExplorer` is placed on all lesson screens. It selects an activity mapped to that lesson's exact `LessonModel`, substitutes the lesson's authored worked example, renders through `ActivityModelVisual`, and links to the matching hands-on activity. This keeps lesson and activity math on the same renderer instead of duplicating divergent diagrams.

### B. Model before answer; explanation after answer

Activity prompts continue to ask for a response. Direct product fields in the array, ×9, ×11, hundreds, fact-family, strategy, compensation, partial-product, area-box, written-row, and diagonal models remain masked until a choice. Selected intermediate tiles/steps can be revealed deliberately. After selection, the model can show its complete result and the bilingual worked solution is visible under feedback.

Group construction, repeated jumps, and successive doubles are exploratory by design: their result changes as the learner builds the model. They are not prefilled with the answer during an activity. In a lesson worked example, the corresponding construction is preconfigured so the relationship can be demonstrated immediately.

### C. Local, purposeful Home preview

Home always shows three equal groups of four local Compose dots, a caption, an LTR repeated-addition equation formatted with the chosen numeral style, and a merged accessibility description; the recommendation remains progress-aware. It is an example of multiplication, not decoration. Home also checks both fact-level and skill-level due review; skill review opens the selected mapped activity.

### D. Responsive metrics and interaction sizing

The app keeps the shared `PageContent` 600 dp rail breakpoint, 920 dp max width, and existing 48 dp target tokens. Home uses a separate 420 dp breakpoint to wrap its third progress statistic. Tappable partial-product/area cells receive descriptive semantics and content-driven card height. These code constraints are not device verification.

### E. Bidirectional language, not mirrored equations

New learner-facing copy is added to both `values/strings.xml` and `values-fa/strings.xml`. Existing `formatNumber`/`formatNumerals` behavior is retained. Equation text remains LTR-isolated; Persian narration remains RTL. Correct punctuation, shaping, screen-reader order, and child comprehension require native/runtime review.

## 4. Implementation workstreams

| Workstream | Planned result | Current source status | Acceptance evidence / result |
| --- | --- | --- | --- |
| Curriculum model route | Every lesson displays its own corresponding visual and an activity CTA. | Implemented in `LessonModelExplorer.kt` and `CurriculumScreens.kt`. | All-24-lesson UI test passed in CI run `52080538355`. |
| Shared renderer | Reuse one exhaustive `LessonModel` dispatch in lesson and activity contexts. | `ActivityModelVisual` is shared; activity content uses `ActivityTask` and lesson view uses the lesson example. | Domain model/activity mapping and UI tests for 24 lessons/26 activities passed in CI `52080538355`. |
| Answer privacy | Mask direct totals before answer; expose selected steps and post-answer explanation. | Implemented for direct-result models; groups/jumps/doubling remain incrementally exploratory. | CI `52080538355` passed the hidden-hundreds-result and independently revealed partial-product UI checks. |
| Home path | Keep a real mathematical model visible, recognize due skill evidence, route to skill review. | Implemented in `HomeScreen.kt` and Home call site; preview remains for returning learners. | Fresh-learner, returning-due-skill, and `HomeReviewUiTest` preview/callback checks passed in CI `52080538355`. |
| Compact/wide content | Wrap Home stats at 420 dp; retain shared page shell and scroll. | Implemented in source. | Compact-wrapping UI test passed in CI `52080538355`; manual screenshot inspection remains pending. |
| Bilingual UX | Complete EN/FA string parity for new copy and model prompts. | New localized strings added. | Static XML/key/placeholder parity passed for 378 resources per locale; runtime Persian/RTL review remains unperformed. |
| Math/progress invariants | Keep multiplication, mastery, timed readiness, stored identifiers unchanged. | No domain math or persistence schema change. The lesson-to-activity selector now prefers the lesson's exact model. | Existing domain regression tests and mapping assertion passed in CI `52080538355`. |

## 5. Acceptance checklist

- [x] Inventory all 24 actual lesson definitions and all 26 actual activity definitions; see [`VISUAL_LEARNING_AUDIT.md`](VISUAL_LEARNING_AUDIT.md).
- [x] Identify whether each lesson/activity has a model, whether its route is real, and where answers were visible before response.
- [x] Put a model using the lesson's own worked example into all lesson routes.
- [x] Add hands-on entry from the lesson model panel without removing the activity library.
- [x] Mask direct activity totals before answer and provide feedback explanation after the response.
- [x] Add a local educational model to Home and make Home skill-review-aware; author UI assertions for the preview and due-skill action.
- [x] Add bilingual resource entries and explicit semantics for newly tappable model tiles.
- [x] Author domain and UI coverage for all 24 lessons, all 26 activities, model mapping, result masking and reveal behavior.
- [x] Retain offline/privacy, brand/ID, persisted data, optional timer readiness, mastery gates, and release constraints.
- [x] CI run `52080538355` passed build, JVM tests, lint, and connected UI/persistence tests on all four API 35 profiles.
- [ ] Manually inspect the CI screenshots from the new code on small phone, phone, large phone, and tablet; check Persian RTL and English LTR.
- [ ] Perform manual TalkBack, switch access, large-font, contrast, landscape, split-screen, foldable, and physical-device/API 21 review.
- [x] PR #16 was merged to `main`; no release was performed as part of the visual-learning merge.

## 6. Verification status and remaining review

No Java/JDK or Android SDK tools are available locally, so Gradle was not run in this workspace. The corrected source and docs were validated by CI run `52080538355` on PR head `b6bda6f`: build, lint, JVM tests, and connected UI/persistence tests passed on `small_phone`, `pixel_2`, `pixel_2_xl`, and `pixel_tablet` (API 35). CI screenshot capture and artifact upload succeeded. Static checks and exact limits are recorded in [`TESTING_REPORT.md`](TESTING_REPORT.md).

**Next step:** manually inspect the uploaded screenshots in both locales at compact and wide sizes, then complete device/accessibility review. A successful build/test does not establish visual quality or accessibility.