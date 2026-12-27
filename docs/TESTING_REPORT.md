# Verification report — active visual-learning redesign

**Updated:** 2026-12-20 (UTC)<br>
**Branch:** `arena/caedb280-jadval-zarb` (active; edits are local and uncommitted)<br>
**Base / current `HEAD`:** `c5457d9f7f2f000490a5488153e6d5bb651a4953`<br>
**Result:** source-level checks are possible, but no Android build, lint, JVM test, Compose test, emulator run, screenshot review, or device/accessibility review has been performed for this diff.

## Current environment and commands

`java`, `javac`, `sdkmanager`, and `adb` are absent from `PATH`; `JAVA_HOME`, `ANDROID_HOME`, and `ANDROID_SDK_ROOT` are unset. Gradle tasks therefore cannot be run in this workspace. Do not treat authored tests or a historical green run as a current pass.

| Check | Current result | Evidence boundary |
| --- | --- | --- |
| `git diff --check` | **Passed on the final source/docs snapshot** | Whitespace/conflict-marker formatting check only; it does not compile code. |
| English/Persian XML parse, resource-name parity, format-placeholder parity | **Passed by local Python static check** | Does not compile Android resources or validate the displayed copy. |
| `R.string` reference resolution | **Passed by local source scan** | Confirms referenced resource names exist; does not compile Kotlin. |
| Kotlin syntax parse | **Passed for 9 changed source/test files using tree-sitter-kotlin** | Grammar parsing only; it cannot resolve types/imports, run Compose, or replace Kotlin/Android compilation. |
| Local Markdown link targets | **Passed by local scan** | Checks repository-relative targets; does not validate external URLs. |
| `:app:assembleDebug` | **Not run** | No local Java/JDK or Android SDK. |
| `:app:testDebugUnitTest` | **Not run** | No local Java/JDK. |
| `:app:lintDebug` | **Not run** | No local Java/JDK/Android SDK. |
| `:app:connectedDebugAndroidTest` | **Not run** | No local Java/JDK/SDK/`adb`/emulator. |
| Screenshot, TalkBack, switch access, large font, RTL/LTR device review | **Not performed** | No new image is claimed to have been captured or visually inspected. |

The static-check rows above describe source validation only. Exact command outcomes should be recorded here if a configured Android environment becomes available.

## Test source authored (execution pending)

- `app/src/test/java/com/zarbiqo/app/domain/CurriculumAndActivityTest.kt`: bilingual lesson fields, exact lesson-model-to-activity mapping, catalog reachability, and existing checked multiplication-method coverage.
- `app/src/androidTest/java/com/zarbiqo/app/presentation/ui/ActivityModelUiTest.kt`: iterates all 24 lessons and 26 activities; checks the direct hundreds result is hidden until a response, solution appears afterward, a partial-product reveal is independent and its accessibility label changes to expose the product, and the ×9 lesson preview uses its own multiplier.
- `app/src/androidTest/java/com/zarbiqo/app/presentation/ui/HomeReviewUiTest.kt`: checks the Home primary action calls the due-skill review route when an unlocked skill is due and compact-width statistics use the wrapped layout.
- `app/src/androidTest/java/com/zarbiqo/app/presentation/ui/LearnerJourneyUiTest.kt`: checks a fresh learner sees the Home model preview.

Test source being present is not a passing result. No test report for these files exists yet.

## Historical CI evidence — not a pass for this diff

- A successful historical GitHub Actions run was observed for `main` at baseline SHA `c5457d9f7f2f000490a5488153e6d5bb651a4953` (run `51465948747`). It predates the visual redesign edits and does not validate them. GitHub returned a creation timestamp later than the authoritative session date; do not use that timestamp as a reliable chronology.
- Earlier documentation records run `51365794561` on old head `bf686a9` and a different Arena branch/PR. That historical result likewise is not evidence for this working tree.
- The earlier `zarbiqo-release-test-evidence` artifact download attempt from run `51727901122` ended with `EOF`; its screenshots were not received or visually reviewed.
- Historical CI/development debugging details remain in [`testing.md`](testing.md) and [`EDUCATIONAL_AUDIT.md`](EDUCATIONAL_AUDIT.md); those reports are snapshots of earlier code, not current validation.

## Acceptance gate still open

1. In a JDK 17 + Android SDK/API 35 environment, run `./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:connectedDebugAndroidTest`; record each task's actual status and run URL if hosted.
2. Capture the current working-tree code on compact phone, phone, large phone, and tablet profiles in English and Persian. Inspect text clipping, equation direction, digits, model density, answer/reveal/feedback states, and compact Home metrics.
3. Review focus order, merged/unmerged semantics, target size, TalkBack, switch access, large fonts, contrast, keyboard/d-pad, RTL shaping and at least one API 21 device/profile where available.
4. Keep educational efficacy, appropriate mastery thresholds, and classroom outcomes explicitly unvalidated unless separately studied.

See [`DESIGN_SPEC.md`](DESIGN_SPEC.md), [`VISUAL_LEARNING_AUDIT.md`](VISUAL_LEARNING_AUDIT.md), and [`KNOWN_LIMITATIONS.md`](KNOWN_LIMITATIONS.md) for the requirements and residual risks.