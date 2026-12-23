# Zarbiqo | زربی‌کو

**Multiplication & Math Games** · **Play. Practice. Master.**

Zarbiqo is an offline-first Android learning app that helps learners understand multiplication, practise at their own pace, and revisit facts over time. Its six-stage path moves from equal groups and visual models to basic facts, patterns, larger-number strategies, and independent mastery. Later stages unlock from explicit skill evidence; the app never treats speed as ability.

**Languages:** English (LTR) and Persian (RTL), with a choice of Latin or Persian digits. **Minimum Android version:** Android 5.0 / API 21. **Application ID:** `com.zarbiqo.app`.

## What is included

- Six connected stages: Discover Multiplication; Build Basic Facts; Discover Patterns; Develop Smart Strategies; Multiply Larger Numbers; Independent Mastery.
- Bilingual, worked lessons and 26 functional activity variations, including Equal Groups Builder, Array Architect, Number-Line Explorer, Double/Doubling labs, the three bounded ×9 views, Eleven Builder with carries, decomposition, compensation, partial products, area boxes, the written algorithm, an optional two-digit line-intersection exploration, and real-life problems.
- Concept-first instruction for equal groups, commutativity, arrays/area, zero/one, place value ×10/×100, ×5 from tens and halving, doubling ×2/×4/×8, ×11 carrying, ×12 decomposition, fact families, and multiplication/division.
- An interactive multiplication table (0–12 by default; optionally 0–20) with hideable answers, fact status, and one-tap practice by row.
- Untimed practice with mixed, multiple-choice, direct-answer, missing-factor, true/false, and everyday-problem questions. An optional 60-second round appears only after at least 10 recorded fact answers at 80% accuracy and mastery of all four foundation skills; it never stops practice or counts speed as mastery.
- Immediate, misconception-aware feedback, hints, retry/continue choices, and an optional five-question learning check.
- Flashcards, a memory-match game, skill- and fact-level progress, and local review scheduling. Mastery and review rules are displayed to learners; intervals are transparent product rules, not claims of a universally optimal schedule.
- Language, number style, focused/friendly presentation, system/light/dark appearance, and local history deletion.
- Compose layouts that adapt from bottom navigation to a rail on wide windows, RTL-aware navigation, and isolated left-to-right equations.

The app does not require an account. It has no network permission, advertisements, or analytics SDK. Learning history stays in private app storage unless the user deletes app data; see [Privacy](docs/privacy.md).

## Download and verify

The current stable release is [Zarbiqo v1.0.1](https://github.com/has2sanbaba/Jadval-zarb/releases/tag/v1.0.1). Its signed APK, store-ready AAB, build metadata, and `SHA256SUMS.txt` are attached to the official GitHub release. Download the APK for direct installation; the AAB is intended for app-store distribution. Check the [releases page](https://github.com/has2sanbaba/Jadval-zarb/releases) for later versions.

After downloading the APK and `SHA256SUMS.txt`, verify the APK checksum from the directory containing both files:

```sh
grep ' Zarbiqo-v1.0.1.apk$' SHA256SUMS.txt | sha256sum --check -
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

- [Educational audit](docs/EDUCATIONAL_AUDIT.md) · [Implementation plan](docs/IMPLEMENTATION_PLAN.md) · [Current testing report](docs/TESTING_REPORT.md)
- [Gamma source traceability](docs/GAMMA_SOURCE_TRACEABILITY.md) · [Known limitations](docs/KNOWN_LIMITATIONS.md)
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
