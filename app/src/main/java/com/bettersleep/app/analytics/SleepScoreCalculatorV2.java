package com.bettersleep.app.analytics;

import com.bettersleep.app.domain.AgeBand;
import com.bettersleep.app.domain.ScoreBreakdown;
import com.bettersleep.app.utils.AppConstants;
import com.bettersleep.app.utils.InputValidator;

/**
 * Age-aware, transparent educational sleep index calculator (v2).
 *
 * Weights (self-reported heuristic, NOT a clinically validated biomarker):
 * - Duration relative to AASM/CDC age-band range: 40%
 * - Time to fall asleep (sleep onset latency): 20%
 * - Self-reported awakenings: 20%
 * - Morning refreshed rating: 20%
 */
public final class SleepScoreCalculatorV2 {
    private SleepScoreCalculatorV2() { }

    public static ScoreBreakdown calculate(int durationMinutes, int latencyMinutes,
                                           int awakenings, int refreshRating, AgeBand ageBand) {
        AgeBand band = ageBand == null ? AgeBand.ADULT_26_64 : ageBand;
        int dScore = scoreDuration(durationMinutes, band);
        int lScore = scoreLatency(latencyMinutes);
        int aScore = scoreAwakenings(awakenings);
        int rScore = scoreRefresh(refreshRating);

        double weighted = dScore * 0.40 + lScore * 0.20 + aScore * 0.20 + rScore * 0.20;
        int total = InputValidator.clamp((int) Math.round(weighted), 0, 100);

        String explanation = "Educational estimate for " + band.displayLabel
                + " (recommended " + band.getRangeLabel() + "). "
                + "Weights: 40% duration, 20% fall-asleep time, 20% awakenings, 20% refreshed feeling. "
                + "Not a clinically validated score or medical diagnosis.";

        return new ScoreBreakdown(total, dScore, lScore, aScore, rScore,
                band, AppConstants.SCORE_ALGORITHM_V2, false, explanation);
    }

    /** Computes an estimated Health Connect wellness index from duration & optional stage efficiency. */
    public static ScoreBreakdown estimateFromWearable(int durationMinutes, Integer efficiencyPercent, AgeBand ageBand) {
        AgeBand band = ageBand == null ? AgeBand.ADULT_26_64 : ageBand;
        int dScore = scoreDuration(durationMinutes, band);
        int eScore;
        if (efficiencyPercent == null) {
            eScore = 70; // neutral placeholder when stage data unavailable
        } else if (efficiencyPercent >= 90) {
            eScore = 100;
        } else if (efficiencyPercent >= 85) {
            eScore = 88;
        } else if (efficiencyPercent >= 80) {
            eScore = 72;
        } else {
            eScore = 50;
        }
        int total = InputValidator.clamp((int) Math.round(dScore * 0.70 + eScore * 0.30), 0, 100);
        String explanation = "Estimated from Health Connect duration"
                + (efficiencyPercent != null ? " and estimated sleep efficiency (" + efficiencyPercent + "%)." : " (no stage data).")
                + " Consumer wearable metrics are estimates, not clinical polysomnography.";

        return new ScoreBreakdown(total, dScore, 0, 0, 0,
                band, AppConstants.SCORE_ALGORITHM_V2 + "_hc", true, explanation);
    }

    static int scoreDuration(int minutes, AgeBand band) {
        if (minutes <= 0) return 0;
        if (minutes >= band.minMinutes && minutes <= band.maxMinutes) return 100;
        int delta = minutes < band.minMinutes ? (band.minMinutes - minutes) : (minutes - band.maxMinutes);
        if (delta <= 30) return 90;
        if (delta <= 60) return 80;
        if (delta <= 90) return 68;
        if (delta <= 150) return 52;
        return 38;
    }

    static int scoreLatency(int minutes) {
        if (minutes <= 15) return 100;
        if (minutes <= 30) return 80;
        if (minutes <= 45) return 60;
        return 40;
    }

    static int scoreAwakenings(int count) {
        if (count <= 0) return 100;
        if (count == 1) return 85;
        if (count == 2) return 70;
        if (count == 3) return 55;
        return 40;
    }

    static int scoreRefresh(int rating) {
        int clamped = InputValidator.clamp(rating, 1, 5);
        return (clamped - 1) * 25;
    }
}
