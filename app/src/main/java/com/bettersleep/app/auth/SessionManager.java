package com.bettersleep.app.auth;

import android.content.Context;
import android.content.SharedPreferences;

/** Stores only the local account ID and display name, never a password. */
public final class SessionManager {
    private static final String PREFS = "bettersleep_session";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_FULL_NAME = "full_name";
    private SessionManager() { }
    public static long getUserId(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getLong(KEY_USER_ID, -1L);
    }
    public static String getFullName(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_FULL_NAME, "");
    }
    /** Name for SharedPreferences files/keys that must not be shared between local accounts. */
    public static String userScoped(Context context, String base) { return base + "_" + getUserId(context); }
    public static boolean isLoggedIn(Context context) { return getUserId(context) > 0; }
    public static void startSession(Context context, long userId, String fullName) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putLong(KEY_USER_ID, userId).putString(KEY_FULL_NAME, fullName).apply();
    }
    public static void clear(Context context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply();
    }
}
