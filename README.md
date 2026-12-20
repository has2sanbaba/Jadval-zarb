# Zarbiqo | زربی‌کو

**Multiplication & Math Games** · **Play. Practice. Master.**

Zarbiqo is an offline-first Android learning app that helps learners understand multiplication, practise at their own pace, and revisit facts over time. It starts with equal groups and visual models, then connects repeated addition, flexible strategies, practice, and spaced review. Learners can start at the beginning or jump to any level; speed is never treated as ability.

**Languages:** English (LTR) and Persian (RTL), with a choice of Latin or Persian digits. **Minimum Android version:** Android 5.0 / API 21. **Application ID:** `com.zarbiqo.app`.

## What is included

- A six-level learning path with short visual lessons and the option to skip ahead.
- An interactive multiplication table (0–12 by default; optionally 0–20) with hideable answers, fact status, and one-tap practice by row.
- Untimed practice with mixed, multiple-choice, direct-answer, missing-factor, true/false, and everyday-problem questions.
- Immediate, respectful feedback, hints, retry/continue choices, and an optional five-question learning check.
- Flashcards, a memory-match game, progress tracking, and a local review planner. Review intervals are a transparent product rule, not a claim of a universally optimal schedule.
- Language, number style, focused/friendly presentation, system/light/dark appearance, and local history deletion.
- Compose layouts that adapt from bottom navigation to a rail on wide windows, RTL-aware navigation, and isolated left-to-right equations.

The app does not require an account. It has no network permission, advertisements, or analytics SDK. Learning history stays in private app storage unless the user deletes app data; see [Privacy](docs/privacy.md).

## Download and verify

Official signed Android releases will be published on the [GitHub Releases page](https://github.com/has2sanbaba/Jadval-zarb/releases). No public release is available until a signed build completes the release workflow and its verification gates. Download the APK for direct installation; the AAB is intended for app-store distribution.

After downloading the APK and `SHA256SUMS.txt`, verify the APK checksum from the directory containing both files:

```sh
grep ' Zarbiqo-v1.0.0.apk$' SHA256SUMS.txt | sha256sum --check -
```

For a later version, use that release's exact APK filename. Release notes, checksums, and build metadata accompany each published version.

## Build and test

The repository includes the Gradle 8.13 wrapper. Install JDK 17 and Android SDK platform/build tools 36, then run:

```sh
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew :app:lintDebug
./gradlew :app:connectedDebugAndroidTest
```

The last command needs an attached emulator or device. Android CI runs build, lint, unit tests, and Compose/repository instrumentation tests on an API 35 x86_64 emulator. It also captures English and Persian renders. See [Testing](docs/testing.md) and [Releasing](docs/RELEASING.md).

## Documentation

- [Architecture](docs/architecture.md) · [فارسی](docs/architecture.fa.md)
- [Learning methodology](docs/methodology.md) · [فارسی](docs/methodology.fa.md)
- [Research notes and references](docs/research.md) · [فارسی](docs/research.fa.md)
- [Compatibility](docs/compatibility.md) · [فارسی](docs/compatibility.fa.md)
- [Testing](docs/testing.md) · [فارسی](docs/testing.fa.md)
- [Privacy](docs/privacy.md) · [فارسی](docs/privacy.fa.md)
- [Branding](docs/BRANDING.md) · [فارسی](docs/BRANDING.fa.md)
- [Release process](docs/RELEASING.md) · [فارسی](docs/RELEASING.fa.md)
- [Main-only branch policy](.github/BRANCH_POLICY.md)
- [Persian README](README.fa.md)

No license has been added: repository ownership and authority to grant one have not been established, and third-party dependency terms have not been audited. Do not assume the project is licensed for redistribution beyond the rights of its respective authors.
