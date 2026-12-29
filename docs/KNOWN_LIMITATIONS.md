# Known limitations and verification gaps

**Updated:** 2026-12-20 (UTC)<br>
**Active branch:** `arena/11b32575-jadval-zarb` (release-preparation changes; PR pending)<br>
**Base:** `466c30e403ba92a4b33d29188ff98b8c1b37e8c3`<br>
**Current evidence:** visual-learning PR #16 is merged. Its source passed CI run `52080538355` on all four API 35 emulator profiles. Release run `52086217297` passed the release test gate, including API 35 instrumentation, but stopped at release metadata validation (`Tag version and Gradle versionName do not match`) before signing/build/publication. This branch prepares `versionName = 1.0.3` and `versionCode = 4`; no tag or release has been created. Local Gradle is unavailable, and screenshots/manual accessibility review remain outstanding. See [`TESTING_REPORT.md`](TESTING_REPORT.md) and [`RELEASING.md`](RELEASING.md).

## Current visual-learning changes

- The 24 lesson and 26 activity source routes use the shared model renderer and localized copy; CI run `52080538355` passed the catalog-iteration tests. Home's equal-groups preview remains visible to new and returning learners while its recommendation/action still responds to progress.
- The activity's direct answer fields are masked before a choice in answer-based models. A child can still infer an answer from the visible mathematics; this is guided learning, not a controlled or validated assessment.
- Group builders, repeated jumps, and successive doubling deliberately show the result of the learner's current construction. They are exploratory models, not hidden-answer exam items.
- Several place-value visuals remain symbolic text/equations rather than manipulable base-ten blocks. Arrays use unit cells; the area box represents place-value products and is not drawn to scale.
- The ×9 finger/digit patterns are limited to a 1–9 multiplier. Line-intersection is optional and limited to two-digit factors; it depicts grouped diagonal arithmetic/carries, not literal line geometry or a general shortcut.
- Automated UI tests cover Home preview/review routing and compact-stat wrapping, and CI captured new screenshots. The screenshots have not been visually inspected; TalkBack, switch access, large text, contrast, RTL shaping, focus order, landscape, foldable, split-screen, API 21, and physical-device behavior remain unverified.
- Bilingual XML/source parity cannot establish natural Persian copy, child comprehension, correct shaping, screen-reader order, or absence of runtime clipping.

## Environment and evidence limits

- `java`, `javac`, `sdkmanager`, and `adb` are absent from `PATH`; `JAVA_HOME`, `ANDROID_HOME`, and `ANDROID_SDK_ROOT` are unset. The current worktree has not been built or tested locally.
- GitHub Actions run `52071518389` on previous head `3469f0763c9f3979eef1015a4d4f3ff133d4473e` passed build/lint/JVM tests but all four API 35 emulator jobs failed at `:app:compileDebugAndroidTestKotlin` because of the unresolved `androidx.compose.ui.test.assertDoesNotExist` import in `HomeReviewUiTest.kt`. After removing it, run `52079343912` on code commit `bb5f731` passed, and run `52080538355` on PR head `b6bda6f` also passed build/lint/JVM tests and all four emulator profiles.
- GitHub's successful run `51465948747` is attached to baseline `c5457d9…` and predates the visual redesign. Its returned timestamp is anomalous relative to the authoritative session date. It does not validate this worktree.
- Run `51365794561` on `bf686a9` belongs to an earlier branch snapshot and is historical only. Report `52071518389` as the initial failure, `52079343912` as the first successful rerun, and `52080538355` as a successful verification of PR head `b6bda6f`.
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
- New skill history is additive to local fact history. The visual redesign does not change the persistence schema or deliberately reset learner data; CI persistence tests verify fact/skill coexistence, repository recreation, and clearing behavior. Upgrades across real installed app versions are not separately tested on a physical device.
- Visual-learning PR #16 was merged to `main` at merge commit `466c30e`; its `v1.0.2` base release predates those visual changes. The active branch prepares the next candidate but has not been merged; do not dispatch a release until it reaches `main`.
- This release-preparation branch aligns `versionName = 1.0.3`, `versionCode = 4`, and the About strings in both locales. The latest published release remains `v1.0.2`; `v1.0.3` is not tagged or published.

## Next verification steps

1. Manually inspect the screenshots attached to CI run `52080538355` in English LTR and Persian RTL; check model values, masking/reveal, equation direction, clipping, number formatting, Home statistics and due-review routing.
2. Complete manual TalkBack/switch-access, large-font, contrast, keyboard/focus, orientation, API 21, and device review; record actual devices and results.
3. Consider richer but bounded place-value manipulatives only if they improve comprehension without obscuring place labels or making visuals dense.
4. Reassess mastery/review policy with learner/accessibility feedback before claiming broad suitability or educational efficacy.