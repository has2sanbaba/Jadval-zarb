# Educational rebuild implementation plan

**Current branch:** `arena/a8236b25-jadval-zarb` (active)<br>
**Base:** `041de7e65c9e4a9935eb5e212757a8af34297aff` (`main`)<br>
**Plan status:** source changes are implemented in this branch; build/runtime verification is blocked by missing Java/Android tooling. No merge, push, release, signing change, or tag change was performed.

## Non-negotiable constraints

- Retain the Zarbiqo brand and `com.zarbiqo.app` application identity.
- Keep offline/privacy behavior and all pre-existing fact-history/preferences; add new skill progress instead of replacing the storage format.
- Preserve the historical `v1.0.0` tag/release; do not rewrite history, force-push, or publish a new release.
- No account, network permission, advertising, analytics, tracking, signing secret/configuration change, or unnecessary dependency.
- Teach concepts before fact fluency; timer remains optional and only appears after demonstrated accuracy.
- Treat line-intersection drawing as optional and two-digit-limited. Do not claim the Gamma source has been checked without its actual URL/content.

## Work plan and current implementation

| Workstream | Intended result | Implementation in this branch | Verification status |
| --- | --- | --- | --- |
| 1. Baseline audit | Record existing features and classify `KEEP`/`IMPROVE`/`REBUILD`/`REMOVE`; record data/release constraints and missing evidence | `docs/EDUCATIONAL_AUDIT.md`, repository/source review | Source review recorded; no runtime claim. |
| 2. Curriculum | Six stages, four bilingual lessons per stage, concept-first explanations, examples, connections, misconceptions and correction | `domain/Curriculum.kt`; routed via `presentation/ui/CurriculumScreens.kt` | Implemented in source; build is blocked. |
| 3. Tested math | Long products, ten/ones decomposition, partial products, written rows, ×5/×9/×12, ×11 carry, compensation, line-intersection carries, edge guards | `domain/MultiplicationEngine.kt`, `domain/ActivityCatalog.kt` | Unit tests added; not executed. Static review only. |
| 4. Activities | All named functional experiences plus checks for every curriculum skill; visuals, hint, four-choice task and explanatory feedback | `domain/ActivityCatalog.kt`; `presentation/LearningViewModel.kt`; `presentation/ui/CurriculumScreens.kt` | Implemented in source; Compose runtime not verified. |
| 5. Skill progress/migration | Separate skill attempts/mastery/due dates, transparent states, prior-stage unlock and review planner; keep old fact records | `domain/SkillProgress.kt`; `data/SkillProgressCodec.kt`; additive `skill_` keys in existing repository | Unit and instrumented persistence tests added; not executed. Schema stays v1; no destructive migration. |
| 6. Accessibility/localization/privacy | English/Persian activity and curriculum copy; RTL/LTR math; number-style handling; responsive controls; no new permission/dependency | Both string files, `NumberFormatter`, Compose semantics/scrollable models; privacy docs updated | Static resource-key parity check passed; TalkBack/visual runtime review blocked. |
| 7. Gentle timer | Default untimed; offer 60-second round only after ≥10 fact attempts and ≥80% accuracy; no penalty or speed mastery | `PracticeSession`, `LearningViewModel.startTimedPractice`, `PracticeScreens.kt`, EN/FA copy | Instrumented eligibility test added; not executed. |
| 8. Evidence/reporting | Run requested Gradle/Android commands and report exact outcomes, limitations, artifact and release state | `docs/TESTING_REPORT.md` to be updated after command attempts | Build/test/lint/instrumented execution blocked by missing Java/SDK/emulator. |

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
- The repository instrumentation test now checks coexistence, recreation, and deletion behavior. It has not run on this branch due to the missing Android toolchain.

## Acceptance checklist for a verifiable handoff

- [x] Six required stages with concept-first content and bilingual lesson copy.
- [x] Required activity names/models are routed to real task screens rather than menu-only placeholders.
- [x] Math rules have pure-domain code and added tests for carrying, decomposition, compensation, options/generators and edge cases.
- [x] Skill-level mastery, transparent state, review planning and additive persistence are implemented in source.
- [x] Optional, non-penalizing timer is accuracy-gated and never included in a mastery score.
- [x] English/Persian resources have matching key sets (static XML/resource-key check); existing package ID and manifest permission posture were not changed.
- [ ] `./gradlew :app:assembleDebug` completes.
- [ ] `./gradlew :app:testDebugUnitTest` completes.
- [ ] `./gradlew :app:lintDebug` completes.
- [ ] `./gradlew :app:connectedDebugAndroidTest` completes on an available emulator/device; screenshot renders are reviewed.
- [ ] Manually check TalkBack/switch access, large fonts/contrast, compact/wide/RTL layouts, API 21 and physical-device behavior.
- [ ] Confirm actual Gamma article source/content and compare the authored methods before making a provenance claim.
- [ ] Reinspect branch/PR status and current CI before any safe integration to `main`; do not merge while checks are blocked.

## Risks and next step

The most important product risk is strict stage gating: three spaced independent sessions for every skill in the previous stage can delay progression for a learner who is already comfortable with a skill. Keep the rule visible; consider a learner-controlled diagnostic/teacher override only after accessibility and learner testing, without weakening the evidence labels. The second risk is that the actual Gamma source is still unavailable, so technique attribution cannot be independently validated.

**Recommended next step:** provision a JDK 17 + Android SDK 36 and API 35 emulator in CI or a compatible development environment; run all four commands in `TESTING_REPORT.md`, fix any compile/lint/UI/test failures, inspect generated screenshots in English and Persian, then review the current branch/PR state before proposing integration. No public release should be made from this unverified branch.
