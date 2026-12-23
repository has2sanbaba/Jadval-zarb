# Current branch — verification report

**Date:** 2026-12-20 (UTC)<br>
**Branch:** `arena/ff374180-jadval-zarb` (active)<br>
**Base:** `7ae8f9540bb6ac999f0c9c872467ce362fd2f8d9`<br>
**Status:** the resource-copy and Kotlin test-compilation fixes advanced CI to `:app:lintDebug`, where lint failed on unescaped literal percent signs in English strings. The current working tree marks those no-format strings `formatted="false"`; that change has not been rebuilt. Local Gradle is blocked because Java is not installed.

## Gradle / Android checks

| Check | Current working-tree result | Evidence |
| --- | --- | --- |
| `./gradlew :app:compileDebugKotlin` | **Not run locally** | `java -version` reports `java: command not found`; earlier wrapper attempts stopped because `JAVA_HOME` was unset and no Java executable was on `PATH`. |
| `./gradlew :app:testDebugUnitTest` | **Not run locally** | Requires a JDK; the JVM unit tests added/modified here remain unexecuted locally. |
| `./gradlew :app:lintDebug` | **Not run locally** | Requires Gradle/JDK and Android SDK. |
| `./gradlew :app:connectedDebugAndroidTest` | **Not run locally** | Requires the Android SDK and an attached emulator/device. |
| GitHub Actions PR run `51267985015` | **Failed on commit `05d55cd8a6707917807dfc9f163f433b4887b8fc`** | `:app:mergeDebugResources` failed while flattening `activity_spaced_review_tip` in `values/strings.xml` with an invalid-escape error. A later commit removes the possessive apostrophe; the next CI run passed resource compilation. |
| GitHub Actions PR run `51268468952` | **Failed on commit `0d1edd23be9d4f7af856705fc8b5f8f6ab1981ae`** | Main Kotlin compilation exposed unresolved `clickable` in `LearningScreens.kt:283`; after that import fix, `:app:compileDebugUnitTestKotlin` failed on generic `assertThrows` calls in `SkillProgressTest.kt:84,92`. A later commit fixes both issues; the next run moved on to lint. Emulator tests were skipped. |
| GitHub Actions PR run `51269086299` | **Failed on commit `53e374c8fdb1bf2fed7b8c9c8714e0c4b80f16e0`** | `:app:lintDebug` reported `StringFormatInvalid` for the literal `80%` in `curriculum_mastery_rule` (`strings.xml:294`). The current working tree sets `formatted="false"` on the three English no-placeholder strings that contain literal percentages; this fix has not been rerun. Emulator tests were skipped. |

No compile, unit-test, lint, persistence-runtime, or instrumented-test pass is claimed for the current branch. Static source checks do not establish a successful Android build.

## Earlier CI failure (not a validation of the latest edits)

GitHub Actions run `51263084214` on the earlier PR #11 commit `55830700870e3c0687e0137979d36c5204b5d076` failed at `:app:compileDebugKotlin`; emulator tests were skipped. Check run `158349590488` reported unbraced Persian string interpolations in `ActivityCatalog.kt` and a non-exhaustive `when` missing `LessonModel.AREA_GRID`. The current branch contains intended fixes for those findings, but they have not yet received a successful build result.

## Static checks that passed on the current working tree

- `git diff --check`: passed; no whitespace errors.
- Python XML parsing: English and Persian resource files both parse and have no duplicate string names.
- Resource consistency: both locales contain 362 identical keys with matching format-placeholder multisets; all 308 literal `R.string` references in `app/src/main` resolve.
- Kotlin interpolation scan: no unbraced ASCII interpolation variable is immediately followed by a Unicode letter (the prior Persian suffix issue pattern).
- Markdown link scan: 25 README/document files checked; no broken local link targets.

These checks do not compile Android resources, Kotlin, Compose, or tests.

## Current test coverage added or changed (not executed)

- `app/src/test/java/com/zarbiqo/app/domain/CurriculumAndActivityTest.kt`: asserts the curriculum/activity catalog counts, bilingual prompt/hint/solution presence, exact products for requested examples and their appearance in activity challenge banks.
- `app/src/test/java/com/zarbiqo/app/domain/FactProgressTest.kt`: verifies hinted correct responses do not establish independent spaced evidence.
- `app/src/test/java/com/zarbiqo/app/domain/PracticeReadinessTest.kt`: checks the optional timer requires at least ten fact attempts, 80% accuracy, and mastery of all four foundation skills.
- `app/src/androidTest/java/com/zarbiqo/app/presentation/ui/LearnerJourneyUiTest.kt`: updates the timer-lock expectation and adds Compose coverage for switching the strategy-choice visualization and rendering the hundreds-place explanation.

Existing curriculum, skill-progress, persistence, and learner-journey tests are also present in the repository, but no test suite has passed against these changes.

## Open checks

1. Push the `formatted="false"` resource updates and obtain a new CI run; resolve any further lint, test, build, or instrumentation failures.
2. Inspect logs and screenshots for the exact fixed commit; do not reuse the earlier failed runs as proof of a fix.
3. Review English/Persian on an emulator, including RTL, large text, compact/wide layouts, accessibility services, and API 21/device compatibility.
4. Complete the article comparison described in [GAMMA_SOURCE_TRACEABILITY.md](GAMMA_SOURCE_TRACEABILITY.md); source retrieval alone is not alignment evidence.
5. Revisit remaining product risks and platform limits in [KNOWN_LIMITATIONS.md](KNOWN_LIMITATIONS.md).
