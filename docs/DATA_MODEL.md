# Data model

## SQLite table: `users`

| Column | Type | Purpose |
|---|---|---|
| `id` | INTEGER PRIMARY KEY AUTOINCREMENT | Local account ID |
| `full_name` | TEXT NOT NULL | Display name |
| `email` | TEXT NOT NULL UNIQUE (case-insensitive) | Local sign-in identifier |
| `password_hash` | TEXT NOT NULL | PBKDF2-HMAC-SHA256 hash, never a plain password |
| `salt` | TEXT NOT NULL | Random per-account salt |
| `created_at` | INTEGER NOT NULL | Creation timestamp |

## SQLite table: `sleep_sessions`

| Column | Type | Purpose |
|---|---|---|
| `_id` | INTEGER PRIMARY KEY AUTOINCREMENT | Internal row identifier |
| `date_text` | TEXT NOT NULL | Localized session end date/time |
| `duration_minutes` | INTEGER NOT NULL | Manual duration or duration inferred from sleep stages/session interval |
| `latency_minutes` | INTEGER NOT NULL | Manual time-to-fall-asleep; 0 for imported rows |
| `awakenings` | INTEGER NOT NULL | Manual awakenings; 0 for imported rows |
| `refresh_rating` | INTEGER NOT NULL | Manual refreshed rating; 0 for imported rows to mark estimate |
| `sleep_score` | INTEGER NOT NULL | Self-report score or educational imported estimate |
| `user_id` | INTEGER nullable FK to `users(id)` | Owner of the record; legacy rows may remain NULL |
| `source` | TEXT NOT NULL | `manual` or `health_connect` |
| `source_id` | TEXT nullable | Health Connect `metadata.id`; unique with `user_id` to avoid duplicate imports |
| `start_time_millis` | INTEGER nullable | Session start (manual rows: end minus duration; legacy rows: NULL) |
| `end_time_millis` | INTEGER nullable | Session end; **the sort key** for all history queries (legacy manual rows: NULL) |
| `sleep_efficiency_percent` | INTEGER nullable | Estimated asleep-stage minutes divided by session interval, when stages exist |

`SleepDatabaseHelper` creates and migrates the schema additively through version 4. `SleepHistoryStore` scopes reads and deletes to the current local user. Legacy anonymous rows are retained in SQLite and remain visible only when no local account is signed in.
