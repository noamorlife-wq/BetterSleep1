# Version 2.3 — fixes and architecture notes

## Bugs fixed
1. **History order after Health Connect sync.** Imports used `CONFLICT_REPLACE`, which re-created rows with new `_id` values, so the oldest imported night became "latest". Now: UPDATE-then-INSERT upsert, and every query orders by `end_time_millis DESC, _id DESC`. Manual check-ins now store start/end timestamps too. Rows saved by older versions have no timestamp and sort after timestamped rows.
2. **Login / Register look and dark mode.** Both screens are now XML layouts using the app's own colors (previously hard-coded cream, which made text unreadable in system dark mode). All their text lives in `strings.xml`.
3. **Latent crash.** `pruneUserRows` passed `null` bind arguments to `execSQL`; the owner clause is now inlined (a primitive `long`, injection-safe).
4. **Settings sign-out button** was labelled "Back to dashboard"; it now says "Sign out".
5. **Calendar filter** uses the stored timestamp, falling back to parsing the text only for legacy rows.

## Architecture changes
- `BaseAuthActivity`: every screen that needs an account extends it and redirects to Login when there is no session.
- Sleep data is only written/deleted for a signed-in user (no more `NULL` owner rows).
- Room context (`bettersleep_environment_<userId>`) and Health Connect flags are stored per local account.
- Home refreshes in the background only when Health Connect is connected; the one-time offer dialog appears only when it is not.
- PBKDF2 (login/registration) runs on a background thread.
- `UserRepository.User` no longer exposes the salt.
- Insights warns when the two compared entries come from different sources.

## Build notes
- Added `android.suppressUnsupportedCompileSdk=36` (AGP 8.9.1 predates API 36; warning only).
- The project still has no Gradle Wrapper. Android Studio can use its bundled Gradle, or run `gradle wrapper --gradle-version 8.11.1` once.
- **Not verified:** a full `assembleDebug`, `lint` or emulator run was not possible in the environment that produced these fixes. Only syntax and resource cross-references were checked.

## Known limitations (unchanged)
- History/Insights/Home still query SQLite on the UI thread (small data set, max 365 rows per user).
- Two data sources writing the same night to Health Connect (watch + phone) are imported as two entries.
- `date_text` is a localized display string; `end_time_millis` is the source of truth.
