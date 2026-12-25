package com.bettersleep.app.health;

import android.content.Context;
import android.content.SharedPreferences;

import com.bettersleep.app.auth.SessionManager;
import com.bettersleep.app.data.SleepHistoryStore;
import com.bettersleep.app.utils.AppConstants;
import com.bettersleep.app.utils.AppExecutors;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

/** Runs Health Connect reads off the UI thread, preserving stage intervals and writer package. */
public final class HealthConnectSync {
    private static final String PREFS = "bettersleep_health_connect";
    private static final String KEY_PERMISSION_SEEN = "permission_result_seen";
    private static final String KEY_AUTO_PROMPT_SHOWN = "auto_prompt_shown";
    private static final String KEY_CONNECTED = "connected";

    private HealthConnectSync() { }

    public interface Callback { void onComplete(int count, Exception error); }

    public static void sync(Context context, Callback callback) {
        Context app = context.getApplicationContext();
        AppExecutors.diskIO().execute(() -> {
            try {
                long userId = SessionManager.getUserId(app);
                if (userId <= 0) throw new IllegalStateException("Please sign in to a local account before importing sleep data.");
                if (!HealthConnectBridge.hasSleepPermissionBlocking(app)) {
                    throw new SecurityException("Sleep permission is not currently granted.");
                }
                Instant end = Instant.now();
                Instant start = end.minus(AppConstants.HEALTH_CONNECT_LOOKBACK_DAYS, ChronoUnit.DAYS);
                List<HealthConnectBridge.SleepData> sessions = HealthConnectBridge.readSleepBlocking(app, start, end);
                int imported = 0;
                for (HealthConnectBridge.SleepData session : sessions) {
                    if (SleepHistoryStore.upsertHealthSession(
                            app, userId, session.getRecordId(), session.getSourcePackage(),
                            session.getFormattedDate(), session.getStartMillis(), session.getEndMillis(),
                            session.getDurationMinutes(), session.getEfficiencyPercent(),
                            session.getStages())) {
                        imported++;
                    }
                }
                if (callback != null) callback.onComplete(imported, null);
            } catch (Exception exception) {
                if (callback != null) callback.onComplete(0, exception);
            }
        });
    }

    public static void setPermissionSeen(Context context, boolean value) {
        prefs(context).edit().putBoolean(key(context, KEY_PERMISSION_SEEN), value).apply();
    }
    public static boolean wasPermissionSeen(Context context) { return prefs(context).getBoolean(key(context, KEY_PERMISSION_SEEN), false); }
    public static boolean wasAutoPromptShown(Context context) { return prefs(context).getBoolean(key(context, KEY_AUTO_PROMPT_SHOWN), false); }
    public static void setAutoPromptShown(Context context) { prefs(context).edit().putBoolean(key(context, KEY_AUTO_PROMPT_SHOWN), true).apply(); }
    public static void setConnected(Context context, boolean value) { prefs(context).edit().putBoolean(key(context, KEY_CONNECTED), value).apply(); }
    public static boolean isConnected(Context context) { return prefs(context).getBoolean(key(context, KEY_CONNECTED), false); }
    private static String key(Context context, String base) { return SessionManager.userScoped(context, base); }
    private static SharedPreferences prefs(Context context) { return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE); }
}
