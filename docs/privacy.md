# Privacy and local data

## Data flow

- There is no account, server, sign-in, advertising, analytics, or telemetry implementation.
- The app manifest declares no `INTERNET` permission and no other runtime permission. The app does not send learning history off-device.
- Learning facts and display preferences are stored in a private `SharedPreferences` file under the app's sandbox. Fact records contain a canonical pair of factors; attempt/correct/incorrect and hint counts; a review box and due time; the last practice time; and separated-success evidence. Preferences contain app language, number style, theme, presentation style, expanded table setting, onboarding completion, and last lesson position.
- This store is **not encrypted by the app**. Android's normal app sandbox applies. `android:allowBackup="false"` is set to avoid backing up this profile through the app's Android backup configuration.
- No persistent identifier, location, contact, microphone, camera, or device sensor data is collected.

## User control and retention

Settings → Delete learning progress opens a confirmation dialog. Confirming removes fact-progress records while retaining language, number style, theme, presentation style, expanded table, onboarding, and lesson-position preferences. The action cannot be undone. Uninstalling the app or clearing its app data also removes the local store.

There is no export/import or cloud sync in this version. The app sends no scheduled notification and does no background upload.

## Third-party components

The application is built with AndroidX/Jetpack Compose and Kotlin. No advertising, analytics, or network SDK has been added. Dependency license and software-bill-of-materials review is still required before a public release; this document is a description of the current source tree, not a formal legal audit.

## Privacy limitations

This is a local-storage design, not a security certification. SharedPreferences data is not cryptographically protected by the app, and a rooted/compromised device or debugging environment may expose app data. The store has no user-visible export, recovery, or remote deletion path. No account data exists to delete from a server.
