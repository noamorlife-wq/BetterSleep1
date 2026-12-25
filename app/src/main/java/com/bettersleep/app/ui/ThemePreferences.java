package com.bettersleep.app.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;

import androidx.appcompat.app.AppCompatDelegate;

/** Persists the user's light / dark / system theme preference across app launches. */
public final class ThemePreferences {
    public static final int MODE_SYSTEM = 0;
    public static final int MODE_LIGHT = 1;
    public static final int MODE_DARK = 2;

    private static final String PREFS = "bettersleep_appearance";
    private static final String KEY_MODE = "theme_mode";

    private ThemePreferences() { }

    public static int getMode(Context context) {
        return prefs(context).getInt(KEY_MODE, MODE_SYSTEM);
    }

    public static void setMode(Context context, int mode) {
        prefs(context).edit().putInt(KEY_MODE, mode).apply();
        applyMode(mode);
    }

    public static void applySaved(Context context) {
        applyMode(getMode(context));
    }

    public static void applyMode(int mode) {
        int nightMode;
        if (mode == MODE_LIGHT) nightMode = AppCompatDelegate.MODE_NIGHT_NO;
        else if (mode == MODE_DARK) nightMode = AppCompatDelegate.MODE_NIGHT_YES;
        else nightMode = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
        if (AppCompatDelegate.getDefaultNightMode() != nightMode) {
            AppCompatDelegate.setDefaultNightMode(nightMode);
        }
    }

    public static boolean isDarkActive(Context context) {
        int uiMode = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return uiMode == Configuration.UI_MODE_NIGHT_YES;
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
