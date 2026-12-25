package com.bettersleep.app.database;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.bettersleep.app.database.dao.JournalDao;
import com.bettersleep.app.database.dao.SleepSessionDao;
import com.bettersleep.app.database.dao.UserDao;
import com.bettersleep.app.database.dao.UserProfileDao;
import com.bettersleep.app.database.entity.ScoreSnapshotEntity;
import com.bettersleep.app.database.entity.SleepJournalEntity;
import com.bettersleep.app.database.entity.SleepSessionEntity;
import com.bettersleep.app.database.entity.SleepStageEntity;
import com.bettersleep.app.database.entity.UserEntity;
import com.bettersleep.app.database.entity.UserProfileEntity;
import com.bettersleep.app.utils.AppConstants;

/**
 * Single Room database instance owning `bettersleep.db` (schema v5).
 * Additive migrations preserve every record created under legacy SQLiteOpenHelper v1–v4.
 */
@Database(
        entities = {
                UserEntity.class,
                SleepSessionEntity.class,
                SleepStageEntity.class,
                ScoreSnapshotEntity.class,
                UserProfileEntity.class,
                SleepJournalEntity.class
        },
        version = AppConstants.DATABASE_VERSION,
        exportSchema = false
)
public abstract class BetterSleepDatabase extends RoomDatabase {
    private static volatile BetterSleepDatabase INSTANCE;

    public abstract UserDao userDao();
    public abstract SleepSessionDao sleepSessionDao();
    public abstract UserProfileDao userProfileDao();
    public abstract JournalDao journalDao();

