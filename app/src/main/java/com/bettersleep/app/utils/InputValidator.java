package com.bettersleep.app.utils;

/** Pure-Java validation rules for sleep inputs, timestamps, and user profile values. */
public final class InputValidator {
    private InputValidator() { }

    public static boolean isValidDurationMinutes(int minutes) {
        return minutes >= AppConstants.MIN_DURATION_MINUTES && minutes <= AppConstants.MAX_DURATION_MINUTES;
    }

    public static boolean isValidLatencyMinutes(int minutes) {
        return minutes >= 0 && minutes <= AppConstants.MAX_LATENCY_MINUTES;
    }

    public static boolean isValidAwakenings(int count) {
        return count >= 0 && count <= AppConstants.MAX_AWAKENINGS;
    }

    public static boolean isValidRefreshRating(int rating) {
        return rating >= 1 && rating <= 5;
    }

    public static boolean isValidMinuteOfDay(int minute) {
        return minute >= 0 && minute < 1440;
    }

    public static boolean isValidTimeRange(long startMillis, long endMillis) {
        return startMillis > 0 && endMillis > startMillis && (endMillis - startMillis) <= 24L * 3600L * 1000L;
    }

    public static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    public static String sanitizeNote(String raw) {
        if (raw == null) return "";
        String trimmed = raw.trim();
        return trimmed.length() > 1000 ? trimmed.substring(0, 1000) : trimmed;
    }
}
