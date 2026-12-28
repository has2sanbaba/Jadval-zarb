# Learning methodology and product decisions

## Curriculum structure

The new path in `app/src/main/java/com/zarbiqo/app/domain/Curriculum.kt` is a six-stage progression with four authored lessons per stage:

1. **Discover Multiplication** — equal groups, commutativity through arrays, skip-counting/equal jumps, rectangular area.
2. **Build Basic Facts** — ×0/×1, doubling for ×2, ×5 from ×10 then halving, ×10 through place value.
3. **Discover Patterns** — double twice for ×4, triple-doubling for ×8, three bounded ×9 views, and using known facts.
4. **Develop Smart Strategies** — two-digit ×11 with a carried middle sum, ×12 as 10n + 2n, ×100 and multiples by place value, friendly-number compensation.
5. **Multiply Larger Numbers** — distributive decomposition, all tens/ones partial products, the area/box model, the standard written algorithm compared with an optional line-intersection exploration.
6. **Independent Mastery** — fact families and division, everyday equal-group problems, strategy choice/checking, and spaced review.

Each lesson stores bilingual objectives, an explanation, a worked example, a connection to prior learning, a common misconception and a correction. The active UI renders Persian/English copy with the learner's digit preference and isolates equations left-to-right. Stage *n* is enabled only when every skill in earlier stages meets the mastery rule; learners can repeat any activity in an unlocked stage. This deliberate progression replaces the former generic six-level/four-step example template.

## Activity set

`ActivityCatalog.kt` supplies 26 launchable activities (all lessons have at least one activity; some skills have more than one): Equal Groups Builder, Array Architect, Number-Line Explorer, Doubling Machine, Finger Nine Challenge, Nine Pattern Detective, Eleven Builder, Number Split Workshop, Friendly Number Challenge, Area Model Architect, Standard Algorithm Workshop, optional Line Intersection Studio, Real-Life Multiplication, Rectangular Area Explorer, Zero and One Lab, Five-from-Ten Lab, Tens Place-Value Lab, Double-Twice Studio, Triple-Doubling Ladder, Known-Facts Builder, Ten-and-Two Decomposition Lab, Hundreds Place-Value Explorer, Partial Products Grid, Fact-Family Switch, Strategy Choice Challenge, and Spaced Skill Review.

Activities generate a checked product and four distinct answer choices from deterministic challenge banks. Several models are manipulable (group/item counters, rotate an array, advance equal jumps, reveal successive doubles); every activity has a visible explanation/hint path and a four-task independent check. Wrong answers show the correct method plus the corresponding lesson's misconception and correction. Hints are supportive and recorded; a hint-assisted correct response does not count as independent mastery evidence.

## Strategy and model boundaries

- **Equal groups/repeated addition:** factors retain their group-count/amount meaning; number-line jumps skip-count by the amount in each group.
- **Commutativity/arrays/area:** rotating rows and columns preserves the unit-square count. Area boxes enumerate every cross-product.
- **×0/×1/×10/×100:** zero/one are explained by group meaning; tens and hundreds are named as place values rather than an unexplained “add zeros” rule.
- **×2/×4/×8 and ×5:** the doubling machine advances the previous total; ×5 derives from a ten-product and halves it.
- **×9:** `ActivityEngine.fingerNine` implements the n-th folded finger, `multiplyByNine` implements 10n−n, and `nineDigitPattern` is restricted to n=1…9. The digit-pattern view explicitly notes the leading-zero case for 9×1.
- **×11:** the two-digit shortcut is limited to 10…99; `multiplyByEleven` preserves the middle ones digit and carries middle tens into the hundreds (e.g., 57×11 = 627 and 99×11 = 1089).
- **×12, decomposition, partial products, area and written rows:** each place-value contribution is calculated with `Long` product arithmetic and included before recombination.
- **Compensation:** the engine records the friendly-factor product and a signed correction; it checks that the corrected result equals direct multiplication.
- **Line intersections:** optional and restricted to two-digit factors. `lineIntersection` derives ones, cross, and tens diagonal intersection groups, carries each group into the next, and checks against the direct product. The UI presents grouped counts/carries rather than a literal line drawing; it is a conceptual extension, not a more efficient general algorithm. Standard place-value methods remain the main instruction.
- **Division/fact families:** the same product and factors are shown in related multiplication and division statements.

## Mastery, review, and assessment

`SkillProgress` is separate from pre-existing `FactProgress`. Skill mastery is visible and requires at least 5 attempts, at least 80% accuracy, and 3 correct, unhinted evidence sessions separated by 4 hours or more. Four answers in one activity cannot manufacture four spaced sessions. A review due date can change a mastered skill's current status to “Needs review” without erasing the mastery record. These thresholds are product rules, not validated educational cut-offs.

An incorrect skill response schedules a 15-minute revisit. Correct responses advance local review boxes through 1, 3, 7, 14, and 30 days. The due-first `SkillReviewPlanner` only affects the optional review path; it is not a grade. Existing fact-level progress and its codec remain intact. New skill records are additive `skill_<lesson-id>` SharedPreferences entries under the existing schema version; the explicit Delete Learning Progress action removes both fact and skill records while preserving preferences.

The five-question diagnostic remains optional and non-graded. Untimed practice is the default. An optional 60-second practice round is exposed only after at least 10 recorded fact answers at 80% accuracy **and** mastery of every skill in the four-lesson foundation stage. It never auto-stops the session, imposes no penalty, and speed is not part of either mastery formula.

## Source and evidence note

The Persian Gamma article [`ways-to-multiply-easily`](https://gamamath.com/2026/08/15/ways-to-multiply-easily/) was compared with the current lessons, activities, math rules, and practice policy; the method-level findings are in [Gamma source traceability](GAMMA_SOURCE_TRACEABILITY.md). Several topics overlap, while sequence, place-value framing, the literal line drawing, timer policy, and app-only models differ. This establishes topic correspondence only—not source provenance, endorsement, verbatim reuse, translation fidelity, or learning validation. The optional line-intersection activity remains bounded to two-digit exploration and is not validated by the article.

## Inclusion and privacy

English LTR and Persian RTL copy are supplied for curriculum and activity descriptions. Numeric output respects automatic/Latin/Persian digit style; equations use LTR isolates inside both layouts. Activities use responsive/scrollable rows and accessible text for key visual models. The learning path does not ask for age, grade, account, network connection, or placement score. All records remain in the existing local private SharedPreferences store; no permission, account, analytics, ad, tracking, or network dependency was added.

## What this methodology does not claim

The implementation has not been evaluated in a classroom or controlled learning study. As historical evidence for an earlier branch snapshot, GitHub Actions run `51365794561` on `bf686a9` passed JVM tests, lint, debug assembly, and instrumented UI/persistence tests on four API 35 profiles. The merged visual-learning changes passed CI run `52080538355` on four API 35 profiles. These automated checks validate math and flows, not educational outcomes, accessibility conformance, or a universally appropriate mastery threshold. The current release-preparation version bump is a separate, not-yet-tested change on the active branch; see the [current testing report](TESTING_REPORT.md), [release process](RELEASING.md), and [research notes](research.md) for the evidence boundary and cautious external context.
