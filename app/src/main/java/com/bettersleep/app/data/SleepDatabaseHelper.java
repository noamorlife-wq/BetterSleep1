package com.bettersleep.app.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/** Local SQLite schema. Every migration preserves existing records. */
public final class SleepDatabaseHelper extends SQLiteOpenHelper {
    public static final String DATABASE_NAME = "bettersleep.db";
    /** Kept at 5 to match Room BetterSleepDatabase; legacy helper is deprecated. */
    public static final int DATABASE_VERSION = 5;
    public static final String TABLE_SESSIONS = "sleep_sessions";
    public static final String TABLE_USERS = "users";
    public static final String COL_ID = "_id";
    public static final String COL_DATE = "date_text";
    public static final String COL_DURATION = "duration_minutes";
    public static final String COL_LATENCY = "latency_minutes";
    public static final String COL_AWAKENINGS = "awakenings";
    public static final String COL_REFRESH = "refresh_rating";
    public static final String COL_SCORE = "sleep_score";
    public static final String COL_USER_ID = "user_id";
    public static final String COL_SOURCE = "source";
    public static final String COL_SOURCE_ID = "source_id";
    public static final String COL_START = "start_time_millis";
    public static final String COL_END = "end_time_millis";
    public static final String COL_EFFICIENCY = "sleep_efficiency_percent";

    public SleepDatabaseHelper(Context context) { super(context, DATABASE_NAME, null, DATABASE_VERSION); }

    @Override public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    private void createUsers(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_USERS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, full_name TEXT NOT NULL, " +
                "email TEXT NOT NULL COLLATE NOCASE UNIQUE, password_hash TEXT NOT NULL, " +
                "salt TEXT NOT NULL, created_at INTEGER NOT NULL)");
    }

    @Override public void onCreate(SQLiteDatabase db) {
        createUsers(db);
        db.execSQL("CREATE TABLE " + TABLE_SESSIONS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_DATE + " TEXT NOT NULL, " +
                COL_DURATION + " INTEGER NOT NULL, " +
                COL_LATENCY + " INTEGER NOT NULL DEFAULT 0, " +
                COL_AWAKENINGS + " INTEGER NOT NULL DEFAULT 0, " +
                COL_REFRESH + " INTEGER NOT NULL DEFAULT 0, " +
                COL_SCORE + " INTEGER NOT NULL DEFAULT 0, " +
                COL_USER_ID + " INTEGER REFERENCES " + TABLE_USERS + "(id) ON DELETE CASCADE, " +
                COL_SOURCE + " TEXT NOT NULL DEFAULT 'manual', " +
                COL_SOURCE_ID + " TEXT, " +
                COL_START + " INTEGER, " + COL_END + " INTEGER, " + COL_EFFICIENCY + " INTEGER, " +
                "UNIQUE(" + COL_DATE + ", " + COL_USER_ID + "))");
        db.execSQL("CREATE UNIQUE INDEX idx_sleep_user_source_id ON " + TABLE_SESSIONS + "(" + COL_USER_ID + ", " + COL_SOURCE_ID + ")");
        db.execSQL("CREATE INDEX idx_sleep_sessions_user_date ON " + TABLE_SESSIONS + "(" + COL_USER_ID + ", " + COL_ID + " DESC)");
    }

    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            createUsers(db);
            db.execSQL("ALTER TABLE " + TABLE_SESSIONS + " ADD COLUMN " + COL_USER_ID + " INTEGER REFERENCES " + TABLE_USERS + "(id) ON DELETE CASCADE");
            db.execSQL("CREATE INDEX IF NOT EXISTS idx_sleep_sessions_user_date ON " + TABLE_SESSIONS + "(" + COL_USER_ID + ", " + COL_ID + " DESC)");
        }
        if (oldVersion < 3) {
            // Additive migration: old manual rows are retained and receive safe defaults.
            db.execSQL("ALTER TABLE " + TABLE_SESSIONS + " ADD COLUMN " + COL_SOURCE + " TEXT NOT NULL DEFAULT 'manual'");
            db.execSQL("ALTER TABLE " + TABLE_SESSIONS + " ADD COLUMN " + COL_SOURCE_ID + " TEXT");
            db.execSQL("ALTER TABLE " + TABLE_SESSIONS + " ADD COLUMN " + COL_START + " INTEGER");
            db.execSQL("ALTER TABLE " + TABLE_SESSIONS + " ADD COLUMN " + COL_END + " INTEGER");
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS idx_sleep_user_source_id ON " + TABLE_SESSIONS + "(" + COL_USER_ID + ", " + COL_SOURCE_ID + ")");
        }
        if (oldVersion < 4) {
            db.execSQL("ALTER TABLE " + TABLE_SESSIONS + " ADD COLUMN " + COL_EFFICIENCY + " INTEGER");
        }
    }
}
