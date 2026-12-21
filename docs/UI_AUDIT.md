# Zarbiqo UI/UX audit and redesign

## Scope and evidence boundary

This audit covers the Compose routes, their shared navigation/components, UI state transitions, preference/progress persistence, English/Persian resources, and the existing UI tests. Source review was completed on the app-bearing base `3b3902af5ec2762c84817e6d2f1536b25f158e9c` before changing the UI. The current authoring container has no Java runtime, Android SDK, `adb`, or emulator; therefore no screen has yet been opened or visually inspected here. The defects below are confirmed from source behavior/layout constraints, not from a claimed visual reproduction. The prior main-branch Android CI run is baseline evidence only, not verification of this audit's changes.

Severity: **P1** blocks a core journey; **P2** materially weakens a feature or usability; **P3** polish/accessibility consistency.

## Route, state, and overlay inventory reviewed

| Route / surface | Entry and behavior | State / navigation notes |
| --- | --- | --- |
| Welcome | First-run language and presentation-style choices, then Begin | Settings persist; language selection recreates the Activity. |
| Home | Recommendation, optional five-question learning check, skip, table/practice/flashcards/memory shortcuts, summary stats | Recommendation depends on attempts and due facts. |
| Learning path | Six open levels, each can enter its lesson | Main bottom bar on compact layouts; navigation rail at widths of 600 dp and above. |
| Lesson | Four instructional steps: concept, equal groups, strategy, array/number line; then practice the level's facts | Current lesson level/step are saved in local preferences; Back returns to the previous destination. |
| Multiplication table | 0–12 or 0–20 grid, answer visibility toggle, cell selection, practice-by-row | Grid scrolls horizontally; selected fact and progress are shown below it. |
| Practice hub | Select groups and question format, start ten-question session, due review, flashcards, memory game | Group/format selection is UI state; learning attempts are saved locally. |
| Practice session | Mixed/direct/multiple-choice/missing-factor/true-false/word-problem questions, hint, feedback, retry/skip, summary | Keyboard is used for direct answers. Sessions are in-memory. |
| Learning check | Five-question diagnostic with skip and completion summary | The completion path currently has no result-based suggested lesson despite the home copy promising a useful starting point. |
| Flashcards | Ten recall cards, reveal, remembered/again, restart | Attempts update local progress. |
| Memory match | Four equation/product pairs, mismatch continuation, matched-pair count, restart/return | Grid was hard-coded to four columns; equation faces included the product. |
| Progress | Empty state or totals, due review, difficult facts, achievements | Derived from locally persisted fact progress. |
| Settings | Language, digit style, theme (system/light/dark), presentation style, table range, delete progress, About | Delete progress uses a confirmation `AlertDialog`; settings and progress storage are separate. |
| About | Product and privacy information | Reached from Settings. |

No bottom sheets or other modal overlays were found. The settings delete-confirmation dialog is the only modal in the reviewed routes. Back handling is implemented for non-tab destinations; tab navigation is handled by the bottom bar/rail.

## Confirmed findings before implementation

### P2 — Memory-match equation faces disclose the answer

`PracticeScreens.kt` rendered equation cards with `equationText(state, fact)` (the default includes the product), while the game pairs that card with a separate product card. This makes the intended recall/matching task immediately solvable by reading the answer on the equation face and conflicts with the localized description “Pair a multiplication fact with its product.” The semantic label already omits the product, so the visible and spoken experiences also disagree.

### P2 — Memory cards use a fixed four-column, fixed-height layout

`PracticeScreens.kt` uses `cards.chunked(4)` at every width and gives each card an 88 dp minimum while its inner content is fixed to 88 dp high. On compact phones this divides the available card width into four narrow columns; equation text and larger font scales have no adaptive column count or content-driven height. The source constraints confirm the responsiveness defect; actual clipping/overflow still requires emulator verification.

### P2 — Learning-check completion does not deliver the promised recommendation

Home copy says the five-question check helps suggest a useful starting point, but a completed diagnostic only shows generic thanks/accuracy and offers “Play again” or “Done” (which opens the learning path without selecting a recommended level). The result is not connected to a next lesson. This is a route/content mismatch confirmed by the `PracticeSessionScreen` completion path and `LearningViewModel` transitions.

### P2 — Direct-answer submission does not explicitly dismiss the software keyboard

The answer field's custom IME Done handler only submits the answer, and the onscreen submit action also leaves focus/IME management untouched. There is no `SoftwareKeyboardController.hide()` or focus clear in this route, so answer feedback and the next-action controls can remain behind the keyboard until it is dismissed separately. This is confirmed from the source path; visual confirmation on an emulator is pending.

### P3 — The top-level app-bar navigation slot contains an inert multiplication glyph

On every main tab, `AppTopBar` places a text `×` in the navigation-icon slot. It has no action or descriptive semantics and reads like a close/navigation control rather than the app's original Zarbiqo mark. This is a small but repeated orientation/accessibility inconsistency.

## Redesign and verification plan

Keep the existing Compose/Kotlin architecture and offline-first persistence. Add reusable brand color, spacing, shape, and touch-target tokens; use the existing Zarbiqo mark in the app bar; make the memory grid adaptive, allow content-driven card height, and hide the answer on equation faces. Make the diagnostic completion explicitly connect a cautious, non-graded result to a suggested lesson while keeping every level available. Add UI coverage for the full lesson-to-practice path, diagnostic-to-lesson recommendation, memory matching and responsive card geometry, and capture real compact/standard screenshots in English and Persian when an emulator is available.

## Status after implementation

- **FIXED AND VERIFIED:** to be filled only after the relevant test/emulator evidence is obtained.
- **FIXED BUT NOT VISUALLY VERIFIED:** to be filled after code changes where local visual inspection is unavailable.
- **NOT FIXED / BLOCKED:** to be filled with exact remaining constraints and evidence.
- Test reports, screenshot artifact path, actual device/configuration matrix, final main SHA, and remaining issues: pending.
