# Zarbiqo UI/UX audit and redesign

> Historical audit of the earlier UI implementation at base `3b3902af5ec2762c84817e6d2f1536b25f158e9c` and PR CI head `a15deabd4ea8b8edd4dc981478a67cc06e3afb41`. Its prior status section does not verify this task's six-stage rebuild; see [EDUCATIONAL_AUDIT.md](EDUCATIONAL_AUDIT.md) and [TESTING_REPORT.md](TESTING_REPORT.md).

## Scope and evidence boundary

This audit covers the Compose routes, their shared navigation/components, UI state transitions, preference/progress persistence, English/Persian resources, and the UI tests. Source review began on app-bearing base `3b3902af5ec2762c84817e6d2f1536b25f158e9c` before implementation. The authoring container has no Java runtime, Android SDK, `adb`, or emulator; the local Gradle attempt therefore did not start. PR CI run [50712798726](https://github.com/has2sanbaba/Jadval-zarb/actions/runs/50712798726), at head `a15deabd4ea8b8edd4dc981478a67cc06e3afb41`, passed build, unit tests, lint, and connected Android tests on API 35 `google_atd` x86_64 profiles `small_phone`, `pixel_2`, `pixel_2_xl`, and `pixel_tablet`. The screenshot test captured genuine app PNGs and CI uploaded per-profile evidence artifacts. I could not retrieve those artifacts into this workspace because the download redirected to blob storage and ended with `EOF`; the images have not been visually inspected here. Original findings were grounded in source behavior/layout constraints rather than a claimed prior visual reproduction.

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
| Practice session | Mixed/direct/multiple-choice/missing-factor/true-false/word-problem questions, hint, feedback, retry/skip, summary | Text-answer Done/onscreen submission shares a handler that hides the keyboard and clears focus; after a correct answer the input field leaves composition. Sessions are in-memory. |
| Learning check | Five-question diagnostic with skip, completion summary, and suggested next lesson | A 0–1, 2–3, or 4–5 correct result suggests level 0, 1, or 2 respectively; all levels remain open. |
| Flashcards | Ten recall cards, reveal, remembered/again, restart | Attempts update local progress. |
| Memory match | Four equation/product pairs, mismatch continuation, matched-pair count, restart/return | Grid adapts to available width (tested at 320 dp and 720 dp); equation faces hide the product. |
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

## Redesign decisions and verification

The existing Compose/Kotlin architecture and offline-first persistence remain intact. Shared brand color, spacing, shape, and touch-target tokens are applied across screens; the app bar uses the existing Zarbiqo mark. Memory cards now use width-based adaptive columns, content-driven height, and equation faces with the product hidden. Diagnostic completion suggests a cautious, non-graded lesson level while keeping all levels available. English/Persian resources remain aligned. UI coverage exercises the lesson-to-practice journey, diagnostic recommendation, memory privacy/recovery/geometry, all three themes, progress deletion confirmation, flashcards, navigation breakpoints, and localized screenshots.

## Status after implementation

- **FIXED AND VERIFIED IN CI (run 50712798726, head `a15deab`):** the memory equation no longer exposes its product; 320 dp and 720 dp test viewports select readable two- and four-column layouts and large text grows card height; diagnostic scores map to levels 0/1/2 without locking other levels; the top-level app bar shows the existing Zarbiqo mark instead of the inert `×`; lesson/practice progress, theme persistence, delete-dialog paths, memory recovery, and flashcard completion are covered by passing JVM/Compose/Activity tests. Build, lint, JVM tests, and the API 35 instrumentation matrix all passed.
- **IME dismissal implemented; user-visible keyboard state not directly asserted:** IME Done and the on-screen action share a handler that submits, force-clears focus, and hides the keyboard; on correct submission the answer input is removed and feedback/Next are displayed. The emulator test submits through the IME action and verifies the answer field is removed. It does not separately query whether the software-keyboard window is hidden.
- **Genuine screenshots captured, not visually reviewed in this workspace:** CI used UiAutomator to capture 12 PNGs per profile: Home; dark/system Settings; memory match; concept/array lesson, each in English and Persian. Evidence artifacts `zarbiqo-emulator-evidence-small_phone`, `...-pixel_2`, `...-pixel_2_xl`, and `...-pixel_tablet` are attached to [run 50712798726](https://github.com/has2sanbaba/Jadval-zarb/actions/runs/50712798726). Downloading the files locally failed with a storage-host `EOF`, so no image-by-image visual review is claimed.
- **Still pending outside CI:** TalkBack/switch-access review; physical Android/API 21 and ARM-device checks; landscape, foldable, split-screen and physical-device review; independent large-font/color-contrast review. No release or `main` merge is claimed; the verified CI head was `a15deabd4ea8b8edd4dc981478a67cc06e3afb41` and the PR remains open.
