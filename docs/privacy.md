# Privacy and local data

## Data flow

- There is no account, server, sign-in, advertising, analytics, or telemetry implementation.
- The app manifest declares no `INTERNET` permission and no other runtime permission. The app does not send learning history off-device.
- Fact history, curriculum-skill history, and display preferences are stored in a private `SharedPreferences` file under the app's sandbox. Fact records retain canonical factor pairs and their attempt/correct/incorrect/hint counts, review box/due time, last practice time, and separated-success evidence. Skill records are additive `skill_<lesson-id>` entries with corresponding attempt, hint, review, and independent-mastery evidence. Preferences contain app language, number style, theme, presentation style, expanded table setting, onboarding completion, and last lesson position. Skill records were added without replacing the existing fact-history records or increasing the stored schema version.
- This store is **not encrypted by the app**. Android's normal app sandbox applies. `android:allowBackup="false"` is set to avoid backing up this profile through the app's Android backup configuration.
- No persistent identifier, location, contact, microphone, camera, or device sensor data is collected.

## User control and retention

Settings → Delete learning progress opens a confirmation dialog. Confirming removes fact- and skill-progress records while retaining language, number style, theme, presentation style, expanded table, onboarding, and lesson-position preferences. The action cannot be undone. Uninstalling the app or clearing its app data also removes the local store.

There is no export/import or cloud sync in this version. The app sends no scheduled notification and does no background upload.

## Third-party components

The application is built with AndroidX/Jetpack Compose and Kotlin. No advertising, analytics, or network SDK has been added. Dependency license and software-bill-of-materials review is still required before a public release; this document is a description of the current source tree, not a formal legal audit.

## Privacy limitations

This is a local-storage design, not a security certification. SharedPreferences data is not cryptographically protected by the app, and a rooted/compromised device or debugging environment may expose app data. The store has no user-visible export, recovery, or remote deletion path. No account data exists to delete from a server.
