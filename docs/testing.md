# Testing and verification

## Test layers

### JVM unit tests (`app/src/test/`)

Pure logic tests cover:

- all products and symmetry in every table from 0–20, canonical fact-family counts, valid/invalid factors, missing-factor cases, and decomposition;
- English/Persian digit formatting and parsing for Latin, Persian, and Arabic-Indic digits;
- review-box changes, due times, separated-success evidence, mastery and progress-stat calculations;
- question formats, distinct/non-negative multiple-choice distractors, true/false keys, ambiguous zero-factor fallbacks, seen-fact avoidance, and same-seed reproducibility;
- review planner priority, unseen preference, canonical deduplication, and deterministic selection;
- fact-progress codec round trips and malformed-record rejection.

Run with:

```sh
./gradlew :app:testDebugUnitTest
```

### Instrumented Android tests (`app/src/androidTest/`)

- Compose tests tap a multiplication-table cell, verify its canonical fact, and inspect Persian cell semantics in an RTL composition.
- An Activity/Compose test changes theme and language, recreates the Activity, and checks the selected preferences remain visible.
- A repository test uses Android `SharedPreferences` to verify preference/fact persistence, commutative fact-key behavior, and that deleting learning records keeps display preferences.
- A screenshot test uses UiAutomator against the running debug app on an emulator. It selects English and Persian, returns to Home, and writes actual device screenshots to app-private test output, which CI reads from the debug app sandbox. It does not draw a mockup or synthesize screenshots.

Run on an attached device/emulator with:

```sh
./gradlew :app:connectedDebugAndroidTest
```

### CI workflow

`.github/workflows/android.yml` is configured to:

1. build the debug app with JDK 17 and Android SDK 36;
2. run JVM tests and Android lint;
3. launch a Google APIs x86_64 emulator on API 35 and run connected tests;
4. pull the test-generated English/Persian PNGs and upload emulator evidence and reports.

Artifacts are named `zarbiqo-debug-apk` and `zarbiqo-emulator-evidence`. Check the run's actual conclusion and logs before reporting a pass. The workflow configuration itself is not a test result.

## Verification boundaries

The authoring shell had no Java, Gradle, Android SDK, `adb`, or emulator, so no local build/test result is claimed. The post-merge Android CI run `50643644846` on main commit `b84428d` (2026-12-20) passed the debug build, lint, JVM unit tests, and connected tests on a Google APIs x86_64 API 35 emulator; screenshots and reports were uploaded. This is a green debug/test result, not release verification. An API 35 emulator run does not establish runtime compatibility on API 21 or every manufacturer/ABI.

Even after green CI, these tasks remain manual unless separately recorded: TalkBack and switch-access review; large-font and color/contrast review; physical Android 5/API 21 install/run; ARM device check; small-width, landscape, tablet, foldable, and split-screen review; and signed release verification. No release key is stored in the repository.

## Reporting rules

When updating verification status, record the exact workflow/run, Android API and emulator architecture actually used. Do not infer a test from a workflow file, claim an emulator not started, or present CI screenshots as physical-device screenshots. Store only genuine screenshots generated from the app under `docs/screenshots/`; do not add mockups or fabricated device frames.
