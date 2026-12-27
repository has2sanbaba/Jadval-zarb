# Visual learning audit — 24 lessons and 26 activities

**Source baseline:** `c5457d9f7f2f000490a5488153e6d5bb651a4953` on active branch `arena/f8521c80-jadval-zarb`.<br>
**Post-change review:** source at commit `bb5f731` in `CurriculumScreens.kt`, `LessonModelExplorer.kt`, `HomeScreen.kt`, `LearningViewModel.kt`, and both locale resource files.<br>
**Method:** enumerate the actual `CurriculumCatalog.lessons`, `ActivityCatalog.activities`, and `LessonModel` dispatch; trace entry points and mathematical data. No screen was counted as “working” merely because it exists.<br>
**Boundary:** this is not a manual visual/device review. No local JDK/Android SDK/emulator is available, so Gradle was not run locally. After the invalid import found by run `52071518389` was removed, CI run `52080538355` on PR head `b6bda6f` passed build/lint/JVM tests and all four API 35 emulator profiles. CI screenshots were captured/uploaded, but have not been inspected manually.

## Lesson audit (24/24)

Every lesson has a bilingual objective, explanation, worked example, prior-learning connection, common mistake, and correction in `Curriculum.kt`. `LessonModelExplorer` chooses an activity with the matching model and supplies the lesson's own example to the shared renderer. The activity library remains separately available; the lesson panel also routes directly into its mapped activity.

| # | Lesson ID | Model | Visual evidence and learning check | Source-level finding / residual |
| ---: | --- | --- | --- | --- |
| 1 | `equal-groups` | `EQUAL_GROUPS` | Lesson preview starts at its example; activity has independent group/item counters, group containers and a computed total. | Zero-item groups use a visible 0. Dot count is bounded by the authored example. |
| 2 | `array-commutative` | `ARRAY_COMMUTATIVE` | Dot array can rotate; row/column caption changes while the grid stays the same; direct total is masked until an answer. | The grid uses unit cells, not a manipulable geometric transform. |
| 3 | `number-line` | `NUMBER_LINE` | One equal jump at a time, landing points from zero, reset control and jump counter. | Horizontal scrolling handles wider sequences; actual reachability at font scale/device sizes is pending. |
| 4 | `area-grid` | `AREA_GRID` | Shares the row/column unit-square array and rotation control; activity total waits for selection. | This is an array of unit cells, not a continuous area-measurement tool. |
| 5 | `zero-one` | `ZERO_ONE` | Equal-group builder makes group count and zero items visible; lesson example is preconfigured. | Empty groups are a symbolic picture; there is no physical-object animation. |
| 6 | `doubling-two` | `DOUBLING` | Step control carries each result forward through successive doubles. | No timer is involved. |
| 7 | `five-from-ten` | `FIVE_FROM_TEN` | Ten dots are displayed as two equal fives; equation represents doubling to ten and halving. | Static ten-frame-style grouping; not a draggable halving activity. |
| 8 | `ten-place-value` | `PLACE_VALUE_TEN` | Bilingual place-value statement tracks ones becoming tens; result is hidden in an activity until selection. | Text/equation, not animated base-ten blocks; this is a specific backlog item if richer manipulation is desired. |
| 9 | `four-double-twice` | `DOUBLE_TWICE` | Two successive doubles share the same stepwise machine. | Labels describe the sequence; no independent visual block count. |
| 10 | `eight-triple-doubling` | `TRIPLE_DOUBLING` | Three successive doubles share the same stepwise machine. | Correctness depends on retaining each prior result; no speed criterion. |
| 11 | `nine-methods` | `NINE_METHODS` | Lesson example is normalized to the multiplier for the finger model; library has bounded finger and digit-pattern activities. | Finger/digit patterns apply to ×9 with multipliers 1–9 only. They are not generalized to arbitrary factors. |
| 12 | `known-facts` | `BUILD_FROM_FACTS` | Factor split is rendered as known part plus the remaining group; activity result is not printed before choice. | The equation is a compact representation rather than a manipulable set of groups. |
| 13 | `eleven-builder` | `ELEVEN_CARRY` | Middle sum, carry and result have distinct stages; carry can be revealed; final product waits for the answer. | Shortcut is limited to the authored two-digit ×11 examples; place-value/standard method remains the check. |
| 14 | `twelve-decompose` | `TWELVE_DECOMPOSE` | Displays 10 groups plus 2 groups in one fact family; answer is not printed in the pre-answer activity model. | Partial values are symbolic; no split-panel control is needed to preserve the distributive relation. |
| 15 | `hundred-place-value` | `PLACE_VALUE_HUNDRED` | States groups of hundreds and tracks total hundreds to the product; values are masked until selection in activities. | Uses place-value text/equation instead of one hundred tiny tokens. |
| 16 | `friendly-compensation` | `COMPENSATION` | Activity can choose lower or upper friendly ten and displays the signed correction; total waits for selection. | Both choices are computed through `MultiplicationEngine.compensate`; exercise remains a symbolic model. |
| 17 | `distributive-decomposition` | `DISTRIBUTIVE` | Every place-value partial product is a separate tappable tile; all products and total begin hidden in the activity. | Tapping tiles is optional exploration and reveals partials one at a time. |
| 18 | `partial-products` | `PARTIAL_PRODUCTS` | Same checked cross-products as individual answer-reveal tiles; total stays hidden before selection. | Cells are not proportionally sized by place value; labels carry the mathematical meaning. |
| 19 | `area-box` | `AREA_BOX` | Four place-value products form a 2×2 bank; each cell reveals separately and their total waits for selection. | It is a clearly labeled product box, not a scale-accurate rectangle. |
| 20 | `written-and-lines` | `STANDARD_AND_INTERSECTION` | Lesson uses the optional two-digit diagonal/carry model; matching CTA opens its activity. | Line-intersection is explicitly optional and restricted to two-digit factors; standard algorithm has its own library entry. |
| 21 | `fact-family-division` | `FACT_FAMILY` | Connects multiplication to division with the product masked until answer selection. | Equation-based; no draggable division partition. |
| 22 | `real-life` | `REAL_LIFE` | Story prompt is paired with the equal-groups builder rather than story text alone. | Story objects are represented by generic local dots/groups, not context-specific pictures. |
| 23 | `choose-strategy` | `STRATEGY_CHOICE` | Chips switch between distributive split and compensation; total stays hidden until answer. | Two authored approaches are compared; this does not claim they are the only valid methods. |
| 24 | `spaced-review` | `SPACED_REVIEW` | Shows representative fact, hint, and count of currently due unlocked skills; normal answer task remains untimed. | Review intervals are transparent local app rules, not validated or adaptive learning science. |

