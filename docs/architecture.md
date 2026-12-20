# Architecture

## Scope

MultiplyWise is a single-process, single-activity Kotlin application. Jetpack Compose renders the interface; the application has no backend, account service, network permission, analytics SDK, or native-code module. The code is organized into domain, data, presentation-state, and UI packages rather than a large framework stack.

## Layers and ownership

- **`domain/`** contains immutable multiplication facts and pure rules: table/fact-family generation, product and missing-factor checks, digit normalization, deterministic-friendly question generation, review prioritization, number formatting, progress status, and review scheduling. These types do not depend on Android or Compose.
- **`data/`** defines `LearningRepository` and `LearningSnapshot`, then implements them with private `SharedPreferences`. Preferences have validated defaults; each canonical commutative fact key maps to a versioned, comma-separated `FactProgressCodec` record. Invalid or malformed records are ignored instead of blocking startup. `clearLearningProgress()` removes fact records while retaining language and appearance settings.
- **`presentation/`** keeps app navigation and learning-session state in `LearningViewModel` (`StateFlow<AppUiState>`). It coordinates domain rules with the repository and records answers. It uses Android's `ViewModel` lifecycle so transient screen state survives activity recreation; durable learning facts/preferences are read from local storage on process startup.
- **`presentation/ui/`** is a set of state-driven Compose screens and shared components. Screens receive state and callbacks; they do not write to storage directly. Navigation is deliberately small and local (`Destination` plus a back stack), with top-level tabs and child pages.
- **`MainActivity`** owns the Compose host and wraps the base context with the saved English/Persian locale. The manifest does not consume orientation or screen-size changes, so normal Android recreation and size changes remain available to Compose.

## Learning-data flow

1. A question or game selects a canonical `Fact` using the chosen groups and current progress.
2. The view model grades the answer with `Question.isCorrect` and `AnswerNormalizer` where text input is used.
3. One attempt is recorded for the fact (a repeated wrong retry in the same question does not inflate the error count).
4. The repository updates the fact's attempts, hints, successful-session evidence, review box, and due time, then exposes the snapshot to progress/table screens.
5. Language, number style, appearance, lesson position, and onboarding state are preferences. Changing language recreates the activity but does not clear learning history.

The scheduler uses an intentionally understandable priority order: due facts, then new facts, then lower-accuracy facts that are not currently due; a seeded `Random` can be supplied in tests. Review intervals and the mastery threshold are product policy, not an adaptive model trained on personal data.

## Layout and accessibility

The app uses a bottom navigation bar on narrower windows and a navigation rail at a 600 dp width breakpoint. Main content has a bounded maximum width and scrolls vertically; the multiplication table scrolls horizontally, which avoids shrinking 13–21 columns into unreadable cells. There is no forced orientation or fixed device size. Equations use left-to-right isolates and an explicit LTR text direction inside both English and Persian layouts.

Buttons and table cells expose semantics/test tags, the table and visual models have spoken descriptions, and interactive targets are sized for touch. The app follows system font scaling and supports the system, light, and dark theme choices. These implementation choices are not a substitute for a manual TalkBack, large-font, contrast, or foldable-device audit; see [Testing](testing.md).

## Persistence and failure behavior

Learning data is small and local, so the current version uses `SharedPreferences` rather than a database. The format has a schema-version marker and a codec boundary to make a future migration possible. It is not encrypted by this app. `allowBackup="false"` avoids including this profile in Android backup/restore. No export/import feature exists yet.

## Known architectural limits

- Repository construction is currently direct in `LearningViewModel`; there is no dependency-injection framework.
- Navigation and some session state are in memory. A process kill preserves recorded facts and preferences, but does not promise to resume an unfinished question or memory board.
- Review scheduling is deterministic and rule-based, not personalized by a cloud service.
- There is no tablet-specific multi-pane destination or persistent game state.
