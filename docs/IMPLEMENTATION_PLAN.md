# Educational rebuild implementation plan

**Current branch:** `arena/ff374180-jadval-zarb` (PR #12 open)<br>
**Base:** `7ae8f9540bb6ac999f0c9c872467ce362fd2f8d9` (`main`)<br>
**Plan status:** implementation and regression coverage are committed in PR #12. CI run `51365794561` on `bf686a9` passed JVM tests, lint, debug APK assembly, and instrumented tests on all four API 35 emulator profiles. The method-level Gamma comparison is now documented; manual RTL/accessibility/API 21/device review remains open. Local Gradle is unavailable. PR #12 is open for review; no merge or release action was performed.

## Non-negotiable constraints

- Retain the Zarbiqo brand and `com.zarbiqo.app` application identity.
- Keep offline/privacy behavior and all pre-existing fact-history/preferences; add new skill progress instead of replacing the storage format.
- Preserve the historical `v1.0.0` tag/release; do not rewrite history, force-push, or publish a new release.
- No account, network permission, advertising, analytics, tracking, signing secret/configuration change, or unnecessary dependency.
- Teach concepts before fact fluency; timer remains optional and only appears after demonstrated fact accuracy and mastery of all four foundation skills.
- Treat line-intersection exploration as optional and two-digit-limited. Use the completed comparison in `docs/GAMMA_SOURCE_TRACEABILITY.md` for topic-level correspondence only; do not infer source attribution, endorsement, validation, or verbatim reuse from overlap.

## Work plan and current implementation

| Workstream | Intended result | Implementation in this branch | Verification status |
| --- | --- | --- | --- |
| 1. Baseline audit | Record existing features and classify `KEEP`/`IMPROVE`/`REBUILD`/`REMOVE`; record data/release constraints and missing evidence | `docs/EDUCATIONAL_AUDIT.md`, repository/source review | Source audit and CI evidence recorded; classroom efficacy and manual accessibility reviews are not claimed. |
| 2. Curriculum | Six stages, four bilingual lessons per stage, concept-first explanations, examples, connections, misconceptions and correction | `domain/Curriculum.kt`; routed via `presentation/ui/CurriculumScreens.kt` | Debug build and API 35 app flows passed in CI; manual bilingual/RTL visual review remains open. |
| 3. Tested math | Long products, ten/ones decomposition, partial products, written rows, ×5/×9/×12, ×11 carry, compensation, line-intersection carries, edge guards | `domain/MultiplicationEngine.kt`, `domain/ActivityCatalog.kt` | JVM unit suite passed in CI run `51365794561`. |
| 4. Activities | All named functional experiences plus checks for every curriculum skill; visuals, hint, four-choice task and explanatory feedback | `domain/ActivityCatalog.kt`; `presentation/LearningViewModel.kt`; `presentation/ui/CurriculumScreens.kt` | Connected Compose tests passed on all four API 35 emulator profiles in CI run `51365794561`; manual visual/accessibility review remains. |
| 5. Skill progress/migration | Separate skill attempts/mastery/due dates, transparent states, prior-stage unlock and review planner; keep old fact records | `domain/SkillProgress.kt`; `data/SkillProgressCodec.kt`; additive `skill_` keys in existing repository | Unit and connected persistence tests passed in CI on API 35; API 21/legacy-device migration review remains open. Schema stays v1; no destructive migration. |
| 6. Accessibility/localization/privacy | English/Persian activity and curriculum copy; RTL/LTR math; number-style handling; responsive controls; no new permission/dependency | Both string files, `NumberFormatter`, Compose semantics/scrollable models; privacy docs updated | Static key/placeholder parity and API 35 UI suite passed; TalkBack, switch access, Persian copy quality, and manual visual review remain open. |
| 7. Gentle timer | Default untimed; offer 60-second round only after ≥10 fact answers at ≥80% accuracy and mastery of all four foundation skills; no penalty or speed mastery | `PracticeReadiness`, `LearningViewModel.startTimedPractice`, `PracticeScreens.kt`, EN/FA copy | Unit eligibility tests and the locked untimed learner journey passed CI run `51365794561`; speed remains excluded from mastery. |
| 8. Evidence/reporting | Run requested Gradle/Android commands and report exact outcomes, limitations, artifact and release state | Current branch status is in `docs/TESTING_REPORT.md` and `docs/KNOWN_LIMITATIONS.md` | Hosted build/unit/lint/API 35 instrumentation passed in run `51365794561`; local Gradle remains blocked by missing Java. |

## Stage-to-activity mapping

1. **Discover Multiplication:** `equal-groups-builder`, `array-architect`, `number-line-explorer`, `rectangular-area-explorer`.
2. **Build Basic Facts:** `zero-one-lab`, `doubling-machine`, `five-from-ten-lab`, `tens-place-value-lab`.
3. **Discover Patterns:** `double-twice-studio`, `triple-doubling-ladder`, `finger-nine-challenge`, `nine-pattern-detective`, `known-facts-builder`.
4. **Develop Smart Strategies:** `eleven-builder`, `twelve-decomposition-lab`, `hundreds-place-value-explorer`, `friendly-number-challenge`.
5. **Multiply Larger Numbers:** `number-split-workshop`, `partial-products-grid`, `area-model-architect`, `standard-algorithm-workshop`, optional `line-intersection-studio`.
6. **Independent Mastery:** `fact-family-switch`, `real-life-multiplication`, `strategy-choice-challenge`, `spaced-review-practice`.

The activity catalog contains 26 entries because both requested ×9 investigations and both written/optional intersection methods are separate screens; the 24 lesson skills are still distinct and each has an activity mapping.

## Data continuity plan

- Preserve the existing fact prefix/codec (`fact_`/`FactProgressCodec`) and all app preferences.
- Add skill records under `skill_<curriculum-lesson-id>` with a strict codec. Keep the existing preference schema version at 1; do not reinterpret old records.
- `snapshot()` reads both maps. The explicit user action `clearLearningProgress()` removes both progress prefixes and does not remove preference keys.
- Fact-table records remain constrained to the historical factor limit; larger-number activity attempts persist against the relevant curriculum skill instead of silently changing the old fact-key contract.
- Repository and settings/progress persistence checks passed in CI run `51365794561` on API 35. No API 21 or physical-device migration review is claimed.

## Acceptance checklist for a verifiable handoff

- [x] Six required stages with concept-first content and bilingual lesson copy.
- [x] Required activity names/models are routed to real task screens rather than menu-only placeholders.
- [x] Math rules have pure-domain code and added tests for carrying, decomposition, compensation, options/generators and edge cases.
- [x] Skill-level mastery, transparent state, review planning and additive persistence are implemented in source.
- [x] Optional, non-penalizing timer is gated by foundation mastery and fact accuracy, and never included in a mastery score.
- [x] English/Persian resources have matching key sets (static XML/resource-key check); existing package ID and manifest permission posture were not changed.
- [x] Hosted `:app:assembleDebug`, `:app:testDebugUnitTest`, and `:app:lintDebug` pass in CI run `51365794561`.
- [x] Hosted `:app:connectedDebugAndroidTest` passes on API 35 `small_phone`, `pixel_2`, `pixel_2_xl`, and `pixel_tablet` profiles in CI run `51365794561`.
- [ ] Review uploaded screenshot renders and manually check TalkBack/switch access, large fonts/contrast, compact/wide/RTL layouts, API 21 and physical-device behavior.
- [x] Complete and document the method-level comparison against the retrieved Gamma article in [GAMMA_SOURCE_TRACEABILITY.md](GAMMA_SOURCE_TRACEABILITY.md); limit conclusions to the recorded topic correspondences and differences, without inferring provenance or endorsement.
- [ ] Reinspect branch/PR status before any integration to `main`; PR #12 remains open and no merge/release was requested.

## Risks and next step

The most important product risk is strict stage gating: three spaced independent sessions for every skill in the previous stage can delay progression for a learner who is already comfortable with a skill. Keep the rule visible; consider a learner-controlled diagnostic/teacher override only after accessibility and learner testing, without weakening the evidence labels. The method-level Gamma comparison is complete and records substantial topic overlap plus differences in sequence, presentation, and practice policy; it does not establish source provenance, endorsement, wording reuse, or educational validity. CI verifies code and flows on API 35, not educational outcomes or universal accessibility.

**Recommended next step:** review the passing CI screenshots/reports in English and Persian and complete manual RTL/accessibility/API 21/device checks. Keep any future source claim within the limits in [GAMMA_SOURCE_TRACEABILITY.md](GAMMA_SOURCE_TRACEABILITY.md). Keep PR #12 open for review; no public release or merge is requested.