    public static BetterSleepDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (BetterSleepDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    BetterSleepDatabase.class,
                                    AppConstants.DATABASE_NAME)
                            .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL("CREATE TABLE IF NOT EXISTS users (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "full_name TEXT NOT NULL, " +
                    "email TEXT NOT NULL COLLATE NOCASE, " +
                    "password_hash TEXT NOT NULL, " +
                    "salt TEXT NOT NULL, " +
                    "created_at INTEGER NOT NULL)");
            db.execSQL("ALTER TABLE sleep_sessions ADD COLUMN user_id INTEGER REFERENCES users(id) ON DELETE CASCADE");
        }
    };

    static final Migration MIGRATION_2_3 = new Migration(2, 3) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL("ALTER TABLE sleep_sessions ADD COLUMN source TEXT NOT NULL DEFAULT 'manual'");
            db.execSQL("ALTER TABLE sleep_sessions ADD COLUMN source_id TEXT");
            db.execSQL("ALTER TABLE sleep_sessions ADD COLUMN start_time_millis INTEGER");
            db.execSQL("ALTER TABLE sleep_sessions ADD COLUMN end_time_millis INTEGER");
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS idx_sleep_user_source_id ON sleep_sessions(user_id, source_id)");
        }
    };

    static final Migration MIGRATION_3_4 = new Migration(3, 4) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL("ALTER TABLE sleep_sessions ADD COLUMN sleep_efficiency_percent INTEGER");
        }
    };

    public static final Migration MIGRATION_4_5 = new Migration(4, 5) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            // Additive columns on sleep_sessions (legacy rows kept intact!)
            db.execSQL("ALTER TABLE sleep_sessions ADD COLUMN data_origin TEXT NOT NULL DEFAULT 'MANUAL_SELF_REPORT'");
            db.execSQL("ALTER TABLE sleep_sessions ADD COLUMN source_package TEXT");
            db.execSQL("ALTER TABLE sleep_sessions ADD COLUMN updated_at INTEGER");

            // Normalize indices to match Room's exact definitions
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_users_email ON users(email)");
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_sleep_sessions_date_text_user_id ON sleep_sessions(date_text, user_id)");
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS idx_sleep_user_source_id ON sleep_sessions(user_id, source_id)");
            db.execSQL("DROP INDEX IF EXISTS idx_sleep_sessions_user_date");
            db.execSQL("CREATE INDEX IF NOT EXISTS idx_sleep_sessions_user_date ON sleep_sessions(user_id, _id)");

            // Update provenance label for previously imported Health Connect rows
            db.execSQL("UPDATE sleep_sessions SET data_origin = 'HEALTH_CONNECT_ESTIMATE' WHERE source = 'health_connect'");

            // New tables
            db.execSQL("CREATE TABLE IF NOT EXISTS sleep_stages (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "session_id INTEGER NOT NULL, " +
                    "stage_type TEXT NOT NULL, " +
                    "start_time_millis INTEGER NOT NULL, " +
                    "end_time_millis INTEGER NOT NULL, " +
                    "is_estimated INTEGER NOT NULL DEFAULT 1, " +
                    "FOREIGN KEY(session_id) REFERENCES sleep_sessions(_id) ON UPDATE NO ACTION ON DELETE CASCADE)");
            db.execSQL("CREATE INDEX IF NOT EXISTS index_sleep_stages_session_id_start_time_millis ON sleep_stages(session_id, start_time_millis)");

            db.execSQL("CREATE TABLE IF NOT EXISTS sleep_score_snapshots (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "session_id INTEGER NOT NULL, " +
                    "algorithm_version TEXT NOT NULL, " +
                    "age_band TEXT NOT NULL, " +
                    "duration_subscore INTEGER NOT NULL, " +
                    "latency_subscore INTEGER NOT NULL, " +
                    "awakenings_subscore INTEGER NOT NULL, " +
                    "refresh_subscore INTEGER NOT NULL, " +
                    "total_score INTEGER NOT NULL, " +
                    "is_estimated INTEGER NOT NULL, " +
                    "computed_at INTEGER NOT NULL, " +
                    "FOREIGN KEY(session_id) REFERENCES sleep_sessions(_id) ON UPDATE NO ACTION ON DELETE CASCADE)");
            db.execSQL("CREATE INDEX IF NOT EXISTS index_sleep_score_snapshots_session_id ON sleep_score_snapshots(session_id)");

            db.execSQL("CREATE TABLE IF NOT EXISTS user_profiles (" +
                    "user_id INTEGER NOT NULL PRIMARY KEY, " +
                    "age_band TEXT NOT NULL, " +
                    "goals_csv TEXT NOT NULL, " +
                    "schedule_type TEXT NOT NULL, " +
                    "weekday_bed_min INTEGER NOT NULL, " +
                    "weekday_wake_min INTEGER NOT NULL, " +
                    "weekend_differs INTEGER NOT NULL, " +
                    "weekend_bed_min INTEGER NOT NULL, " +
                    "weekend_wake_min INTEGER NOT NULL, " +
                    "consistency_self_rating TEXT NOT NULL, " +
                    "typical_duration_hours TEXT NOT NULL, " +
                    "perceived_quality INTEGER NOT NULL, " +
                    "morning_feeling TEXT NOT NULL, " +
                    "awakenings_freq TEXT NOT NULL, " +
                    "bedtime_habits_csv TEXT NOT NULL, " +
                    "evening_screen_habit TEXT NOT NULL, " +
                    "caffeine_habit TEXT NOT NULL, " +
                    "activity_habit TEXT NOT NULL, " +
                    "room_prefs_csv TEXT NOT NULL, " +
                    "learning_style TEXT NOT NULL, " +
                    "wearable_mode TEXT NOT NULL, " +
                    "journaling_enabled INTEGER NOT NULL, " +
                    "reminder_enabled INTEGER NOT NULL, " +
                    "quiet_start_min INTEGER NOT NULL, " +
                    "quiet_end_min INTEGER NOT NULL, " +
                    "onboarding_completed_at INTEGER NOT NULL, " +
                    "FOREIGN KEY(user_id) REFERENCES users(id) ON UPDATE NO ACTION ON DELETE CASCADE)");

            db.execSQL("CREATE TABLE IF NOT EXISTS sleep_journal_entries (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "user_id INTEGER NOT NULL, " +
                    "local_date TEXT NOT NULL, " +
                    "mood_tag TEXT, " +
                    "energy_rating INTEGER NOT NULL, " +
                    "temp_choice INTEGER NOT NULL, " +
                    "light_choice INTEGER NOT NULL, " +
                    "noise_choice INTEGER NOT NULL, " +
                    "screen_choice INTEGER NOT NULL, " +
                    "caffeine_choice INTEGER NOT NULL, " +
                    "note_text TEXT NOT NULL, " +
                    "created_at INTEGER NOT NULL, " +
                    "FOREIGN KEY(user_id) REFERENCES users(id) ON UPDATE NO ACTION ON DELETE CASCADE)");
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_sleep_journal_entries_user_id_local_date ON sleep_journal_entries(user_id, local_date)");
        }
    };
}
