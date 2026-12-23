# Current branch — verification report

**Date:** 2026-12-20 (UTC)<br>
**Branch:** `arena/ff374180-jadval-zarb` (active)<br>
**Base:** `7ae8f9540bb6ac999f0c9c872467ce362fd2f8d9`<br>
**Status:** GitHub CI on `177ae8f` passed the JVM unit tests, lint, and debug APK build. All four API 35 emulator profiles completed the Compose suite with one remaining failure: the strategy-choice test's exact equation-text matcher did not find its expected substring. The current working tree compares the rendered semantics before and after strategy selection instead; this adjustment needs a CI rerun. Local Gradle is blocked because Java is not installed.

## Gradle / Android checks

| Check | Local result | Latest hosted evidence |
| --- | --- | --- |
| `./gradlew :app:compileDebugKotlin` | **Not run locally** | `java -version` reports `java: command not found`; main Kotlin compilation succeeded in CI run `51271007744` on `177ae8f`. The current instrumented-test assertion edit has not been compiled yet. |
| `./gradlew :app:testDebugUnitTest` | **Not run locally** | The JVM unit suite passed in CI run `51271007744` on `177ae8f`; the current edit only changes an instrumented UI test and documentation. |
| `./gradlew :app:lintDebug` | **Not run locally** | Lint passed in CI run `51271007744` on `177ae8f`; no lint result exists for the current edits. |
| `./gradlew :app:connectedDebugAndroidTest` | **Not run locally** | CI run `51271007744` failed on one strategy-choice text assertion in all four API 35 profiles. The working tree now compares the rendered equation semantics before and after selection; this has not been rerun. |

Recent CI history:

| GitHub Actions PR run | Result | Evidence |
| --- | --- | --- |
| `51267985015` | **Failed on `05d55cd8a6707917807dfc9f163f433b4887b8fc`** | `:app:mergeDebugResources` failed while flattening `activity_spaced_review_tip` in `values/strings.xml` with an invalid-escape error. A later commit removes the possessive apostrophe; the next CI run passed resource compilation. |
| `51268468952` | **Failed on `0d1edd23be9d4f7af856705fc8b5f8f6ab1981ae`** | Main Kotlin compilation exposed unresolved `clickable` in `LearningScreens.kt:283`; after that import fix, `:app:compileDebugUnitTestKotlin` failed on generic `assertThrows` calls in `SkillProgressTest.kt:84,92`. A later commit fixes both issues; the next run moved on to lint. Emulator tests were skipped. |
| `51269086299` | **Failed on `53e374c8fdb1bf2fed7b8c9c8714e0c4b80f16e0`** | `:app:lintDebug` reported `StringFormatInvalid` for the literal `80%` in `curriculum_mastery_rule` (`strings.xml:294`). The next commit sets `formatted="false"` on the three English no-placeholder strings that contain literal percentages. |
| `51269475155` | **Build/unit/lint passed; API 35 instrumentation failed on `5586064be7f6741acc8a06b31fcd5edaebe07bfb`** | `:app:testDebugUnitTest`, `:app:lintDebug`, and `:app:assembleDebug` completed successfully. All four emulator profiles failed on Compose tests: two tests called `setContent` on `MainActivity` after it had already installed app content, and the learner-journey test expected the equal-groups activity from stage 0 step 3 (that step is the area-grid lesson). The next commit moves isolated visual tests to `createComposeRule()` and explicitly opens equal-groups from the activity library. |
| `51271007744` | **Build/unit/lint passed; API 35 instrumentation failed on `177ae8f9d2f3ad1f40a0cff571af576e0c9523fa`** | All four API 35 profiles completed 19 tests with one failure each: `strategyChoiceCanSwitchBetweenDistributiveAndCompensationModels` could not match the exact split-equation substring. The current working tree compares the equation's semantics before and after switching strategies rather than asserting the hard-coded substring; no rerun has validated that test change yet. |

The latest CI baseline (`177ae8f`) passed JVM unit tests, lint, and the debug APK build; the current follow-up instrumented-test assertion change has not yet been compiled or run. Instrumented tests have not passed on this branch, and no successful end-to-end emulator run is claimed. Static source checks do not establish a successful Android build.

## Earlier CI failure (not a validation of the latest edits)

GitHub Actions run `51263084214` on the earlier PR #11 commit `55830700870e3c0687e0137979d36c5204b5d076` failed at `:app:compileDebugKotlin`; emulator tests were skipped. Check run `158349590488` reported unbraced Persian string interpolations in `ActivityCatalog.kt` and a non-exhaustive `when` missing `LessonModel.AREA_GRID`. Those fixes are included in the current branch; `:app:assembleDebug` passed on `5586064` in run `51269475155`.

## Static checks that passed on the current working tree

- `git diff --check`: passed; no whitespace errors.
- Python XML parsing: English and Persian resource files both parse and have no duplicate string names.
- Resource consistency: both locales contain 362 identical keys with matching format-placeholder multisets; all 308 literal `R.string` references in `app/src/main` resolve.
- Kotlin interpolation scan: no unbraced ASCII interpolation variable is immediately followed by a Unicode letter (the prior Persian suffix issue pattern).
- Markdown link scan: 25 README/document files checked; no broken local link targets.

These checks do not compile Android resources, Kotlin, Compose, or tests.

## Current test coverage and execution status

- `app/src/test/java/com/zarbiqo/app/domain/CurriculumAndActivityTest.kt`: asserts the curriculum/activity catalog counts, bilingual prompt/hint/solution presence, exact products for requested examples and their appearance in activity challenge banks.
- `app/src/test/java/com/zarbiqo/app/domain/FactProgressTest.kt`: verifies hinted correct responses do not establish independent spaced evidence.
- `app/src/test/java/com/zarbiqo/app/domain/PracticeReadinessTest.kt`: checks the optional timer requires at least ten fact attempts, 80% accuracy, and mastery of all four foundation skills.
- `app/src/androidTest/java/com/zarbiqo/app/presentation/ui/ActivityModelUiTest.kt`: checks strategy switching and that the hundreds-per-group label and total render. The previous version incorrectly called `setContent` on the already-populated `MainActivity`; these tests now use the Compose test host.
- `app/src/androidTest/java/com/zarbiqo/app/presentation/ui/LearnerJourneyUiTest.kt`: updates the timer-lock expectation and follows the learning-path/activity-library route to the equal-groups activity rather than assuming the fourth lesson opens it.

The JVM unit suite passed in CI run `51271007744`. All four API 35 profiles completed 19 instrumented tests with one failure each: the strategy-choice UI test could not match a hard-coded substring in the rendered equation. The current semantic before/after assertion has not yet run in CI.

## Open checks

1. Push the current semantic equation assertion and obtain a new CI run; resolve any further instrumentation failures.
2. Inspect logs and screenshots for the exact fixed commit; do not reuse the earlier failed runs as proof of a fix.
3. Review English/Persian on an emulator, including RTL, large text, compact/wide layouts, accessibility services, and API 21/device compatibility.
4. Complete the article comparison described in [GAMMA_SOURCE_TRACEABILITY.md](GAMMA_SOURCE_TRACEABILITY.md); source retrieval alone is not alignment evidence.
5. Revisit remaining product risks and platform limits in [KNOWN_LIMITATIONS.md](KNOWN_LIMITATIONS.md).
