# Known limitations and verification gaps

**Branch:** `arena/ff374180-jadval-zarb` (PR #12 open, ready for review)<br>
**Base:** `7ae8f9540bb6ac999f0c9c872467ce362fd2f8d9`<br>
**Status:** CI run `51365794561` on `bf686a9` passed unit tests, lint, debug assembly, and all four API 35 instrumented-test profiles. Manual RTL/accessibility/API 21 review remains outstanding. The method-level Gamma comparison is complete, but it does not establish attribution, endorsement, or learning validation; see [GAMMA_SOURCE_TRACEABILITY.md](GAMMA_SOURCE_TRACEABILITY.md) and [TESTING_REPORT.md](TESTING_REPORT.md).

## Build and runtime evidence

- The workspace has no `java` executable; local Gradle cannot reach the build. Android SDK/`adb`/emulator checks are also unavailable here.
- GitHub CI run `51263084214` on the earlier PR #11 head found Kotlin interpolation and exhaustive-`when` errors, both fixed in this branch. Subsequent runs exposed an invalid resource escape (`51267985015`), a missing Compose `clickable` import and invalid JUnit `assertThrows` calls (`51268468952`), and literal percent formatting (`51269086299`); these were corrected. Runs `51269475155` and `51271007744` surfaced UI-test fixture and strategy-text assertion problems. Run `51362581645` passed unit tests/lint/build but caught a missing `assertTextContains` import in the instrumented tests. The import was restored in `d630773`; run `51363911800` passed on that code/test head, and follow-up CI run `51365794561` on documentation-updated head `bf686a9` also passed all five jobs.
- CI run `51365794561` passed JVM unit tests, resource compilation, lint, debug APK assembly, and the full connected test suite on `bf686a9`. Emulator coverage is limited to API 35 profiles; static source inspection is not a substitute for API 21, physical-device, accessibility, or manual localization review.
- No API 21 device, physical-device, screenshot, TalkBack, switch-access, large-font, contrast, landscape, or foldable review has been completed for the current changes.

## Product and learning-method limitations

- Stage advancement requires every skill in all earlier stages to be mastered. Each skill's mastery requires at least five attempts, 80% accuracy, and three correct unhinted evidence sessions separated by at least four hours. This is a transparent product rule, not a validated instructional threshold, and may be too restrictive for some learners.
- The optional timer requires at least ten fact answers at 80% accuracy and mastery of all four foundation skills; speed is not used as mastery evidence. Unit and learner-journey checks for this gate passed in CI on `bf686a9`. The thresholds remain product policy, not validated instructional standards.
- Fact and skill review intervals are local policy rules. They are not adaptive, do not send notifications, and are not claimed to be optimal for any learner.
- The method-level Gamma comparison is complete and is recorded in [GAMMA_SOURCE_TRACEABILITY.md](GAMMA_SOURCE_TRACEABILITY.md). It documents topic correspondences and substantive differences but does not establish provenance, endorsement, verbatim reuse, translation fidelity, or instructional validity; no such claim is made.
- The line-intersection experience is optional and limited to two-digit operands. It presents grouped arithmetic and carries rather than a full literal line drawing; it is not positioned as a general shortcut.

## Compatibility and data boundaries

- `minSdk = 21` is a declared compatibility target, not evidence of a successful runtime test on Android 5.0/API 21 or every device/ABI.
- Legacy fact-table history remains bounded to factors through 20. Larger-number activities record skill progress without creating unsupported multi-digit fact keys.
- New skill history is additive to existing local fact history. The repository and settings/progress persistence tests passed in CI on API 35, but no API 21 or physical-device migration review has been completed.
- English/Persian resource parity and RTL/LTR presentation need both static checks and runtime review. Matching string keys do not guarantee natural Persian phrasing, correct shaping, appropriate screen-reader order, or unclipped layouts.

## Next verification steps

1. Review screenshots/reports from passing run `51365794561`; a green test suite does not prove visual quality.
2. Manually review English/Persian at compact and wide sizes, RTL, screen readers, large text, API 21, and a physical device.
3. Keep source-correspondence statements within the method-level findings in [GAMMA_SOURCE_TRACEABILITY.md](GAMMA_SOURCE_TRACEABILITY.md); the comparison does not justify attribution or alignment claims.
4. Reassess the strict mastery gate with learners/accessibility review before claiming that it is appropriate for broad classroom use.
