# Verification report — visual-learning work and failed Android CI

**Updated:** 2026-12-20 (UTC)<br>
**Active branch:** `arena/f8521c80-jadval-zarb`<br>
**Base / current `HEAD`:** `c5457d9f7f2f000490a5488153e6d5bb651a4953`<br>
**Current worktree:** local and uncommitted; contains the visual-learning implementation plus the follow-up fix for the failed Android-test compilation. Home's model preview remains visible for returning learners, with added EN/FA semantics assertions.

## Failed GitHub Action and code fix

GitHub Actions run [`52071518389`](https://github.com/has2sanbaba/Jadval-zarb/actions/runs/52071518389), on the earlier head `3469f0763c9f3979eef1015a4d4f3ff133d4473e`, had this result:

- **Passed:** `Build, lint, and unit tests` (debug assembly, JVM unit tests, and lint).
- **Failed:** all four API 35 emulator matrix jobs before instrumentation tests ran. `:app:compileDebugAndroidTestKotlin` could not resolve the import `androidx.compose.ui.test.assertDoesNotExist` in `HomeReviewUiTest.kt`.
- **Current fix:** the unavailable import is removed on active branch `arena/f8521c80-jadval-zarb`. The assertion itself remains, consistent with existing Compose UI test usage.
- **Verification status:** the current worktree has not been compiled or rerun in CI. Do not report the old run as green or the local fix as confirmed.

## Local environment and static checks

`java`, `javac`, `sdkmanager`, and `adb` are absent from `PATH`; `JAVA_HOME`, `ANDROID_HOME`, and `ANDROID_SDK_ROOT` are unset. Attempting `./gradlew :app:compileDebugAndroidTestKotlin --no-daemon --console=plain` stopped immediately with `JAVA_HOME is not set and no 'java' command could be found in your PATH`. Static checks below passed on the current worktree, but do not replace Android compilation or emulator execution.

| Check | Current result | Evidence boundary |
| --- | --- | --- |
| `git diff --check` | **Passed** | Checks tracked diff formatting only. |
| Changed-file whitespace/conflict scan | **Passed: 30 changed/untracked files** | No trailing whitespace or conflict markers in the scanned text files. |
| English/Persian XML parse, resource-key and format-placeholder parity | **Passed: 378 named resources per locale** | Does not compile Android resources or validate runtime copy. |
| `R.string` reference resolution | **Passed: 324 distinct keys** | Source scan only. |
| Kotlin syntax parse | **Passed: 47 app source/test files using tree-sitter-kotlin** | Grammar only; cannot resolve imports/types or compile Compose. |
| Local Markdown link targets | **Passed: 60 links across 33 docs** | Local targets only; external URLs are not fetched. |
| `:app:assembleDebug`, `:app:testDebugUnitTest`, `:app:lintDebug`, `:app:connectedDebugAndroidTest` on this worktree | **Not run** | No local JDK/Android SDK/`adb`/emulator. |
| Screenshot, TalkBack, switch access, large font, RTL/LTR device review | **Not performed** | No current capture is claimed as reviewed. |

## Authored test coverage

- `app/src/test/java/com/zarbiqo/app/domain/CurriculumAndActivityTest.kt`: bilingual lesson fields, exact lesson-model-to-activity mapping, catalogue reachability, and multiplication-method coverage.
- `app/src/androidTest/java/com/zarbiqo/app/presentation/ui/ActivityModelUiTest.kt`: catalogue loops for all lessons and activities; answer masking/reveal; partial-product accessibility; ×9 example.
- `app/src/androidTest/java/com/zarbiqo/app/presentation/ui/HomeReviewUiTest.kt`: due-skill route, Home preview for a returning learner, and compact-width statistics.
- `app/src/androidTest/java/com/zarbiqo/app/presentation/ui/LearnerJourneyUiTest.kt`: fresh-learner Home preview.
- `app/src/androidTest/java/com/zarbiqo/app/presentation/ui/LocalizedAppScreenshotTest.kt`: localized Home accessibility description and lesson-model label in English and Persian, alongside emulator screenshot captures.

Test source is not a passing result. No runtime report exists for the current worktree.

## Acceptance gate still open

1. Run `./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:connectedDebugAndroidTest` on JDK 17 + Android SDK/API 35 after finalizing this worktree.
2. Inspect EN/FA captures on compact phone, phone, large phone, and tablet for clipping, equation direction, numeral format, model density, answer/reveal/feedback, persistent Home preview, responsive statistics, and due-review routing.
3. Review focus order, semantics, target size, TalkBack, switch access, large fonts, contrast, RTL shaping, keyboard/d-pad, and API 21/device behavior.
4. Keep educational efficacy, mastery thresholds, and classroom outcomes explicitly unvalidated absent separate study.

See [`DESIGN_SPEC.md`](DESIGN_SPEC.md), [`VISUAL_LEARNING_AUDIT.md`](VISUAL_LEARNING_AUDIT.md), and [`KNOWN_LIMITATIONS.md`](KNOWN_LIMITATIONS.md) for requirements and remaining limitations.
