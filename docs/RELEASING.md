# Android release process

## Current build identity

- Application ID / namespace: `com.zarbiqo.app`
- First version: `1.0.0` (`versionCode` 1)
- Minimum Android: API 21; compile/target SDK: API 36
- JDK: 17; Gradle wrapper: 8.13; Android Gradle Plugin: 8.13.2

Release version and `versionCode` are defined in `app/build.gradle.kts`. Before creating a later version tag, update both there, run the complete verification workflow, and ensure the version name matches the tag.

## Required signing secrets

The release workflow requires these repository Actions secrets:

- `ANDROID_KEYSTORE_BASE64`
- `ANDROID_KEYSTORE_PASSWORD`
- `ANDROID_KEY_ALIAS`
- `ANDROID_KEY_PASSWORD`

Use one persistent production keystore and keep a separately secured backup. Do not generate a new key for each run; changing keys prevents Android updates from being recognized as the same app. Never commit the keystore or put passwords/private key material in chat, build logs, artifacts, or this repository.

If there is no existing signing key, the publisher must create and back up a long-lived key using a trusted, private workstation and then configure the four repository secrets in **Settings → Secrets and variables → Actions**. Use the interactive `keytool` prompts rather than placing passwords in command arguments or shell history. Base64-encode the keystore locally and send only the encoded value through GitHub's secret-setting interface; do not paste the key or passwords into a conversation.

The workflow checks that every required secret is present without printing any value. It decodes the keystore into a permission-restricted file under the runner's temporary directory, validates the alias, signs the APK/AAB, and removes the temporary file even on failure. Release Gradle tasks use only this explicit signing configuration and fail if it is incomplete; they never fall back to debug signing.

## Verification and publication

`.github/workflows/android-release.yml` is designed to accept a manual dispatch from `main` or a semantic version tag such as `v1.0.0`. Before distribution it must:

1. Verify that the selected commit is reachable from `main`.
2. Run unit tests, lint, debug build, and API 35 emulator instrumentation tests. Always upload Gradle/emulator diagnostics with test evidence so emulator startup or test failures can be investigated.
3. Build `assembleRelease` and `bundleRelease` with the configured persistent signing key.
4. Check the APK package/version with Android build tools, verify its signer with `apksigner`, verify the AAB JAR signature, and validate the bundle/manifest with Bundletool.
5. Smoke-install and launch the signed APK on the API 35 emulator; this is a required gate and any failure blocks publication.
6. Produce `Zarbiqo-v1.0.0.apk`, `Zarbiqo-v1.0.0.aab`, `SHA256SUMS.txt`, and `build-info.txt`. The build info contains public build metadata and verification statuses only, never signing secrets.
7. Before starting expensive gates, check the requested tag. A tag that already has a published Release is a successful no-op; do not rebuild or republish it. Otherwise, create an annotated tag only when absent. A retry may reuse an existing annotated tag only if it points to the verified release commit and the application source has not changed (workflow/docs-only changes are allowed). Find releases through the paginated release list; reuse exactly one matching draft by its numeric release ID without overwriting its assets, verify asset names/checksums/build metadata, then publish by that ID only after every gate passes.

The workflow must fail on multiple matching releases, a mismatched tag/draft/commit, a missing signing secret, a mismatched package/version, invalid signature, failed test, failed smoke test, or checksum mismatch. A failed run must not publish a release. An already published tag is a successful no-op; a matching annotated tag/draft is resumable only under the constraints above. Never delete or move tags or overwrite existing release assets to retry.

After publication, download the APK, AAB, and `SHA256SUMS.txt` from the release page and run `sha256sum -c SHA256SUMS.txt` after placing both binaries in the same directory. The AAB is for app-store distribution; the APK is for direct installation.

## Status and publisher checks

As of 2026-12-20, Zarbiqo `v1.0.0` is published at [the GitHub Release page](https://github.com/has2sanbaba/Jadval-zarb/releases/tag/v1.0.0). Annotated tag `v1.0.0` points to commit `93f34c6199b83f3459defcfea790e8d3a6dda811`. Release run [50681816786](https://github.com/has2sanbaba/Jadval-zarb/actions/runs/50681816786) passed the test gate, signed APK/AAB build and verification, API 35 install/launch smoke test, and uploaded-asset checksum/build-info checks. Its final publication step failed because the draft could not be resolved through GitHub's release-by-tag endpoint, although the existing draft (ID `490424186`) already contained the verified APK, AAB, checksums, and build information. PR [#5](https://github.com/has2sanbaba/Jadval-zarb/pull/5) fixed draft lookup/publication to use the paginated release list and numeric ID, and added guarded reuse of the existing tag/draft without recreating or overwriting it. After rechecking the successful gates and matching tag/draft metadata, the existing release was published by numeric ID.

A subsequent manual dispatch, run [50686180839](https://github.com/has2sanbaba/Jadval-zarb/actions/runs/50686180839), failed in the API 35 instrumentation step after 13 seconds; build and release jobs were skipped. Android CI run [50685088869](https://github.com/has2sanbaba/Jadval-zarb/actions/runs/50685088869) on the same commit passed its emulator tests. The failed dispatch did not affect the published release. The workflow now exits as a successful no-op for an already-published tag and retains Gradle/ADB/emulator diagnostics in test evidence for future failures.

The release run confirms the signing inputs were present and usable. The publisher confirmed the configured keystore is persistent and backed up; offline key custody cannot be independently proven by GitHub Actions. Google Play package-name availability for `com.zarbiqo.app` has not been verified; confirm it in the publisher's Play Console before store submission.
