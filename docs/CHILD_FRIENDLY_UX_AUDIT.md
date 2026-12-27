# Child-first UX audit — Zarbiqo

**Baseline inspected:** `c5457d9f7f2f000490a5488153e6d5bb651a4953` (`main` and the active work branch at audit start)<br>
**Working branch:** `arena/f8521c80-jadval-zarb` (active; this task's edits are local and uncommitted)<br>
**Scope:** Home, learning path, all lesson routes, activity library and sessions, practice, progress, settings, shared Compose components, English/Persian resources, state routing, and available UI tests.<br>
**Evidence limit:** This container has no `java`, JDK, Android SDK, `adb`, or emulator, so the current worktree cannot be built locally. Earlier GitHub run `52071518389` passed debug build, lint and JVM tests on head `3469f0763c9f3979eef1015a4d4f3ff133d4473e`, but all four API 35 jobs failed compiling Android tests because of an invalid `assertDoesNotExist` import. The current branch removes that import; there is no rerun yet. No current screenshot or device/accessibility review is claimed. A previous artifact download ended with `EOF`, so no screenshots were visually reviewed.

## Summary

Zarbiqo already has a privacy-preserving, bilingual Compose app, 24 authored lessons, 26 activity entries, a multiplication engine, progress tracking, and several useful controls. The issue was not a lack of screens: the lesson route did not bring the lesson's own mathematical model into view, and a number of activity visuals showed the final answer before the learner chose one. The home route also emphasized text and shortcuts over a visible mathematical idea, and its three-metric row could become cramped on a phone.

This branch adds a shared lesson/activity model renderer, places it in every lesson using that lesson's worked example, masks direct answers until a choice is made, reveals selected place-value steps for exploratory models, keeps a local equal-groups preview visible on Home for new and returning learners, adapts home statistics at narrow widths, and routes due skill reviews from Home to a due activity. These are **source changes awaiting executable verification and visual review**, not a claim that the final UI has passed device testing.

## Route-by-route audit

| Surface | Evidence at baseline | Child-first concern | Change in this branch |
| --- | --- | --- | --- |
| Home | Recommendation, diagnostic, shortcuts, and three progress figures in `HomeScreen.kt` | No math model was visible before entering a lesson; three compact stats shared one row; recommendations counted fact-level due items but not due curriculum skills. | Home always shows an original local equal-groups illustration and repeated-addition equation; the stats wrap below 420 dp; due skills are included and the primary action can open the skill selected for review. |
| Learning path | Six stages, four lessons each, mastery-gated stage buttons | A stage card summarized a path but did not preview a model. Unlock text could dominate the learner's next step. | Lesson routes now include a model panel and a direct activity action; existing stage/unlock rules are retained. |
| Lesson | Objective, explanation, worked equation, prior connection, skill state, misconception/correction | A learner read about a representation but could not manipulate or inspect the corresponding model on that lesson screen. The useful model was elsewhere in the activity library. | `LessonModelExplorer` renders the lesson's own `workedExample` through the shared model renderer and links to the matching activity. No lesson, progress key, or mastery rule is replaced. |
| Activity library | 26 bilingual entries grouped under the six curriculum stages | Catalogue size alone did not show that every lesson had a reachable model; optional line intersections needed a visible scope boundary. | The screen structure remains. Model coverage is tested by mapping all lessons and activities; the line method remains optional and two-digit-limited. |
| Activity session | Four answer choices, hint, feedback, and a model visual | Some models pre-displayed the product or every partial product. This weakened retrieval practice and made the “choose an answer” prompt less meaningful. | Direct totals are masked before selection. Tappable partial-product/area cells and step controls reveal intermediate work; feedback now includes the bilingual worked solution after the learner answers. |
| Practice hub/session | Untimed default, multiple formats, optional timer, hints and progress | Choice chips can require horizontal scrolling; on-device readability has not been assessed. | Existing practice policy and progress logic are preserved. Home skill-review routing is now distinct from fact review. No speed-based mastery was added. |
| Progress | Fact statistics, due facts, skill ledger and review actions | A long ledger may require substantial scrolling; status colors/text and TalkBack order have not been verified on device. | No schema or ledger reset. The home route now recognizes due skills; full accessibility review remains open. |
| Settings/About | English/Persian, digit style, theme, presentation, table range, local deletion and privacy copy | Source labels exist, but focus order, contrast at large fonts, and Persian screen-reader quality are not proven by code presence. | Settings/preferences are not changed by this redesign. No network permission, account, analytics, ad, or SDK is added. |
| Navigation/adaptive shell | Compact bottom bar and wide navigation rail, 600 dp breakpoint; page max width 920 dp | Presence of a breakpoint does not prove every internal card reflows correctly. | Home metrics now use a 420 dp internal breakpoint. Other device/size checks remain pending. |

## Severity-ranked findings and disposition

### P1 — Lesson content and visual models were separated

**Before:** `CurriculumLessonScreen` presented prose and a worked equation, while most model controls lived only in `LearningActivityScreen`. A child had to infer that a later activity corresponded to the current lesson. Merely having `LessonModel` dispatch code was not evidence that the lesson itself supported seeing or exploring that model.

**Change:** `LessonModelExplorer.kt` selects the activity whose `LessonModel` matches the current lesson, adapts its task to the lesson's own example, renders the shared `ActivityModelVisual`, and provides a direct “Explore with a challenge” action. All 24 lesson routes receive the panel. The written/optional-intersection lesson chooses the model-matched optional activity for the lesson CTA; the standard algorithm remains a separate library activity.

### P1 — Final answers appeared in several activity models before the learner responded

**Before:** Arrays, the ×9 pattern, ×11 trace, hundreds, fact families, strategy choice, compensation, partial products, area boxes, written rows, and diagonal carries could expose a product or complete solution before answer selection.

**Change:** Direct totals are hidden until a choice is made. Partial-product and area cells reveal one term per tap; written rows, ×11 carry, and diagonal work progress in explicit steps; compensation offers lower/upper friendly tens and shows the correction with the total masked. A bilingual worked solution appears after the answer. Models whose purpose is iterative construction (groups, number-line jumps, doubling) still let the learner discover the total by completing the representation rather than printing it up front.

**Boundary:** This is scaffolding, not a validated assessment design. The app still treats an activity attempt under its existing hint/mastery policy; the new controls do not alter persisted evidence, the timer gate, or historical progress keys.

### P2 — Home did not show multiplication before navigation

**Before:** The first screen was primarily copy, an optional diagnostic, and generic shortcuts.

**Change:** Home always shows three equal groups of four dots and the matching repeated-addition equation using the selected numeral style; its recommendation and action remain progress-aware. This is local Compose geometry, not a downloaded illustration. It is descriptive rather than decorative and has a merged accessibility label.

### P2 — Home could overlook skill review and compress statistics

**Before:** Home selected review using due fact records only and kept three statistics in one row at every width.

**Change:** It also detects due curriculum skills and routes the primary action to `openRecommendedSkillReview`; it wraps the third statistic under the first pair below 420 dp. The ordinary untimed practice route remains available.

### P2 — Some model tasks were mostly textual or non-manipulable

**Before:** The real-life activity showed a story without a corresponding group builder; zero/one was a bare equation; some place-value/strategy tasks were static text.

**Change:** Real-life and zero/one now share the equal-groups builder. The ×5 activity shows two visible fives that form a ten; strategy/compensation choices and stepwise products support exploration. Some place-value displays remain equation/text-based rather than full base-ten block manipulatives; see residual risks.

### P2 — Responsive and assistive-technology evidence is incomplete

Touch-size tokens and adaptive shell code exist, but code is not a TalkBack test and a 48 dp target does not prove correct reading order or comfortable play. This branch adds semantics for home illustration and tappable partial-product cells and keeps content scrollable. API 21, RTL device review, large font, TalkBack, switch access, landscape, split-screen, foldables, and screenshot-by-screenshot inspection are still pending.

## Positive constraints retained

- App ID `com.zarbiqo.app`, Zarbiqo identity, six-stage curriculum, 24 lesson IDs, 26 activity IDs, multiplication engine, preferences and fact/skill progress keys remain intact.
- All four foundation skills, the existing spaced unhinted mastery evidence, and stage unlock rules remain unchanged.
- The optional timer remains optional and gated by at least ten fact answers, 80% accuracy, and mastery of all four foundation skills. Speed does not establish mastery.
- Offline-first/local storage and privacy posture remain; no internet service, remote art, account, ads, analytics, tracking, or unnecessary dependency was introduced.
- Historical `v1.0.0` release/tag and repository history were not changed. No release workflow was run.

## Verification state after the source edits

- **Implemented but not executed on this active worktree:** lesson model panel, shared answer-masking model renderer, answer-after-choice explanation, persistent Home preview, skill-due review selection, responsive Home stats, and corresponding tests.
- **Local gates unavailable:** Java/JDK and Android SDK tools are absent. Earlier CI run `52071518389` passed build/lint/JVM tests on its exact previous head but failed Android-test compilation on the bad import; that import is removed locally and still needs a rerun. Current worktree screenshots, TalkBack, and device review remain pending.
- **Not visually reviewed:** no device screenshots from this branch. The artifact-download attempt for pre-existing Actions evidence ended with `EOF`; existing evidence is not treated as proof of these edits.
- **Historical CI anomaly:** GitHub's API returned a successful run for baseline SHA `c5457d9…`, covering build/lint/unit and four API 35 emulator profiles, but its reported timestamp is after the system date. It also predates these edits, so it cannot validate them in any case.

See [`VISUAL_LEARNING_AUDIT.md`](VISUAL_LEARNING_AUDIT.md), [`VISUAL_REDESIGN_PLAN.md`](VISUAL_REDESIGN_PLAN.md), [`VISUAL_COMPONENTS.md`](VISUAL_COMPONENTS.md), and [`TESTING_REPORT.md`](TESTING_REPORT.md) for inventories and acceptance evidence.