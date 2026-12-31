package com.bettersleep.app.utils;

import android.util.Patterns;
import java.util.regex.Pattern;

/** Pure-Java validation rules for auth inputs, sleep inputs, timestamps, and user profile values. */
public final class InputValidator {
    // Strict RFC 5322-compliant email pattern requiring domain & valid TLD
    private static final Pattern STRICT_EMAIL_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9.+_-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,63}$"
    );

    // Valid full name pattern: 2 to 50 characters, letters, spaces, hyphens, apostrophes
    private static final Pattern VALID_NAME_PATTERN = Pattern.compile(
            "^[\\p{L}][\\p{L} '\\-]{1,49}$"
    );

    private InputValidator() { }

    public static boolean isValidEmail(String email) {
        if (email == null) return false;
        String trimmed = email.trim();
        if (trimmed.length() < 5 || trimmed.length() > 254) return false;
        return Patterns.EMAIL_ADDRESS.matcher(trimmed).matches() && STRICT_EMAIL_PATTERN.matcher(trimmed).matches();
    }

    public static boolean isValidFullName(String name) {
        if (name == null) return false;
        String trimmed = name.trim();
        if (trimmed.length() < 2 || trimmed.length() > 50) return false;
        return VALID_NAME_PATTERN.matcher(trimmed).matches();
    }

    public static boolean isValidRegistrationPassword(String password) {
        if (password == null) return false;
        if (password.length() < 8 || password.length() > 128) return false;
        boolean hasLetter = false;
        boolean hasDigitOrSpecial = false;
        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);
            if (Character.isLetter(c)) hasLetter = true;
            else if (Character.isDigit(c) || !Character.isWhitespace(c)) hasDigitOrSpecial = true;
        }
        return hasLetter && hasDigitOrSpecial;
    }

    public static boolean isValidLoginPassword(String password) {
        if (password == null) return false;
        return !password.isEmpty() && password.length() <= 128;
    }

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
