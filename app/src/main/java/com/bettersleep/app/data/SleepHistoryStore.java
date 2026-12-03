package com.bettersleep.app.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.bettersleep.app.SleepSession;
import com.bettersleep.app.auth.SessionManager;

import java.util.ArrayList;
import java.util.List;

/**
 * User-scoped repository facade over SQLite.
 *
 * Ordering note: sessions are always ordered by their real end time (end_time_millis), never by the
 * auto-increment row id. Re-importing a Health Connect session therefore cannot reshuffle the history.
 */
public final class SleepHistoryStore {
    private static final int MAX_SESSIONS = 365;
    /** Newest night first. Legacy manual rows without a timestamp sort after timestamped rows, by row id. */
    private static final String ORDER_NEWEST_FIRST =
            "COALESCE(" + SleepDatabaseHelper.COL_END + ", 0) DESC, " + SleepDatabaseHelper.COL_ID + " DESC";

    private SleepHistoryStore() { }

    public static void saveSession(Context context, SleepSession session) {
        long userId = SessionManager.getUserId(context);
        if (userId <= 0) return; // Sleep data always belongs to a signed-in local account.
        long endMillis = System.currentTimeMillis();
        long startMillis = endMillis - session.getDurationMinutes() * 60_000L;
        SleepDatabaseHelper helper = new SleepDatabaseHelper(context.getApplicationContext());
        try {
            SQLiteDatabase db = helper.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(SleepDatabaseHelper.COL_DATE, session.getDate());
            values.put(SleepDatabaseHelper.COL_DURATION, session.getDurationMinutes());
            values.put(SleepDatabaseHelper.COL_LATENCY, session.getLatencyMinutes());
            values.put(SleepDatabaseHelper.COL_AWAKENINGS, session.getAwakenings());
            values.put(SleepDatabaseHelper.COL_REFRESH, session.getRefreshRating());
            values.put(SleepDatabaseHelper.COL_SCORE, session.getSleepScore());
            values.put(SleepDatabaseHelper.COL_USER_ID, userId);
            values.put(SleepDatabaseHelper.COL_SOURCE, "manual");
            values.put(SleepDatabaseHelper.COL_START, startMillis);
            values.put(SleepDatabaseHelper.COL_END, endMillis);
            db.insertWithOnConflict(SleepDatabaseHelper.TABLE_SESSIONS, null, values, SQLiteDatabase.CONFLICT_REPLACE);
            pruneUserRows(db, userId);
        } finally {
            helper.close();
        }
    }

    /**
     * Inserts or updates one Health Connect session, identified by (user_id, source_id).
     * Uses UPDATE-then-INSERT so that an existing row keeps its identity and position.
     */
    public static boolean upsertHealthSession(Context context, long userId, String sourceId,
                                               String dateText, long startMillis, long endMillis,
                                               int durationMinutes, Integer efficiencyPercent) {
        if (userId <= 0 || sourceId == null || sourceId.trim().isEmpty() || durationMinutes <= 0) return false;
        SleepDatabaseHelper helper = new SleepDatabaseHelper(context.getApplicationContext());
        try {
            SQLiteDatabase db = helper.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(SleepDatabaseHelper.COL_DATE, dateText);
            values.put(SleepDatabaseHelper.COL_DURATION, durationMinutes);
            values.put(SleepDatabaseHelper.COL_LATENCY, 0);
            values.put(SleepDatabaseHelper.COL_AWAKENINGS, 0);
            values.put(SleepDatabaseHelper.COL_REFRESH, 0);
            values.put(SleepDatabaseHelper.COL_SCORE, estimateDurationScore(durationMinutes, efficiencyPercent));
            values.put(SleepDatabaseHelper.COL_USER_ID, userId);
            values.put(SleepDatabaseHelper.COL_SOURCE, "health_connect");
            values.put(SleepDatabaseHelper.COL_SOURCE_ID, sourceId);
            values.put(SleepDatabaseHelper.COL_START, startMillis);
            values.put(SleepDatabaseHelper.COL_END, endMillis);
            if (efficiencyPercent != null) values.put(SleepDatabaseHelper.COL_EFFICIENCY, efficiencyPercent);
            else values.putNull(SleepDatabaseHelper.COL_EFFICIENCY);

            boolean ok;
            db.beginTransaction();
            try {
                int updated = db.updateWithOnConflict(SleepDatabaseHelper.TABLE_SESSIONS, values,
                        SleepDatabaseHelper.COL_USER_ID + " = ? AND " + SleepDatabaseHelper.COL_SOURCE_ID + " = ?",
                        new String[]{String.valueOf(userId), sourceId}, SQLiteDatabase.CONFLICT_REPLACE);
                if (updated > 0) {
                    ok = true;
                } else {
                    ok = db.insertWithOnConflict(SleepDatabaseHelper.TABLE_SESSIONS, null, values,
                            SQLiteDatabase.CONFLICT_REPLACE) != -1;
                }
                pruneUserRows(db, userId);
                db.setTransactionSuccessful();
            } finally {
                db.endTransaction();
            }
            return ok;
        } finally {
            helper.close();
        }
    }

