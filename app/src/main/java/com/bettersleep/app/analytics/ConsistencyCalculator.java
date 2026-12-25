package com.bettersleep.app.analytics;

import com.bettersleep.app.SleepSession;
import com.bettersleep.app.utils.DateTimeUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Pure-Java sleep schedule consistency analyzer using circular clock-time variability
 * across sleep midpoints and wake times. Requires at least 3 timestamped nights.
 */
public final class ConsistencyCalculator {
    public static final class ConsistencyResult {
        public final boolean hasEnoughData;
        public final int nightsAnalyzed;
        public final int avgWakeVarianceMinutes;
        public final int avgMidpointVarianceMinutes;
        public final int consistencyPercent;
        public final String summary;
        public final String limitationNote;

        public ConsistencyResult(boolean hasEnoughData, int nightsAnalyzed,
                                 int avgWakeVarianceMinutes, int avgMidpointVarianceMinutes,
                                 int consistencyPercent, String summary, String limitationNote) {
            this.hasEnoughData = hasEnoughData;
            this.nightsAnalyzed = nightsAnalyzed;
            this.avgWakeVarianceMinutes = avgWakeVarianceMinutes;
            this.avgMidpointVarianceMinutes = avgMidpointVarianceMinutes;
            this.consistencyPercent = consistencyPercent;
            this.summary = summary;
            this.limitationNote = limitationNote;
        }
    }

    private ConsistencyCalculator() { }

    public static ConsistencyResult compute(List<SleepSession> sessions) {
        List<Integer> wakes = new ArrayList<>();
        List<Integer> mids = new ArrayList<>();
        if (sessions != null) {
            for (SleepSession s : sessions) {
                if (s.getEndMillis() == null || s.getEndMillis() <= 0 || s.getDurationMinutes() <= 0) continue;
                long end = s.getEndMillis();
                long start = end - s.getDurationMinutes() * 60_000L;
                wakes.add(DateTimeUtils.minuteOfDayFromEpoch(end));
                mids.add(DateTimeUtils.estimateMidpointMinute(start, end));
                if (wakes.size() >= 14) break;
            }
        }
        String note = "Inspired by NSF sleep regularity consensus (Sletten et al., 2023/2024) — descriptive estimate only, not a clinical Sleep Regularity Index (SRI).";
        if (wakes.size() < 3) {
            return new ConsistencyResult(false, wakes.size(), 0, 0, 0,
                    "Log at least 3 timestamped nights to see your schedule rhythm.", note);
        }

        int wakeMean = circularMean(wakes);
        int midMean = circularMean(mids);
        int wakeVar = meanCircularDeviation(wakes, wakeMean);
        int midVar = meanCircularDeviation(mids, midMean);

        // Map mean absolute deviation (0 min => 100%, 120+ min => ~20%)
        int combined = Math.round((wakeVar + midVar) / 2f);
        int pct = Math.max(15, Math.min(100, Math.round(100f - (combined / 120f) * 80f)));

        String summary;
        if (combined <= 25) summary = "Very steady rhythm (±" + combined + " min avg shift).";
        else if (combined <= 50) summary = "Moderately steady (±" + combined + " min avg shift).";
        else summary = "Variable schedule (±" + combined + " min avg shift).";

        return new ConsistencyResult(true, wakes.size(), wakeVar, midVar, pct, summary, note);
    }

    private static int circularMean(List<Integer> minutes) {
        double sinSum = 0, cosSum = 0;
        for (int m : minutes) {
            double rad = (m / 1440.0) * 2.0 * Math.PI;
            sinSum += Math.sin(rad);
            cosSum += Math.cos(rad);
        }
        double angle = Math.atan2(sinSum, cosSum);
        if (angle < 0) angle += 2.0 * Math.PI;
        return (int) Math.round((angle / (2.0 * Math.PI)) * 1440.0) % 1440;
    }

    private static int meanCircularDeviation(List<Integer> minutes, int mean) {
        int sum = 0;
        for (int m : minutes) sum += DateTimeUtils.circularMinuteDiff(m, mean);
        return Math.round((float) sum / minutes.size());
    }
}
