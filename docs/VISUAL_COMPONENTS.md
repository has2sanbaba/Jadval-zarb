# Reusable visual learning components

**Implementation location:** `app/src/main/java/com/zarbiqo/app/presentation/ui/`<br>
**Audience:** product/design/engineering handoff for the lesson and activity redesign.<br>
**Evidence status:** source and automated tests passed CI run `52080538355` on PR head `b6bda6f`, including four API 35 emulator profiles. CI screenshot capture/upload succeeded; screenshots have not been manually inspected, and accessibility-service/device review remains open.

## Component map

| Component | File | Responsibility | State / route |
| --- | --- | --- | --- |
| `LessonModelExplorer` | `LessonModelExplorer.kt` | Adds one model panel to every lesson. Finds an activity mapped to the current lesson's exact `LessonModel`, creates a task from the lesson's authored example, calls the shared renderer, and exposes a direct activity action. | Preview uses lesson route state and does not write attempts/progress. Missing mapping falls back to the bilingual worked example; a domain test checks mappings. |
| `ActivityModelVisual` | `CurriculumScreens.kt` | Exhaustive `LessonModel` dispatcher shared by the lesson panel and an activity session. Selects the correct visual and passes the answer-reveal context. | Activity session reveals the worked result when `selectedAnswer != null`; lesson preview shows its authored worked example. |
| `EqualGroupsBuilder` / `CounterControl` | `CurriculumScreens.kt` | Build group count and objects-per-group with labeled +/- controls, group containers, dots (or visible zero), and the total of the current construction. | Activity begins at 0/0; a lesson worked example begins preconfigured. `rememberSaveable` keys include activity and task. |
| `ArrayArchitect` | `CurriculumScreens.kt` | Draws a unit-cell array, row/column caption, rotation control, and total. Used for arrays and rectangular unit area. | Rotation is local UI state; activity's direct total is masked until answer. |
| `NumberLineExplorer` | `CurriculumScreens.kt` | Adds equal jumps from 0, shows each landing, exposes reset and jump count. | Jump count is saved only for that activity/task UI instance; it is not progress evidence. |
| `DoublingMachine` | `CurriculumScreens.kt` | Reveals a chain by doubling the immediately previous amount for ×2/×4/×8. | Number of displayed steps is keyed by activity/task; no clock or score. |
| `FiveFromTenVisual` | `CurriculumScreens.kt` | Shows ten local dots as two equal fives and an equation for ×10 followed by halving. | The activity answer remains masked before selection. The groups are illustrative, not draggable. |
| ×9 visuals | `FingerNineVisual`, `NinePatternVisual` in `CurriculumScreens.kt` | Folded-finger tens/ones and a bounded 1–9 digit pattern. | Direct result is hidden before response; domain limits are enforced by `ActivityEngine`. These visuals are specific to 9×n for n=1..9. |
| `ElevenBuilderVisual` | `CurriculumScreens.kt` | Shows the middle digit sum, optional carry-reveal step, and bilingual carry trace. | Carry can be inspected; final product remains masked before response. |
| `PartialProductsVisual` | `CurriculumScreens.kt` | One tappable card per place-value cross-product; combines terms after the independent choice. | An `Int` bitmask tracks revealed cells; each revealed card disables further taps for that task. Total remains hidden before answer. |
| `AreaBoxVisual` / `PartialProductBox` | `CurriculumScreens.kt` | Four labeled boxes arranged 2×2; each box shows factor parts and can reveal its own product. | Per-box `rememberSaveable` key includes activity/task/cell. Direct total is masked before answer. Boxes represent four mathematical terms; they are not scale-accurate geometry. |
| `CompensationVisual` | `CurriculumScreens.kt` | Select lower or upper friendly ten, then display the signed correction for the selected rounding choice. | Current target is local state; computed with `MultiplicationEngine.compensate`; final answer is masked until response. |
| `StandardAlgorithmVisual` | `CurriculumScreens.kt` | Reveals written rows in order and keeps each row labeled by multiplier digit/place value. | Row count is saved per activity/task; row products and final result remain masked before response. |
| `IntersectionVisual` / `IntersectionDiagonalRow` | `CurriculumScreens.kt` | Shows the optional two-digit diagonal trace, one diagonal at a time, including incoming/outgoing carry. | Domain engine rejects factors outside 10..99; activity remains marked optional; total waits for response. |
| `StrategyChoiceVisual` | `CurriculumScreens.kt` | Switches between distributive split and compensation examples. | Selected strategy is local to the activity/task; final product stays masked until response. |
| `SpacedReviewVisual` | `CurriculumScreens.kt` | Shows a review prompt, hint, and count of due unlocked skills. | Count derives from local skill records and existing stage-unlock policy; it does not change scheduling. |
| `HomeEqualGroupsPreview` | `HomeScreen.kt` | Gives every Home visitor a local 3-groups-of-4 picture, caption, and repeated-addition equation. | Decorative geometry has a merged localized accessibility label; it never changes progress. |
| `PageContent`, `LearningCard`, `EquationDisplay`, actions | `CommonComponents.kt` | Shared scroll container, card shell, touch-size controls, and LTR-isolated math text. | Existing 600 dp responsive page breakpoint and 920 dp max content width remain. |

