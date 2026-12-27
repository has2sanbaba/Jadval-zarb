# Known limitations and verification gaps

**Updated:** 2026-12-20 (UTC)<br>
**Active branch:** `arena/f8521c80-jadval-zarb` (current edits are local and uncommitted)<br>
**Base / `HEAD`:** `c5457d9f7f2f000490a5488153e6d5bb651a4953`<br>
**Current evidence:** the current worktree passed static whitespace/conflict, XML/EN-FA parity, `R.string`, Kotlin grammar, and Markdown-link checks. Run `52071518389` passed debug build, lint and JVM tests on the earlier head, but failed compiling Android tests due to an invalid Compose assertion import. The import is removed in this worktree; the fix has not been compiled or rerun. No current screenshot, accessibility-service, or manual device review has been completed. See [`TESTING_REPORT.md`](TESTING_REPORT.md).

## Current visual-learning changes

- The 24 lesson and 26 activity source routes now use the model renderer and localized copy; those routes are covered by authored catalog-iteration UI tests, but tests have not run.
- The activity's direct answer fields are masked before a choice in answer-based models. A child can still infer an answer from the visible mathematics; this is guided learning, not a controlled or validated assessment.
- Group builders, repeated jumps, and successive doubling deliberately show the result of the learner's current construction. They are exploratory models, not hidden-answer exam items.
- Several place-value visuals remain symbolic text/equations rather than manipulable base-ten blocks. Arrays use unit cells; the area box represents place-value products and is not drawn to scale.
- The ×9 finger/digit patterns are limited to a 1–9 multiplier. Line-intersection is optional and limited to two-digit factors; it depicts grouped diagonal arithmetic/carries, not literal line geometry or a general shortcut.
- Home's responsive behavior and merged accessibility description are source-level decisions only. No new screenshot has been visually inspected; TalkBack, switch access, large text, contrast, RTL shaping, focus order, compact/wide layout, landscape, foldable, split-screen, API 21, and physical-device behavior remain unverified.
- Bilingual XML/source parity cannot establish natural Persian copy, child comprehension, correct shaping, screen-reader order, or absence of runtime clipping.

## Environment and evidence limits

- `java`, `javac`, `sdkmanager`, and `adb` are absent from `PATH`; `JAVA_HOME`, `ANDROID_HOME`, and `ANDROID_SDK_ROOT` are unset. The current worktree has not been built or tested locally.
- GitHub Actions run `52071518389` on previous head `3469f0763c9f3979eef1015a4d4f3ff133d4473e` passed build/lint/JVM tests but all four API 35 emulator jobs failed at `:app:compileDebugAndroidTestKotlin` because of the unresolved `androidx.compose.ui.test.assertDoesNotExist` import in `HomeReviewUiTest.kt`. The current branch removes the import; there is no rerun yet.
- GitHub's successful run `51465948747` is attached to baseline `c5457d9…` and predates the visual redesign. Its returned timestamp is anomalous relative to the authoritative session date. It does not validate this worktree.
- Run `51365794561` on `bf686a9` belongs to an earlier branch snapshot and is historical only. Report `52071518389` only with its exact failure boundary; it is not a pass for the current worktree.
- The attempted download of the older `zarbiqo-release-test-evidence` artifact from run `51727901122` ended with `EOF`; the images were not available for inspection.

## Product, math, and learning-method limits

- Stage advancement requires all earlier-stage skills to be mastered. Per-skill mastery requires at least five attempts, 80% accuracy, and three correct unhinted evidence sessions separated by at least four hours. This is an explicit product rule, not a validated instructional threshold; it may be too restrictive for some learners.
- Optional timed practice requires at least ten fact answers, 80% accuracy, and mastery of all four foundation skills. Speed is not used as mastery evidence. These thresholds are policy, not evidence of learning efficacy.
- Fact/skill review intervals are transparent local rules, not adaptive scheduling or a scientifically optimal recommendation; notifications and remote scheduling are not used.
- The method-level Gamma comparison is recorded in [`GAMMA_SOURCE_TRACEABILITY.md`](GAMMA_SOURCE_TRACEABILITY.md). It establishes topic correspondences and differences only, not provenance, endorsement, verbatim reuse, translation fidelity, or instructional validity.
- No classroom or controlled learning study has evaluated the curriculum, model sequence, review timing, or mastery gate.

## Compatibility, persistence, and release boundaries

- `minSdk = 21` is a declared compatibility target, not proof of runtime behavior on Android 5/API 21, every device, or every ABI.
- Existing fact-table history remains bounded to factors through 20. Larger-number activities record skill progress without creating unsupported multi-digit fact keys.
- New skill history is additive to local fact history. The visual redesign does not change the persistence schema or deliberately reset learner data, but migration behavior still needs regression testing in the current build.
- The active task did not request a PR, merge, push, or release. Do not infer that earlier branch/PR status still applies; inspect the current branch and review state again before integration. Do not run release/publication workflows for this visual change.
- Build metadata reports `versionName = 1.0.2`, while About strings in both locales still display `1.0.1`. This appears to preserve the published stable-version label while `1.0.2` is the source candidate; it was left unchanged and should be clarified before any release.

## Next verification steps

1. Run `./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:connectedDebugAndroidTest` from a configured JDK 17 + Android SDK/API 35 environment.
2. Capture current code in English LTR and Persian RTL on compact and wide profiles; inspect model values, masking/reveal, equation direction, clipping, number formatting, Home statistics and due-review routing.
3. Complete manual TalkBack/switch-access, large-font, contrast, keyboard/focus, orientation, API 21, and device review; record actual devices and results.
4. Consider richer but bounded place-value manipulatives only if they improve comprehension without obscuring place labels or making visuals dense.
5. Reassess mastery/review policy with learner/accessibility feedback before claiming broad suitability or educational efficacy.