## Activity audit (26/26)

| # | Activity ID | Model | Actual visual/control path | Answer visibility before choice |
| ---: | --- | --- | --- | --- |
| 1 | `equal-groups-builder` | `EQUAL_GROUPS` | Adjust group count and items per group; see one local group container per group. | Shows the total generated by the learner's current construction, not a pre-filled target answer. |
| 2 | `array-architect` | `ARRAY_COMMUTATIVE` | Unit grid, row/column caption, rotate control. | Direct total hidden; learner can count the visible cells. |
| 3 | `number-line-explorer` | `NUMBER_LINE` | Add equal jumps, inspect each landing, reset. | Starts at zero; total is discoverable by completing the jumps. |
| 4 | `doubling-machine` | `DOUBLING` | Reveal one doubling at a time from the previous result. | Starts with the first amount only; later values require explicit steps. |
| 5 | `finger-nine-challenge` | `NINE_METHODS` | Ten finger markers and selected folded finger for a 1–9 multiplier. | Product field is a question mark; tens/ones structure remains available by design. |
| 6 | `nine-pattern-detective` | `NINE_METHODS` | Bounded 1–9 table with the target row highlighted. | Target product is masked; digit pattern remains as a clue. |
| 7 | `eleven-builder` | `ELEVEN_CARRY` | Middle sum/carry explanation with a carry-reveal button. | Carry and product are staged; final product remains masked until selection. |
| 8 | `number-split-workshop` | `DISTRIBUTIVE` | Tap each place-value product tile; combine afterward. | Each tile and total starts masked. |
| 9 | `friendly-number-challenge` | `COMPENSATION` | Select lower/upper friendly ten; inspect signed adjustment. | Final product masked; the chosen correction remains visible. |
| 10 | `area-model-architect` | `AREA_BOX` | Four place-value boxes, each separately revealable. | Individual products and grand total begin masked. |
| 11 | `standard-algorithm-workshop` | `STANDARD_ALGORITHM` | Show written rows one at a time, with place-value labels. | Row products and result begin masked. |
| 12 | `line-intersection-studio` | `STANDARD_AND_INTERSECTION` | Optional two-digit diagonal trace with carry; reveal next diagonal. | Totals/digits are staged; full result waits for the choice. |
| 13 | `real-life-multiplication` | `REAL_LIFE` | Local story plus adjustable equal-groups builder. | Builder begins at zero groups/items; result reflects current construction. |
| 14 | `rectangular-area-explorer` | `AREA_GRID` | Unit array with rows/columns, turn control and answer prompt. | Direct total masked until selection. |
| 15 | `zero-one-lab` | `ZERO_ONE` | Group builder shows count and empty/one-item group structure. | Begins at zero groups/items; child constructs the example. |
| 16 | `five-from-ten-lab` | `FIVE_FROM_TEN` | Ten-dot illustration split into two fives plus equation. | Final product masked until selection. |
| 17 | `tens-place-value-lab` | `PLACE_VALUE_TEN` | Localized ones→tens statement. | Product masked; no remote illustration or decimal-zero shortcut claim. |
| 18 | `double-twice-studio` | `DOUBLE_TWICE` | Two-step doubling machine. | Each step is explicit. |
| 19 | `triple-doubling-ladder` | `TRIPLE_DOUBLING` | Three-step doubling machine. | Each step is explicit. |
| 20 | `known-facts-builder` | `BUILD_FROM_FACTS` | Known-fact split equation with the remaining group. | Result remains undisplayed. |
| 21 | `twelve-decomposition-lab` | `TWELVE_DECOMPOSE` | 10+2 group expression. | Result remains undisplayed. |
| 22 | `hundreds-place-value-explorer` | `PLACE_VALUE_HUNDRED` | Groups-of-hundreds statement and expanded place-value expression. | Hundred count and final product masked until selection. |
| 23 | `partial-products-grid` | `PARTIAL_PRODUCTS` | Four tens/ones cross-product tiles for each authored two-digit challenge; each tile is individually revealable. | Tiles and final total begin masked. |
| 24 | `fact-family-switch` | `FACT_FAMILY` | Multiplication/division pair. | Product is masked before selection. |
| 25 | `strategy-choice-challenge` | `STRATEGY_CHOICE` | Switch between a split and compensation equation. | Final result masked. |
| 26 | `spaced-review-practice` | `SPACED_REVIEW` | Shows a representative review prompt and due-skill count. | Multiplication answer remains a prompt; due logic is based on local progress. |