## Visual contract and data flow

1. `CurriculumCatalog` remains the source of lesson IDs, authored examples, bilingual explanation, and `LessonModel`.
2. `ActivityCatalog` remains the source of activity ID, lesson mapping, challenges, and optional status. No image asset or external service is needed.
3. `ActivityEngine.task` supplies checked products, hints and solutions. `ActivityModelVisual` uses the `ActivityTask` challenge as the model input.
4. In the lesson panel, the `ActivityTask` is copied with `lesson.example`; lesson UI state does not submit an answer or record mastery.
5. In an activity session, `LearningViewModel.submitActivityAnswer` remains the only answer/progress path. `revealAnswer` is derived from an already-selected answer, and `task.solution` appears afterward in the existing feedback state.
6. Model controls use local/saveable presentation state. They do not write preferences or progress and do not reset historical keys.
7. Number display uses `formatNumber` and localized resources. Equation strings remain LTR through `EquationDisplay` or explicit `TextDirection.Ltr`; Persian prose uses the active locale.

## Accessibility and responsive contract

- New partial-product/area cards have a localized semantic prompt describing the factors to reveal; after reveal, the accessible description changes to announce the product. Their visible factor equation and question mark provide a non-color cue.
- The home model groups its decorative dots under one localized merged description; the equation remains visible as text.
- Interactive group +/- buttons retain their explicit decrease/increase content descriptions and minimum touch sizing.
- Model panels live inside the existing vertically scrollable `PageContent`; number-line, row/column, and selection strips can scroll horizontally when needed.
- Home progress figures wrap when the available inner width is below 420 dp. Existing shared page behavior switches at 600 dp.
- These are implementation constraints only. No TalkBack, switch-access, contrast, large-text, API 21, orientation, split-screen, foldable, or physical-device test has been completed for this diff.

## UI-test hooks authored

- `lesson_model_panel`, `activity_model_visual`, `lesson_model_try_activity`
- `activity_hundred_groups`, `activity_solution`, `activity_fingers_formula`
- `partial_product_<index>`, `area_box_<index>`, `standard_algorithm_step`, `intersection_next_diagonal`
- `home_model_preview`

`ActivityModelUiTest` adds loops over the actual lesson and activity catalogs, a ×9 lesson-example assertion, and focused answer-masking/reveal/accessibility-label assertions. `HomeReviewUiTest` checks the returning learner's Home preview, due-skill action, and compact-stat wrapping; `LearnerJourneyUiTest` checks the fresh-learner preview. `CurriculumAndActivityTest` checks bilingual lesson fields and exact model-to-activity reachability. Test source presence does not imply execution; see [`TESTING_REPORT.md`](TESTING_REPORT.md).

## Deliberate limits

- The area box is a 2×2 representation of place-value products, not a geometry drawing to scale.
- Place-value ten/hundred models remain localized text/equations instead of one token per unit/hundred, avoiding unbounded visual density.
- The ×9 digit/finger visuals are bounded to 1..9; line-intersection is optional and limited to two-digit factors.
- A model can help derive an answer. Hiding the final result before a choice improves independent response but does not make an activity a validated assessment.
- Screenshots, actual rendering, text clipping, visual hierarchy, and semantics need device validation in English and Persian.
