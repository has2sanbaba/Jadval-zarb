# MultiplyWise / ضرب‌یار

MultiplyWise is an offline-first native Android app for learning multiplication. It begins with equal groups and visual models, then connects repeated addition, flexible strategies, practice, and spaced review. Learners can start at the beginning or jump to any level; practice is untimed by default and speed is never treated as ability.

**Languages:** English (LTR) and Persian (RTL), with a choice of Latin or Persian digits. **Minimum Android version:** Android 5.0 / API 21.

## What is included

- A six-level learning path, with short visual lessons and an option to skip ahead.
- An interactive multiplication table (0–12 by default; optionally 0–20) with hideable answers, fact status, and a one-tap route to practise a row.
- Untimed practice with mixed, multiple-choice, direct-answer, missing-factor, true/false, and everyday-problem questions.
- Immediate, respectful feedback, hints, retry/continue choices, five-question optional learning check, flashcards, and a memory-match game.
- A local review planner that prioritizes due and unfamiliar facts, then facts with weaker accuracy. Its intervals are a transparent product rule, not a claim of a universally optimal schedule.
- Progress, language, number style, focused/friendly presentation, system/light/dark appearance, and local history deletion.
- Compose layouts that change from bottom navigation to a navigation rail on wide windows, plus RTL-aware navigation and isolated left-to-right equations.

The app does not require an account. It has no network permission, advertisements, or analytics SDK. Learning history stays in private app storage unless the user deletes app data; see [Privacy](docs/privacy.md).

## Build and test

The repository includes the Gradle 8.13 wrapper. Install a JDK 17 and Android SDK platform/build tools 36, then run:

```sh
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew :app:lintDebug
./gradlew :app:connectedDebugAndroidTest
```

The last command needs an attached emulator or device. GitHub Actions is configured to run the build, lint, unit tests, and Compose/repository instrumentation tests on an API 35 x86_64 emulator. The workflow also captures English and Persian screens from the running app. The debug APK and emulator evidence are CI artifacts; builds are not release-signed.

## Verification status

The authoring sandbox did not include Java, an Android SDK, or an emulator, so no local Android build or device test was claimed. CI is the verification source for the configured toolchain. API 21 runtime behavior, physical devices, tablets/foldables, TalkBack, and release signing still require separate verification. See [Compatibility](docs/compatibility.md) and [Testing](docs/testing.md) for exact scope and status.

## Documentation

- [Architecture](docs/architecture.md) · [فارسی](docs/architecture.fa.md)
- [Learning methodology](docs/methodology.md) · [فارسی](docs/methodology.fa.md)
- [Research notes and references](docs/research.md) · [فارسی](docs/research.fa.md)
- [Compatibility](docs/compatibility.md) · [فارسی](docs/compatibility.fa.md)
- [Testing](docs/testing.md) · [فارسی](docs/testing.fa.md)
- [Privacy](docs/privacy.md) · [فارسی](docs/privacy.fa.md)
- [Persian README](README.fa.md)

No license has been added: the repository does not establish who has authority to grant one, and third-party dependency terms have not been audited here. Do not assume the project is open-source licensed for redistribution.
