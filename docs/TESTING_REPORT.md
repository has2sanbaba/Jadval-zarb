# Verification report — visual-learning work and Android CI repair

**Updated:** 2026-12-20 (UTC)<br>
**Active branch:** `arena/f8521c80-jadval-zarb`<br>
**Base:** `c5457d9f7f2f000490a5488153e6d5bb651a4953`<br>
**Code commit:** `bb5f731f2d5344d3d1a98e1f5bec890051ab8353`<br>
**PR head tested by run `52080538355`:** `b6bda6f3f1eb634f0f7544683f4f1b72e4b44ef1`<br>
**Pull request:** [#16](https://github.com/has2sanbaba/Jadval-zarb/pull/16) is open for review.

## Failed action and successful repair

The earlier GitHub Actions run [`52071518389`](https://github.com/has2sanbaba/Jadval-zarb/actions/runs/52071518389) on head `3469f0763c9f3979eef1015a4d4f3ff133d4473e` passed debug build, lint, and JVM tests, but all four API 35 emulator jobs failed before instrumentation tests ran. `:app:compileDebugAndroidTestKotlin` could not resolve `androidx.compose.ui.test.assertDoesNotExist` imported by `HomeReviewUiTest.kt`.

The import was removed; the assertion call remains, matching the existing Compose UI tests. The first follow-up CI run [`52079343912`](https://github.com/has2sanbaba/Jadval-zarb/actions/runs/52079343912) on code commit `bb5f731` passed. Subsequent PR-head run [`52080538355`](https://github.com/has2sanbaba/Jadval-zarb/actions/runs/52080538355) on `b6bda6f` also passed:

- `Build, lint, and unit tests` — passed.
- Emulator UI, persistence, and screenshots — passed on all four API 35 profiles: `small_phone`, `pixel_2`, `pixel_2_xl`, and `pixel_tablet`.
- Android test compilation and instrumentation tests completed successfully; screenshot capture steps and evidence artifact uploads also succeeded.

## Local environment and static checks

`java`, `javac`, `sdkmanager`, and `adb` are absent from `PATH`; `JAVA_HOME`, `ANDROID_HOME`, and `ANDROID_SDK_ROOT` are unset. Attempting `./gradlew :app:compileDebugAndroidTestKotlin --no-daemon --console=plain` stopped immediately because Java is unavailable locally. CI provides the build/test result above.

| Check | Result | Evidence boundary |
| --- | --- | --- |
| `git diff --check` | **Passed** | Formatting only. |
| Changed-file whitespace/conflict scan | **Passed: 30 changed files** | No trailing whitespace or conflict markers. |
| EN/FA XML parse, resource key and format-placeholder parity | **Passed: 378 resources per locale** | Does not establish translation quality or visual rendering. |
| `R.string` resolution | **Passed: 324 distinct keys** | Static source scan. |
| Kotlin syntax parse | **Passed: 47 app source/test files** | tree-sitter grammar only; CI compilation is the semantic check. |
| Local Markdown link targets | **Passed: 66 links across 23 docs containing local links** | Local path targets only; external URLs and anchor destinations were not fetched/resolved. |
| Screenshot/accessibility-service/manual device review | **Not performed** | CI captured emulator evidence; images have not been inspected manually, and TalkBack/switch/large-font review remains open. |

## Test coverage in the change

- `CurriculumAndActivityTest.kt`: bilingual lesson fields, model-to-activity mapping, catalogue reachability, and multiplication-method coverage.
- `ActivityModelUiTest.kt`: all lesson/activity routes, answer masking and reveal, partial-product accessibility, and the ×9 lesson example.
- `HomeReviewUiTest.kt`: due-skill route, persistent Home preview for a returning learner, and compact-width statistics.
- `LearnerJourneyUiTest.kt`: fresh-learner Home preview and lesson/activity journey coverage.
- `LocalizedAppScreenshotTest.kt`: localized Home accessibility description and lesson-model title in English and Persian, in addition to emulator screenshot captures.

## Remaining review limits

1. Manually inspect the captured English/Persian images on compact phone, phone, large phone, and tablet for clipping, equation direction, numeral format, model density, answer/reveal/feedback, persistent Home preview, responsive statistics, and due-review routing.
2. Review focus order, semantics, target size, TalkBack, switch access, large fonts, contrast, RTL shaping, keyboard/d-pad, and API 21/device behavior.
3. Keep educational efficacy, mastery thresholds, and classroom outcomes explicitly unvalidated absent a separate study.

See [`DESIGN_SPEC.md`](DESIGN_SPEC.md), [`VISUAL_LEARNING_AUDIT.md`](VISUAL_LEARNING_AUDIT.md), and [`KNOWN_LIMITATIONS.md`](KNOWN_LIMITATIONS.md) for requirements and residual risks.
