# Known limitations and verification gaps

**Branch:** `arena/ff374180-jadval-zarb` (active)<br>
**Base:** `7ae8f9540bb6ac999f0c9c872467ce362fd2f8d9`<br>
**Status:** the latest hosted run passed JVM unit tests, lint, and debug APK assembly but failed instrumented UI tests. The current follow-up UI-test corrections are not yet verified; see [TESTING_REPORT.md](TESTING_REPORT.md).

## Build and runtime evidence

- The workspace has no `java` executable; local Gradle cannot reach the build. Android SDK/`adb`/emulator checks are also unavailable here.
- GitHub CI run `51263084214` on the earlier PR #11 head failed at `:app:compileDebugKotlin` before the Kotlin fixes in this working tree; its annotations identified string interpolation and an exhaustive-`when` issue in `ActivityCatalog.kt`. PR CI run `51267985015` on commit `05d55cd` failed at `:app:mergeDebugResources` while flattening the new `activity_spaced_review_tip` string because of an invalid escape; a following commit removed its possessive apostrophe, and the next run passed resource compilation. PR CI run `51268468952` on commit `0d1edd2` exposed an unresolved `clickable` reference in `LearningScreens.kt:283`; after adding that import, the same run failed at `:app:compileDebugUnitTestKotlin` because `SkillProgressTest.kt` passed a type argument to JUnit's `assertThrows` instead of its exception-class argument. PR CI run `51269086299` on commit `53e374c` reached `:app:lintDebug` and failed on a literal `80%` in `curriculum_mastery_rule`. Commit `5586064` marked the three English no-placeholder percentage strings `formatted="false"`; CI run `51269475155` then passed JVM unit tests, lint, and debug APK assembly. Its four API 35 emulator jobs failed because isolated composable tests tried to replace `MainActivity`'s existing content, and the learner journey selected the wrong lesson/activity pairing. The current working tree switches the isolated tests to `createComposeRule()` and navigates to equal-groups explicitly, but those corrections still need a CI run.
- CI passed JVM unit tests, resource compilation, lint, and debug APK assembly on `5586064`. The current Compose-test source corrections are not yet verified, and no full instrumented run has passed. Static source inspection is not a substitute for a successful Gradle run.
- No API 21 device, physical-device, screenshot, TalkBack, switch-access, large-font, contrast, landscape, or foldable review has been completed for the current changes.

## Product and learning-method limitations

- Stage advancement requires every skill in all earlier stages to be mastered. Each skill's mastery requires at least five attempts, 80% accuracy, and three correct unhinted evidence sessions separated by at least four hours. This is a transparent product rule, not a validated instructional threshold, and may be too restrictive for some learners.
- The optional timer requires both at least ten aggregate fact attempts at 80% accuracy and mastery of the four foundation-stage skills. Its eligibility copy and tests were changed in the current working tree, but the behavior is unverified until CI or a device run passes.
- Fact and skill review intervals are local policy rules. They are not adaptive, do not send notifications, and are not claimed to be optimal for any learner.
- The retrieved Gamma article has not yet been compared method by method against the curriculum. See [GAMMA_SOURCE_TRACEABILITY.md](GAMMA_SOURCE_TRACEABILITY.md); no alignment or attribution claim is made.
- The line-intersection experience is optional and limited to two-digit operands. It presents grouped arithmetic and carries rather than a full literal line drawing; it is not positioned as a general shortcut.

## Compatibility and data boundaries

- `minSdk = 21` is a declared compatibility target, not evidence of a successful runtime test on Android 5.0/API 21 or every device/ABI.
- Legacy fact-table history remains bounded to factors through 20. Larger-number activities record skill progress without creating unsupported multi-digit fact keys.
- New skill history is additive to existing local fact history. The code and tests are intended to preserve existing records, but current-working-tree persistence behavior has not been re-run on Android.
- English/Persian resource parity and RTL/LTR presentation need both static checks and runtime review. Matching string keys do not guarantee natural Persian phrasing, correct shaping, appropriate screen-reader order, or unclipped layouts.

## Next verification steps

1. Re-run the connected Android tests on the exact commit containing the current UI-test corrections; the latest JVM/unit/lint/debug-build baseline passed on `5586064`.
2. Review CI logs and screenshots for that exact commit; do not reuse the earlier failed run as proof of a fix.
3. Manually review English/Persian at compact and wide sizes, screen readers, large text, API 21, and a physical device.
4. Re-fetch or provide the Gamma article body and complete the comparison table before making a provenance/alignment statement.
5. Reassess the strict mastery gate with learners/accessibility review before claiming that it is appropriate for broad classroom use.
