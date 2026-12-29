# Educational audit — Zarbiqo rebuild

**Audit snapshot:** 2026-12-20 (UTC), from the earlier curriculum rebuild.<br>
**Snapshot base / branch:** `7ae8f9540bb6ac999f0c9c872467ce362fd2f8d9`, `arena/ff374180-jadval-zarb` (historical PR #12; this is not the active branch).<br>
**Historical evidence:** source-level review of the Kotlin/Compose, domain, persistence, resource and test trees; run `51365794561` on old head `bf686a9` passed JVM unit tests, lint, debug APK assembly, and connected UI/persistence tests on four API 35 emulator profiles. That run does not validate later work.
**Current task status:** the child-first visual-learning work on implementation branch `arena/f8521c80-jadval-zarb` (code commit `bb5f731`) was merged into `main` by PR [#16](https://github.com/has2sanbaba/Jadval-zarb/pull/16), merge commit `466c30e`. The initial run `52071518389` exposed an invalid Android-test import; after its removal, CI run [52080538355](https://github.com/has2sanbaba/Jadval-zarb/actions/runs/52080538355) on PR head `b6bda6f` passed build/lint/JVM tests and all four API 35 emulator profiles. The current release-preparation branch is `arena/11b32575-jadval-zarb`; its `v1.0.3` version bump is not yet merged or published. Gradle is unavailable locally. CI screenshots were captured/uploaded, but manual visual/device/accessibility, API 21, and classroom/outcomes reviews are not claimed. See [TESTING_REPORT.md](TESTING_REPORT.md), [KNOWN_LIMITATIONS.md](KNOWN_LIMITATIONS.md), and [RELEASING.md](RELEASING.md) for current evidence boundaries. The method-level article comparison remains in [GAMMA_SOURCE_TRACEABILITY.md](GAMMA_SOURCE_TRACEABILITY.md).

## Summary

The repository already had a privacy-preserving Android multiplication app with a brand, English/Persian UI, table, fact-based math, question formats, practice, flashcards, memory matching, local persistence, and tests. It did **not** have the requested curriculum or activity suite. The rebuild retains the app ID `com.zarbiqo.app`, the existing local fact-progress keys and preferences, and the historical release/tag. New lesson-skill progress is stored additively rather than replacing or migrating old fact records.

The six-stage progression and activity set below are now authored in `app/src/main/java/com/zarbiqo/app/domain/Curriculum.kt` and `ActivityCatalog.kt`. All activity checks use the pure domain rules in `MultiplicationEngine.kt`/`ActivityCatalog.kt`; Compose is a presentation layer. This is a code/design audit, not an efficacy study or emulator visual review.

## Existing feature classification

| Existing feature | Classification | Reason and rebuild decision |
| --- | --- | --- |
| Product name/mark, package and application identity | **KEEP** | Retain Zarbiqo and `com.zarbiqo.app`; do not replace the app or alter the release identity. |
| Offline SharedPreferences profile and fact-level `FactProgress`/codec | **KEEP** | Existing canonical `fact_<a>_<b>` records, preferences, due dates and clear-progress behavior remain. New `skill_<lesson-id>` keys are additive under schema version 1. |
| Manifest privacy posture (no network/runtime permissions), local deletion control | **KEEP** | No account, ads, analytics, tracking, network dependency or permission was added. Delete progress now removes fact and skill records but leaves settings. |
| English/Persian UI, RTL handling, digit preference, theme/presentation setting | **KEEP** | Both locales receive the new curriculum/activity copy; number formatting is applied to long answers and generated explanations too. |
| Bottom navigation/wide-window rail, table and settings | **KEEP** | Existing route shell, adaptive navigation, 0–12/optional 0–20 table, hideable answers, row practice, and user settings remain. |
| Existing `Fact`, table arithmetic, question formats and fact generator | **IMPROVE** | Retain fact practice and question types; add checked `Long` whole-number products, place-value terms, written rows, nine/eleven/compensation/line rules, new challenge options and math tests. Legacy fact-table bounds remain intentional. |
| Six generic levels with one repeated four-step example lesson | **REBUILD** | The old sample template is removed from active navigation. It is replaced by six explicitly sequenced stages, 24 authored lessons, worked examples, misconceptions/corrections, unlock criteria and practice links. |
| Short practice, diagnostic, hints/retry, flashcards, memory game | **KEEP / IMPROVE** | Keep the working low-pressure features and improve with curriculum skills, contextual explanation, a non-graded suggested starting point, review entry points and an optional timer gated by both foundation mastery and fact accuracy. |
| Fact-only progress screen/mastery | **IMPROVE** | Preserve fact-level metrics and add a 24-skill ledger, explicit `NEW`/`LEARNING`/`PRACTICING`/`NEEDS_REVIEW`/`MASTERED` states, thresholds and review rules. |
| No dedicated learning activities for the requested techniques | **REBUILD** | Add 26 launchable activity variants; each has a challenge bank, visual/explanatory model, four-answer independent check, hint, and feedback. |
| Existing unit/instrumented tests and historical test reports | **KEEP / IMPROVE** | Keep prior coverage; add strategy, carry, decomposition, compensation, generator, skill-progress, codec, migration-preservation and activity-journey tests. CI run `51365794561` passed the unit/lint/build job and all four API 35 instrumented profiles; earlier failed runs remain documented as debugging history, not current evidence. |
| Old generic lesson sample code as an active destination | **REMOVE** | The obsolete fixed-example path and its visual helper functions were removed from the active source; the new curriculum screens are now routed from `ZarbiqoApp`. Some unused legacy localized resource keys remain for cleanup only if future resource audits confirm they are unreferenced. |

## Six-stage instructional audit

| Stage | Learner progression | Key concepts/methods |
| --- | --- | --- |
| 1. Discover Multiplication | Build equal groups → turn an array → skip-count on a number line → count rectangular area | Repeated addition, commutativity, arrays, number lines, unit squares. |
| 2. Build Basic Facts | Explore zero/one → build ×2 → make ×5 from ×10 and halve → explain ×10 by place value | Meaning before memorization; doubles, halving, tens. |
| 3. Discover Patterns | Double twice for ×4 → triple-double for ×8 → compare three ×9 methods → build from known facts | Repeated doubling; finger model; 10n−n; bounded digit pattern. |
| 4. Develop Smart Strategies | ×11 with middle carry → ×12 as 10+2 → ×100 and multiples → friendly-number compensation | Place value, carrying, decomposition, exact correction. |
| 5. Multiply Larger Numbers | Distributive decomposition → all partial products → area/box model → written algorithm and optional intersections | Multi-digit products, box model, standard written rows; line-intersection scope is explicit. |
| 6. Independent Mastery | Fact families/division → everyday problems → strategy choice/checking → review routine | Transfer, explanation, spaced skill practice; no speed-based mastery. |

All 24 curriculum skills map to at least one `LearningActivity`; the requested activity names are preserved. Additional labs make every lesson skill practicable, including zero/one, ×5, ×10/×100, ×4/×8, ×12, partial products, fact families and strategy choice.

## Technique coverage and mathematical limits

| Requirement | Source implementation | Boundary/check |
| --- | --- | --- |
| Equal groups, repeated addition, skip counting, arrays/commutativity, area | Lesson models and `equal-groups-builder`, `array-architect`, `number-line-explorer`, `rectangular-area-explorer` | Starting at zero, equal jump counts; arrays retain the same squares when rotated. |
| ×0/×1; ×10; ×5 by doubling-to-10 then halving | `zero-one-lab`, `tens-place-value-lab`, `five-from-ten-lab` | Place-value explanation replaces “append a zero” as a standalone rule. |
| ×2/×4/×8 by doubling | `doubling-machine`, `double-twice-studio`, `triple-doubling-ladder` | Each stage doubles the immediately previous total; one/two/three steps are labelled. |
| Three ×9 strategies | `finger-nine-challenge`, `nine-pattern-detective`, `multiplyByNine`/worked lesson | Finger model and digit pattern restricted to ×9 for multipliers 1–9; `9×1` is displayed as 9, not 09. `10n−n` is the general arithmetic check. |
| ×11 including carry; ×12 decomposition; ×100/multiples | `eleven-builder`, `twelve-decomposition-lab`, `hundreds-place-value-explorer` | ×11 shortcut accepts two-digit values only and handles a middle sum ≥10. Other products use checked `Long` arithmetic. |
| Distributive decomposition, known facts, partial products, area/box, standard algorithm | `number-split-workshop`, `known-facts-builder`, `partial-products-grid`, `area-model-architect`, `standard-algorithm-workshop` | All tens/ones cross-products and written multiplier-place rows are checked against the product. |
| Friendly-number compensation | `friendly-number-challenge` and `MultiplicationEngine.compensate` | Signed adjustment reverses exactly the groups added/removed by rounding. |
| Multiplication/division, fact families, real-life use | `fact-family-switch`, `real-life-multiplication` | Same factors and total are connected; activities do not claim a formal grade alignment. |
| Optional line-intersection exploration | `line-intersection-studio`, `MultiplicationEngine.lineIntersection` | Two-digit factors only; diagonal intersection counts, carries and direct-product equality are computed. UI shows grouped arithmetic, not literal line geometry; it is optional and not presented as a general shortcut. |

The domain uses `Int` inputs and checked `Long` products. Fact-table persistence intentionally remains bounded to factors through 20; larger-number activities save their **skill** evidence without writing unsupported multi-digit fact keys. The two-digit eleven and line-intersection models are explicitly scoped. Overflow-checked APIs throw rather than silently wrap.

## Mastery and review decisions

- A skill is marked mastered after at least 5 attempts, at least 80% accuracy, and 3 correct unhinted evidence sessions separated by at least 4 hours.
- Correct-with-hint answers support accuracy/review but do not add independent evidence sessions.
- A wrong skill answer schedules a 15-minute revisit. Correct answers advance transparent local intervals of 1, 3, 7, 14 and 30 days; this is an app rule, not a scientific guarantee.
- Stage unlock requires all skills in all prior stages mastered. This is transparent but demanding; learner/usability research should assess whether it is too restrictive before release.
- The optional 60-second round is hidden until at least 10 fact attempts at 80% accuracy and mastery of all four foundation-stage skills. It never stops a session and its speed does not affect mastery.

## Article comparison and provenance limits

The full Persian Gamma article was retrieved through its WordPress REST API and compared with the current lesson/activity code; findings are summarized in [GAMMA_SOURCE_TRACEABILITY.md](GAMMA_SOURCE_TRACEABILITY.md). The comparison confirms overlap in several multiplication topics and records differences in sequencing, place-value framing, line-intersection presentation, and timed-practice policy. It establishes topic correspondence only: no claim is made that Gamma authored, inspired, endorses, or validated the app, and no wording-level or licensing assessment was performed. This source-level audit and its tests cannot establish classroom efficacy.

For this audit snapshot, hosted API 35 checks passed on `bf686a9`; that is historical evidence only. The active visual-redesign edits are not included in that run. Current local checks and their limits are recorded in [TESTING_REPORT.md](TESTING_REPORT.md). Manual TalkBack/switch-access, large-text/contrast, API 21 physical-device, landscape/foldable/split-screen, runtime English/Persian visual review, and classroom/outcomes evidence remain open. The Gamma method comparison is complete but does not establish provenance or outcomes; see [GAMMA_SOURCE_TRACEABILITY.md](GAMMA_SOURCE_TRACEABILITY.md).
