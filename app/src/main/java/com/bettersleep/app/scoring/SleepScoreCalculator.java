package com.bettersleep.app.scoring;

// מחלקה אחת שאחראית לכל חישובי הציון. מסכים אחרים רק קוראים לה.
public final class SleepScoreCalculator {
    private static final int TARGET_DURATION_MINUTES = 8 * 60;

    private SleepScoreCalculator() {
        // אין צורך ליצור מופע של מחלקת עזר זו.
    }

    public static int calculateScore(int durationMinutes, int latencyMinutes,
                                     int awakenings, int refreshRating) {
        int durationScore = scoreDuration(durationMinutes);
        int latencyScore = scoreLatency(latencyMinutes);
        int awakeningsScore = scoreAwakenings(awakenings);
        int refreshScore = scoreRefresh(refreshRating);

        // משקלים לדוגמה לפרויקט לימודי: משך 40%, וכל גורם אחר 20%.
        double total = durationScore * 0.40
                + latencyScore * 0.20
                + awakeningsScore * 0.20
                + refreshScore * 0.20;
        return clamp((int) Math.round(total), 0, 100);
    }

    private static int scoreDuration(int minutes) {
        if (minutes <= 0) return 0;
        int difference = Math.abs(minutes - TARGET_DURATION_MINUTES);
        if (difference <= 30) return 100;
        if (difference <= 60) return 90;
        if (difference <= 90) return 80;
        if (difference <= 120) return 70;
        if (difference <= 180) return 55;
        return 40;
    }

    private static int scoreLatency(int minutes) {
        if (minutes <= 15) return 100;
        if (minutes <= 30) return 80;
        if (minutes <= 45) return 60;
        return 40;
    }

    private static int scoreAwakenings(int count) {
        if (count <= 0) return 100;
        if (count == 1) return 85;
        if (count == 2) return 70;
        if (count == 3) return 55;
        return 40;
    }

    private static int scoreRefresh(int rating) {
        return clamp((rating - 1) * 25, 0, 100);
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
