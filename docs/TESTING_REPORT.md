# Current branch — verification report

**Date:** 2026-12-20 (UTC)<br>
**Branch:** `arena/ff374180-jadval-zarb` (active)<br>
**Base:** `7ae8f9540bb6ac999f0c9c872467ce362fd2f8d9`<br>
**Status:** GitHub CI on `867e5f4` passed JVM unit tests, lint, and debug APK assembly, but failed while compiling instrumented tests because `assertTextContains` was still needed by the hundreds-place UI test. The current working tree restores that import. The strategy-equation semantics assertion has not yet reached runtime. Local Gradle is blocked because Java is not installed.

## Gradle / Android checks

| Check | Local result | Latest hosted evidence |
| --- | --- | --- |
| `./gradlew :app:compileDebugKotlin` | **Not run locally** | `java -version` reports `java: command not found`; main Kotlin compilation succeeded in CI run `51362581645` on `867e5f4`. |
| `./gradlew :app:testDebugUnitTest` | **Not run locally** | The JVM unit suite passed in CI run `51362581645` on `867e5f4`. |
| `./gradlew :app:lintDebug` | **Not run locally** | Lint passed in CI run `51362581645` on `867e5f4`. |
| `./gradlew :app:connectedDebugAndroidTest` | **Not run locally** | CI run `51362581645` failed at `:app:compileDebugAndroidTestKotlin` in all four profiles because `ActivityModelUiTest.kt` still uses `assertTextContains` for the hundreds label after that import was removed. The current working tree restores the import; its strategy-equation semantics assertion has not reached runtime. |

Recent CI history:

| GitHub Actions PR run | Result | Evidence |
| --- | --- | --- |
| `51267985015` | **Failed on `05d55cd8a6707917807dfc9f163f433b4887b8fc`** | `:app:mergeDebugResources` failed while flattening `activity_spaced_review_tip` in `values/strings.xml` with an invalid-escape error. A later commit removes the possessive apostrophe; the next CI run passed resource compilation. |
| `51268468952` | **Failed on `0d1edd23be9d4f7af856705fc8b5f8f6ab1981ae`** | Main Kotlin compilation exposed unresolved `clickable` in `LearningScreens.kt:283`; after that import fix, `:app:compileDebugUnitTestKotlin` failed on generic `assertThrows` calls in `SkillProgressTest.kt:84,92`. A later commit fixes both issues; the next run moved on to lint. Emulator tests were skipped. |
| `51269086299` | **Failed on `53e374c8fdb1bf2fed7b8c9c8714e0c4b80f16e0`** | `:app:lintDebug` reported `StringFormatInvalid` for the literal `80%` in `curriculum_mastery_rule` (`strings.xml:294`). The next commit sets `formatted="false"` on the three English no-placeholder strings that contain literal percentages. |
| `51269475155` | **Build/unit/lint passed; API 35 instrumentation failed on `5586064be7f6741acc8a06b31fcd5edaebe07bfb`** | `:app:testDebugUnitTest`, `:app:lintDebug`, and `:app:assembleDebug` completed successfully. All four emulator profiles failed on Compose tests: two tests called `setContent` on `MainActivity` after it had already installed app content, and the learner-journey test expected the equal-groups activity from stage 0 step 3 (that step is the area-grid lesson). The next commit moves isolated visual tests to `createComposeRule()` and explicitly opens equal-groups from the activity library. |
| `51271007744` | **Build/unit/lint passed; API 35 instrumentation failed on `177ae8f9d2f3ad1f40a0cff571af576e0c9523fa`** | All four API 35 profiles completed 19 tests with one failure each: `strategyChoiceCanSwitchBetweenDistributiveAndCompensationModels` could not match the exact split-equation substring. The next commit compares rendered semantics before and after switching strategies. |
| `51362581645` | **Build/unit/lint passed; instrumented-test compilation failed on `867e5f42ae7a62e21ad4e4fa3352208ceeab678c`** | All four API 35 jobs failed at `:app:compileDebugAndroidTestKotlin`: the import for `assertTextContains` had been removed although the hundreds-place UI assertion still uses it. The current working tree restores the import; no new run has validated it. |

The latest CI run (`867e5f4`) passed JVM unit tests, lint, and debug APK assembly, but its instrumented-test compilation failed on a missing `assertTextContains` import that is restored in the current working tree. The semantic equation assertion has not yet been executed. Instrumented tests have not passed on this branch, and no successful end-to-end emulator run is claimed. Static source checks do not establish a successful Android build.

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

The JVM unit suite passed in CI run `51362581645`. In the prior run (`51271007744`), all four API 35 profiles completed 19 instrumented tests with one strategy-choice text-matcher failure each. The latest run failed earlier, at instrumented-test compilation, due to the missing `assertTextContains` import; the current restored-import and semantic before/after assertion have not yet been verified.

## Open checks

1. Push the restored `assertTextContains` import and obtain a new CI run; then check whether the semantic equation assertion passes.
2. Inspect logs and screenshots for the exact fixed commit; do not reuse the earlier failed runs as proof of a fix.
3. Review English/Persian on an emulator, including RTL, large text, compact/wide layouts, accessibility services, and API 21/device compatibility.
4. Complete the article comparison described in [GAMMA_SOURCE_TRACEABILITY.md](GAMMA_SOURCE_TRACEABILITY.md); source retrieval alone is not alignment evidence.
5. Revisit remaining product risks and platform limits in [KNOWN_LIMITATIONS.md](KNOWN_LIMITATIONS.md).
