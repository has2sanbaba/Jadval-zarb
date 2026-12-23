# Android release process

## Current build identity

- Application ID / namespace: `com.zarbiqo.app`
- Existing annotated tag: `v1.0.0` (`versionCode` 1), pointing to the original source commit `93f34c6199b83f3459defcfea790e8d3a6dda811`
- Current source version on this branch: `v1.0.2` (`versionCode` 3), prepared as the next release candidate; **not published yet**
- Current stable release: `v1.0.1` (`versionCode` 2), published with signed APK/AAB and verification assets
- Minimum Android: API 21; compile/target SDK: API 36
- JDK: 17; Gradle wrapper: 8.13; Android Gradle Plugin: 8.13.2

Release version and `versionCode` are defined in `app/build.gradle.kts`. Do not move, overwrite, or republish v1.0.0 as part of this patch. v1.0.1 is already published; do not rebuild or republish its tag. The next candidate on this branch is v1.0.2 (`versionCode` 3), but it is not public until the change is merged to `main` and the release workflow completes. For later releases, update both version values, run the complete verification workflow, and ensure the version name matches the tag.

Manual release dispatches must run from `main` and specify a new `vMAJOR.MINOR.PATCH` tag that matches `versionName`. The tag input has no stale default. If the requested tag already has a published GitHub Release, preflight reports a successful no-op and skips test/build/smoke/publication jobs to protect the existing release and assets.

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

`.github/workflows/android-release.yml` is designed to accept a manual dispatch from `main` or a semantic version tag such as `v1.0.1`. Before distribution it must:

1. Verify that the selected commit is reachable from `main`.
2. Run unit tests, lint, debug build, and API 35 emulator instrumentation tests. Always upload Gradle/emulator diagnostics with test evidence so emulator startup or test failures can be investigated.
3. Build `assembleRelease` and `bundleRelease` with the configured persistent signing key.
4. Check the APK package/version with Android build tools, verify its signer with `apksigner`, verify the AAB JAR signature, and validate the bundle/manifest with Bundletool.
5. Smoke-install and launch the signed APK on the API 35 emulator; this is a required gate and any failure blocks publication.
6. For the `v1.0.1` candidate, produce `Zarbiqo-v1.0.1.apk`, `Zarbiqo-v1.0.1.aab`, `SHA256SUMS.txt`, and `build-info.txt`. Later versions use filenames matching their tag. The build info contains public build metadata and verification statuses only, never signing secrets.
7. Before starting expensive gates, check the requested tag. A tag that already has a published Release is a successful no-op; do not rebuild or republish it. Otherwise, create an annotated tag only when absent. A retry may reuse an existing annotated tag only if it points to the verified release commit and the application source has not changed (workflow/docs-only changes are allowed). Find releases through the paginated release list; reuse exactly one matching draft by its numeric release ID, upload only missing assets without overwriting existing ones, verify asset names/checksums/build metadata, then publish by that ID only after every gate passes.

The workflow must fail on multiple matching releases, a mismatched tag/draft/commit, a missing signing secret, a mismatched package/version, invalid signature, failed test, failed smoke test, or checksum mismatch. A failed run must not publish a release. An already published tag is a successful no-op; a matching annotated tag/draft is resumable only under the constraints above. Never delete or move tags or overwrite existing release assets to retry.

After publication, download the APK, AAB, and `SHA256SUMS.txt` from the release page and run `sha256sum -c SHA256SUMS.txt` after placing both binaries in the same directory. The AAB is for app-store distribution; the APK is for direct installation.

## Status and publisher checks

Project records state that the `v1.0.0` Release was published after release run [50681816786](https://github.com/has2sanbaba/Jadval-zarb/actions/runs/50681816786) passed the test gate, signed APK/AAB build and verification, API 35 install/launch smoke test, and uploaded-asset checksum/build-info checks. Its initial publication step failed because the draft could not be resolved through GitHub's release-by-tag endpoint, although the existing draft (ID `490424186`) contained the verified files. PR [#5](https://github.com/has2sanbaba/Jadval-zarb/pull/5) fixed draft lookup/publication to use the paginated release list and numeric ID, and added guarded reuse of the existing tag/draft without replacing assets. Project records say the draft was subsequently published by numeric ID. A later dispatch, run [50686180839](https://github.com/has2sanbaba/Jadval-zarb/actions/runs/50686180839), failed in the API 35 instrumentation step after 13 seconds; CI run [50685088869](https://github.com/has2sanbaba/Jadval-zarb/actions/runs/50685088869) on the same commit passed. The workflow now exits as a successful no-op for an already-published tag and retains Gradle/ADB/emulator diagnostics for future failures.

The current GitHub check does not corroborate the historical publication record: the paginated Releases API and `gh release list` returned no v1.0.0 Release, and `GET /releases/tags/v1.0.0` returned HTTP 404. The annotated `v1.0.0` tag still points to `93f34c6199b83f3459defcfea790e8d3a6dda811`; these checks do not establish why the Release is absent. Treat the v1.0.0 Release state as unresolved and keep it separate from this patch.

Release run [50931075309](https://github.com/has2sanbaba/Jadval-zarb/actions/runs/50931075309) passed the release test gate, signed APK/AAB build and verification, and API 35 install/launch smoke test. Its publication job created the annotated `v1.0.1` tag on commit `5b2cf167cdec802f6409c123034b962a8ae567db` and draft Release ID `492042747`, then failed because the immediate paginated-list lookup did not resolve the new draft. The current API check finds that draft with the matching tag and target commit, but it has no assets and is not published; `GET /releases/tags/v1.0.1` returns 404 for this draft. The workflow now resolves newly created drafts from the creation response, resumes drafts by numeric ID, uploads only missing assets without replacing existing ones, and verifies downloaded assets before publication. Keep the existing v1.0.1 tag and v1.0.0 history unchanged.

The release run confirms the signing inputs were present and usable. The publisher confirmed the configured keystore is persistent and backed up; offline key custody cannot be independently proven by GitHub Actions. Google Play package-name availability for `com.zarbiqo.app` has not been verified; confirm it in the publisher's Play Console before store submission.

**Current release-state correction:** a later read-only `gh release view v1.0.1` check reports a published, non-draft release and lists `Zarbiqo-v1.0.1.apk`, `Zarbiqo-v1.0.1.aab`, `SHA256SUMS.txt`, and `build-info.txt`. This supersedes the earlier draft-only status recorded above; the older paragraph is retained as release history. The active rebuild branch did not change the tag, signing configuration, release, or assets.
