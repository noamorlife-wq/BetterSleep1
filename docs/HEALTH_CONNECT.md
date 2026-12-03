# Health Connect integration

## Flow
1. Settings checks `HealthConnectClient.getSdkStatus` and offers a Play Store route if Health Connect is unavailable or needs an update.
2. Before requesting access, BetterSleep explains that it reads sleep sessions from the last 30 days and stores summaries locally only.
3. The `READ_SLEEP` permission is requested with `PermissionController.createRequestPermissionResultContract()`.
4. `HealthConnectSync` runs reads on a single background executor. The Kotlin bridge uses coroutines to call the suspend Health Connect APIs; Java remains the primary application language.
5. `SleepSessionRecord` intervals and available sleep stages are read. If stages provide asleep intervals, the app estimates sleep duration and efficiency; otherwise it uses the session interval and marks the score as an estimate based on limited data.
6. Records are upserted using `(user_id, source_id)` and displayed with a Health Connect label.

## Local storage and privacy
- `sleep_sessions.source = 'health_connect'`
- `sleep_sessions.source_id` stores Health Connect's `metadata.id`.
- `start_time_millis`, `end_time_millis`, and optional `sleep_efficiency_percent` are stored locally.
- Database version 4 migrations are additive and do not delete existing rows.
- Disconnect revokes all Health Connect permissions; deleting synced records is a separate action.
- No health data is logged or sent to a server.

## Validation still required
The generation environment has no Android SDK or Gradle executable, and the original project has no Gradle Wrapper. Therefore `assembleDebug`, `lint`, and emulator tests have not been run. Test install/update availability, grant/deny permission, sync twice for deduplication, revoke permission, switch local accounts, and verify manual check-ins still work.
