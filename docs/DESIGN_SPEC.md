# Visual redesign design specification

**Status:** implementation/source audit for code commit `bb5f731` from `arena/f8521c80-jadval-zarb`; PR #16 merged to `main` at `466c30e`. CI run `52080538355` on PR head `b6bda6f` passed build/lint/JVM and all four API 35 emulator profiles; manual screenshot/accessibility review remains open.<br>
**Task baseline:** `c5457d9f7f2f000490a5488153e6d5bb651a4953`.<br>
**Related docs:** [`VISUAL_REDESIGN_PLAN.md`](VISUAL_REDESIGN_PLAN.md), [`VISUAL_COMPONENTS.md`](VISUAL_COMPONENTS.md), [`VISUAL_LEARNING_AUDIT.md`](VISUAL_LEARNING_AUDIT.md), [`TESTING_REPORT.md`](TESTING_REPORT.md).

## Design intent

Place a trustworthy mathematical model in the lesson context, keep a hands-on route close to it, mask direct activity answers before the learner responds, and provide clear explanatory feedback after the choice. On Home, show a small meaningful model and bring due-skill review into the learner's next-step path. Do this without rebranding, changing curriculum/activity identifiers, requiring a network, storing new personal data, introducing timers into mastery, or replacing the existing readiness gate.

## Learner-facing rules

### Lesson screen

- Preserve the existing lesson title, bilingual instructional fields and authored example.
- Below the existing content, present `lesson_model_panel` with localized title/subtitle, a model generated from the same `LessonExample`, and a `lesson_model_try_activity` action.
- Derive the preview model from the lesson's exact model mapping. If an activity mapping is absent, show the localized worked example rather than an unrelated activity.
- The preview does not submit an answer, increment attempts, or grant mastery.

### Activity session

- Keep task prompt, difficulty/labels, answer options, attempt feedback, step hint, solution, progress callback and optional-only timer governed by the existing session/state model.
- A direct precomputed target result is not rendered as a product label until a response has been selected. Use `?` or an explicit next-step control rather than blank space. The mathematical structure needed to reason remains visible.
- Partial-product and area cells reveal only the selected cell. Sequential models reveal one step per action. Group/count/jump explorers show the result of the learner's current construction, not a prefilled challenge result.
- After a choice, allow the model to show its complete result. Show the existing localized solution/explanation after feedback; no new correctness or mastery calculation is introduced.
- Keep persisted answer/progress write paths in their existing ViewModel and repository. Local visual reveals are not answer submissions.

### Home screen

- Always show three groups of four dots and the equation `4 + 4 + 4 = 12` on Home, using the selected numeral format, localized copy and one merged accessibility description. Keep the preview for returning learners too; recommendation text and action remain progress-aware.
- Do not render a redundant equation as a second unconnected message. The model's visual count, caption and equation form one educational example.
- When skill records contain open, due review, show a review call to action and route it to the already-selected recommended skill/activity. Preserve fact-level due review and existing prioritization.
- In compact Home content below the inner-width breakpoint, wrap the third statistic rather than shrink text. Remain scrollable at all sizes.

## Visual/component rules

- Use the existing Material 3 cards, typography/color tokens, `PageContent`, and `EquationDisplay`; do not introduce a second design system or raw palette.
- Retain page max width 920 dp and shared responsive rail breakpoint 600 dp. Home-only compact statistics breakpoint is 420 dp.
- Retain minimum touch targets and explicit localized control labels. Every tappable product tile has a descriptive semantics label; visible equations and `?` provide a non-color cue.
- Keep equations LTR and Persian instructional prose RTL; respect current numeral formatting. Do not reverse operand meaning or multiply strings with localized digit arithmetic.
- Preserve vertical scroll and use horizontal scroll only for mathematical sequences that cannot fit naturally.
- Use only local Canvas/Compose primitives (dots, array cells, boxes, jump markers). No remote assets or decorative animation that delays interaction.

## Model-specific requirements

| Model family | Required child-facing representation | Answer/reveal rule |
| --- | --- | --- |
| Equal groups / zero-one / real-life story | Countable, clearly separated groups; controls for activity construction; visible zero for empty group. | Activity starts unbuilt; total follows current construction. Lesson example may be prebuilt. |
| Commutative array / area grid | Discrete unit-cell grid, row/column meaning, rotate control. | Direct total masked in activity until response. |
| Number line | Equal jumps from a visible zero, individual landing values, reset. | Reveal by adding jumps; never use speed to score. |
| Doubling / five-from-ten | A visible starting amount and explicit reusable step/group relation. | Reveal each subsequent state deliberately. |
| ×9 and ×11 shortcuts | Show their actual number/place-value mechanism and valid domain. | Keep final product masked; do not imply pattern applies outside authored range. |
| Distributive, partial products, area box | Label each place-value factor and each product; make partial reveals independent. | Every cell starts masked in activity; reveal one at a time; final result masked before answer. |
| Compensation | Show original target, friendly number, direction and signed correction. | Keep final result masked; selected adjustment must match calculation engine. |
| Standard algorithm / line intersections | Label place values, carries, row/diagonal sequence; keep line method explicitly optional and two-digit. | Reveal row/diagonal in sequence; full product waits for answer. |
| Fact family / strategy / review | Make relationship/choice/prompt readable, not solely color-coded; identify due-skill count. | Keep target answer masked before choice; review still has no mandatory timer. |

## Localization and accessibility

- Add new learner-facing text to both `values/strings.xml` and `values-fa/strings.xml`; resource parity checks belong in verification.
- Reuse localization and numeral functions. Do not hardcode English-only accessibility descriptions or UI strings inside a composable.
- Give visual builders a label for the complete concept; keep repeated decorative dots/paths from producing noisy screen-reader traversal.
- For product cells, expose factor parts + reveal action + resulting product after reveal. Maintain logical focus order from prompt through controls to feedback.
- Ensure parent card does not swallow child control semantics. Controls remain independently actionable.
- Verify Dynamic Type/Android font scale, TalkBack, switch access, focus, contrast, RTL shaping and keyboard/d-pad navigation on device; this spec is not proof these work.

## Acceptance and evidence classification

### Source authored

- Every lesson route calls the lesson-model panel, with the exact activity mapping and its example.
- Every activity model dispatch is represented and all catalog entries can render through it.
- Direct result values are hidden before a response for answer-based models; selected partial cells reveal independently.
- Home preview is based on local child-friendly multiplication and due skill review uses an existing callback.
- Tests are authored for all lesson/activity catalog entries, bilingual instructional fields, mapped models, masking, partial reveal/accessibility labels, Home preview, due-skill review routing, and compact-stat wrapping.

### Runtime/device review still pending

- No JDK/Android SDK is available locally, so Gradle was not run in this workspace. After the invalid Compose assertion import found by run `52071518389` was removed, CI run `52080538355` on PR head `b6bda6f` passed build/lint/JVM tests and Android UI/persistence tests on all four API 35 profiles.
- CI captured and uploaded screenshots for this source commit. They have not been inspected manually; TalkBack, switch access, large-font, physical-device, API 21, and other accessibility/layout reviews remain open.
- See [`TESTING_REPORT.md`](TESTING_REPORT.md) for the exact run and static-check evidence.

## Explicit exclusions

No brand/product rename, URL/build namespace change, new account/network/analytics/ads, new personal-data field, curriculum/activity ID migration, progress reset, new timer-based mastery rule, release, PR merge, CI-triggered publication, or claim of validated educational efficacy.