# Current branch — verification report

**Date:** 2026-12-20 (UTC)<br>
**Branch:** `arena/ff374180-jadval-zarb` (active)<br>
**Base / current HEAD before working-tree edits:** `7ae8f9540bb6ac999f0c9c872467ce362fd2f8d9`<br>
**Status:** this working tree has source, test, and documentation edits, but the current edits have not been compiled or executed. The workspace has no Java runtime; no post-edit CI result is available yet.

## Gradle / Android checks

| Check | Current working-tree result | Evidence |
| --- | --- | --- |
| `./gradlew :app:compileDebugKotlin` | **Blocked before Gradle** | `java -version` reports `java: command not found`; earlier wrapper attempts stopped because `JAVA_HOME` was unset and no Java executable was on `PATH`. |
| `./gradlew :app:testDebugUnitTest` | **Not run on current edits** | Requires a JDK; the JVM unit tests added/modified here remain unexecuted. |
| `./gradlew :app:lintDebug` | **Not run on current edits** | Requires Gradle/JDK and Android SDK. |
| `./gradlew :app:connectedDebugAndroidTest` | **Not run on current edits** | Requires the Android SDK and an attached emulator/device. |

No compile, unit-test, lint, persistence-runtime, or instrumented-test pass is claimed. The current working tree has not been validated by GitHub Actions. Do not infer success from static checks.

### Earlier CI failure (not a validation of these edits)

GitHub Actions run `51263084214` on the earlier PR #11 commit `55830700870e3c0687e0137979d36c5204b5d076` failed at `:app:compileDebugKotlin`; emulator tests were skipped. Check run `158349590488` reported unbraced Persian string interpolations in `ActivityCatalog.kt` and a non-exhaustive `when` missing `LessonModel.AREA_GRID`. The current working tree contains intended fixes for those findings and adds `AREA_GRID` handling, but only a CI/build on the current commit can verify them.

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

Existing curriculum, skill-progress, persistence, and learner-journey tests are also present in the repository, but no test suite was run against this working tree.

## Open checks

1. Obtain JDK 17 and Android SDK 36, then run compile, unit tests, lint, and connected Android tests. Fix any failures and rerun to green.
2. Run the same checks in CI on the exact commit containing the current edits; inspect logs/artifacts rather than extrapolating from the earlier failed run.
3. Review screenshots and interaction on an emulator in English and Persian, including RTL, large text, compact/wide layouts, accessibility services, and API 21/device compatibility.
4. Complete the article comparison described in [GAMMA_SOURCE_TRACEABILITY.md](GAMMA_SOURCE_TRACEABILITY.md); source retrieval alone is not alignment evidence.
5. Revisit remaining product risks and platform limits in [KNOWN_LIMITATIONS.md](KNOWN_LIMITATIONS.md).