    private static int estimateDurationScore(int minutes, Integer efficiencyPercent) {
        // Educational estimate from duration and, when available, sleep-stage efficiency; not a medical score.
        int durationScore;
        if (minutes >= 420 && minutes <= 540) durationScore = 70;
        else if (minutes >= 360 && minutes < 420) durationScore = 58;
        else if (minutes > 540 && minutes <= 600) durationScore = 63;
        else if (minutes >= 300) durationScore = 43;
        else durationScore = 28;
        if (efficiencyPercent == null) return Math.min(75, durationScore + 5);
        int efficiencyScore = efficiencyPercent >= 90 ? 30 : efficiencyPercent >= 85 ? 25 : efficiencyPercent >= 80 ? 18 : 8;
        return Math.min(100, durationScore + efficiencyScore);
    }

    private static String ownerClause(long userId) {
        // userId is a primitive long, so inlining it is injection-safe and avoids null bind arguments.
        return userId > 0 ? SleepDatabaseHelper.COL_USER_ID + " = " + userId : SleepDatabaseHelper.COL_USER_ID + " IS NULL";
    }

    /** Keeps only the newest MAX_SESSIONS rows for this user. */
    private static void pruneUserRows(SQLiteDatabase db, long userId) {
        db.execSQL("DELETE FROM " + SleepDatabaseHelper.TABLE_SESSIONS + " WHERE " +
                SleepDatabaseHelper.COL_ID + " IN (SELECT " + SleepDatabaseHelper.COL_ID + " FROM " +
                SleepDatabaseHelper.TABLE_SESSIONS + " WHERE " + ownerClause(userId) +
                " ORDER BY " + ORDER_NEWEST_FIRST + " LIMIT -1 OFFSET " + MAX_SESSIONS + ")");
    }

    /** Returns the signed-in user's sessions, newest night first. */
    public static List<SleepSession> loadSessions(Context context) {
        List<SleepSession> sessions = new ArrayList<>();
        SleepDatabaseHelper helper = new SleepDatabaseHelper(context.getApplicationContext());
        try {
            SQLiteDatabase db = helper.getReadableDatabase();
            String[] columns = {SleepDatabaseHelper.COL_DATE, SleepDatabaseHelper.COL_DURATION,
                    SleepDatabaseHelper.COL_LATENCY, SleepDatabaseHelper.COL_AWAKENINGS,
                    SleepDatabaseHelper.COL_REFRESH, SleepDatabaseHelper.COL_SCORE,
                    SleepDatabaseHelper.COL_SOURCE, SleepDatabaseHelper.COL_SOURCE_ID,
                    SleepDatabaseHelper.COL_EFFICIENCY, SleepDatabaseHelper.COL_END};
            long userId = SessionManager.getUserId(context);
            try (Cursor cursor = db.query(SleepDatabaseHelper.TABLE_SESSIONS, columns, ownerClause(userId), null,
                    null, null, ORDER_NEWEST_FIRST, String.valueOf(MAX_SESSIONS))) {
                while (cursor.moveToNext()) {
                    sessions.add(new SleepSession(cursor.getString(0), cursor.getInt(1), cursor.getInt(2),
                            cursor.getInt(3), cursor.getInt(4), cursor.getInt(5), cursor.getString(6), cursor.getString(7),
                            cursor.isNull(8) ? null : cursor.getInt(8),
                            cursor.isNull(9) ? null : cursor.getLong(9)));
                }
            }
        } finally {
            helper.close();
        }
        return sessions;
    }

    public static int deleteHealthConnectSessions(Context context) {
        long userId = SessionManager.getUserId(context);
        if (userId <= 0) return 0;
        SleepDatabaseHelper helper = new SleepDatabaseHelper(context.getApplicationContext());
        try {
            return helper.getWritableDatabase().delete(SleepDatabaseHelper.TABLE_SESSIONS,
                    SleepDatabaseHelper.COL_USER_ID + " = ? AND " + SleepDatabaseHelper.COL_SOURCE + " = ?",
                    new String[]{String.valueOf(userId), "health_connect"});
        } finally {
            helper.close();
        }
    }

    public static void deleteAll(Context context) {
        long userId = SessionManager.getUserId(context);
        if (userId <= 0) return;
        SleepDatabaseHelper helper = new SleepDatabaseHelper(context.getApplicationContext());
        try {
            helper.getWritableDatabase().delete(SleepDatabaseHelper.TABLE_SESSIONS,
                    SleepDatabaseHelper.COL_USER_ID + " = ?", new String[]{String.valueOf(userId)});
        } finally {
            helper.close();
        }
    }
}
