# Android compatibility and build configuration

## Pinned project configuration

| Setting | Value |
| --- | --- |
| Minimum SDK | API 21 (Android 5.0) |
| Compile SDK | API 36 |
| Target SDK | API 36 |
| JDK / Java bytecode target | 17 |
| Android Gradle Plugin | 8.13.2 |
| Gradle wrapper | 8.13 |
| Kotlin / Compose compiler plugin | 2.2.21 |
| Compose BOM | 2025.10.01 |
| Activity Compose | 1.11.0 |
| Lifecycle | 2.9.4 |

Compile SDK is the platform used to compile; target SDK selects behavior/compatibility opt-ins; minimum SDK is the lowest Android API declared by the app. API 36 was selected as the pinned build platform, not asserted to be the newest API at all later dates. The CI runner installs platform/build tools 36 and Java 17.

The app code is Kotlin/Compose and adds no NDK, JNI, or `abiFilters`. No ABI-specific source path is used. This is not a claim that every transitive artifact is native-free; verify the final APK/AAB package entries if a native dependency is added or the distribution format changes. The debug output is not a production release. Release-signing configuration is present, but a signed release may be built only when all four repository signing secrets are configured and verification succeeds.

## API-level compatibility work

The manifest declares `minSdk=21`; API-specific theme properties are placed in version-qualified resources (v23, v26, v31), the adaptive launcher icon is v26+, and a vector fallback is provided for earlier versions. The app does not request network or other runtime permissions. The chosen Activity/Lifecycle/Compose versions are pinned to older compatible lines rather than moving to newer releases whose minimum-SDK metadata may exceed API 21.

A pinned version alone does not prove runtime compatibility. Gradle/AGP must resolve the actual AAR metadata and build the app, and a device/emulator run is still required. Do not raise `minSdk` as a convenience fix without an explicit product decision.

## Verification matrix

| Claim | Evidence/status |
| --- | --- |
| API 36 debug compilation and lint | GitHub Actions `build-and-unit-test` job; pending until a green run is recorded. |
| Domain unit tests | Same CI job; pending until a green run is recorded. |
| Compose/repository instrumentation | Workflow is configured on API 35 x86_64 Google APIs emulator; pending until its job passes. |
| API 21 install/runtime | Not tested in the authoring sandbox; still requires a real API 21 emulator/device run. |
| Physical ARM device/ABI matrix | Not tested. No ABI filters are configured. |
| Tablet, foldable, split screen, rotation, large font | Layout is adaptive/scrollable in code; these form factors have not been manually verified. |
| Persian RTL and English LTR | Locale resources and UI tests exist; manual visual/accessibility review remains outstanding until the emulator evidence is inspected. |
| TalkBack, contrast/accessibility audit | Not manually verified. |
| Release signing | Workflow is configured to require a persistent secret keystore; secret availability is unknown to this integration and no signed release has been verified yet. |

## Build outputs

- Debug APK: `app/build/outputs/apk/debug/app-debug.apk` (uploaded by CI as `zarbiqo-debug-apk` after a successful build).
- JVM unit-test report: `app/build/reports/tests/testDebugUnitTest/`.
- Connected Android-test report: `app/build/reports/androidTests/connected/`.
- Real emulator screenshots: generated in the target debug app's private cache, retrieved by CI with `run-as com.zarbiqo.app.debug`, and uploaded as `zarbiqo-emulator-evidence`. They are CI evidence, not committed screenshots.

See [Testing](testing.md) for commands and evidence policy. The last recorded successful CI run predates the Zarbiqo rebrand; the rebranded commit still requires a fresh green run before it is called verified.