## Coverage checks added in source

- JVM test checks every lesson's bilingual instructional fields and that an activity exists for its exact model; all `LessonModel` values are represented in the activity catalog.
- Compose/Android test iterates all 24 lesson routes and asserts the lesson model panel, shared renderer, and activity action exist.
- Compose/Android test iterates all 26 activity IDs and asserts the shared visual renderer is present.
- Home UI test checks that an unlocked due skill routes from the primary Home action to skill review, the model preview remains for a returning learner, and metrics wrap at compact width; the fresh-learner journey test also checks the preview.
- Focused tests check that the hundreds model masks its total until answer selection and that a partial-product tile reveals only its own product and updates its accessibility description.
- Existing math-domain tests still cover exact products, ×11 carry, ×9 limits, decomposition, compensation, written products, and two-digit line-intersection traces.

These checks are implemented in source. CI run `52080538355` passed the JVM, Compose/Android UI, and math-domain test suites; see [`TESTING_REPORT.md`](TESTING_REPORT.md) for the run and its evidence limits.

## Residual learning/design risks

1. Many secondary models remain symbolic equations rather than manipulable base-ten blocks. Richer place-value manipulatives are a follow-up if they can be built from local Compose primitives without obscuring place labels.
2. An answer can be inferred from any complete mathematical model; masking removes direct pre-display but does not turn guided modeling into a controlled assessment. Existing mastery rules should not be described as a validated test.
3. The intersection approach is not a literal geometric line drawing; it displays diagonal grouped arithmetic and carries. The two-digit limitation and optional badge remain essential.
4. UI composition and accessibility semantics need manual review at compact/wide sizes, RTL, font scale, TalkBack and switch access. CI screenshots from the new code were captured and uploaded, but have not been visually inspected.
5. The four-stage/twenty-four-skill mastery gate and review intervals remain product policy, not an efficacy claim.

See [`CHILD_FRIENDLY_UX_AUDIT.md`](CHILD_FRIENDLY_UX_AUDIT.md) for route-level findings and [`TESTING_REPORT.md`](TESTING_REPORT.md) for the current execution boundary.