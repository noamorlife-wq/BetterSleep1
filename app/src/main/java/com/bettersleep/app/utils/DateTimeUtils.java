package com.bettersleep.app.utils;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/** Pure-Java date/time formatting and circular minute-of-day math helpers. */
public final class DateTimeUtils {
    private DateTimeUtils() { }

    public static String toIsoLocalDate(long epochMillis) {
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        return fmt.format(new Date(epochMillis));
    }

    public static String todayIsoLocalDate() {
        return toIsoLocalDate(System.currentTimeMillis());
    }

    public static String formatDisplayDate(long epochMillis) {
        return new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(new Date(epochMillis));
    }

    public static String formatClockTime(int minuteOfDay) {
        int normalized = ((minuteOfDay % 1440) + 1440) % 1440;
        int h = normalized / 60;
        int m = normalized % 60;
        return String.format(Locale.getDefault(), "%02d:%02d", h, m);
    }

    public static int minuteOfDayFromEpoch(long epochMillis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(epochMillis);
        return c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE);
    }

    /** Computes circular difference in minutes between two clock times (e.g., 23:50 vs 00:15 => 25). */
    public static int circularMinuteDiff(int a, int b) {
        int na = ((a % 1440) + 1440) % 1440;
        int nb = ((b % 1440) + 1440) % 1440;
        int diff = Math.abs(na - nb);
        return Math.min(diff, 1440 - diff);
    }

    /** Estimates sleep midpoint in minutes after midnight for circular consistency tracking. */
    public static int estimateMidpointMinute(long startMillis, long endMillis) {
        long mid = startMillis + (endMillis - startMillis) / 2L;
        return minuteOfDayFromEpoch(mid);
    }
}
