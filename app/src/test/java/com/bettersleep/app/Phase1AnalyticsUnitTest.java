package com.bettersleep.app;

import com.bettersleep.app.analytics.ConsistencyCalculator;
import com.bettersleep.app.analytics.SleepScoreCalculatorV2;
import com.bettersleep.app.domain.AgeBand;
import com.bettersleep.app.domain.ScoreBreakdown;
import com.bettersleep.app.utils.DateTimeUtils;
import com.bettersleep.app.utils.InputValidator;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

/** Unit tests for age-aware scoring, circular clock consistency, and input validation. */
public class Phase1AnalyticsUnitTest {

    @Test
    public void adultWithinRangeScoresHigh() {
        ScoreBreakdown b = SleepScoreCalculatorV2.calculate(450, 10, 0, 5, AgeBand.ADULT_26_64);
        assertEquals(100, b.durationScore);
        assertEquals(100, b.totalScore);
        assertFalse(b.isEstimated);
    }

    @Test
    public void teenNeedsMoreSleepThanOlderAdult() {
        ScoreBreakdown teen = SleepScoreCalculatorV2.calculate(420, 15, 0, 4, AgeBand.TEEN_13_17);
        ScoreBreakdown senior = SleepScoreCalculatorV2.calculate(420, 15, 0, 4, AgeBand.OLDER_ADULT_65_PLUS);
        assertTrue("Teen duration score for 7h should be lower than older adult 7h",
                teen.durationScore < senior.durationScore);
    }

    @Test
    public void wearableEstimateMarkedEstimated() {
        ScoreBreakdown hc = SleepScoreCalculatorV2.estimateFromWearable(460, 92, AgeBand.YOUNG_ADULT_18_25);
        assertTrue(hc.isEstimated);
        assertTrue(hc.totalScore >= 85 && hc.totalScore <= 100);
        assertTrue(hc.explanation.contains("not clinical polysomnography"));
    }

    @Test
    public void circularClockMathWrapsMidnight() {
        assertEquals(25, DateTimeUtils.circularMinuteDiff(23 * 60 + 50, 15));
        assertEquals(0, DateTimeUtils.circularMinuteDiff(0, 1440));
        assertEquals("07:05", DateTimeUtils.formatClockTime(7 * 60 + 5));
    }

    @Test
    public void consistencyRequiresAtLeastThreeNights() {
        ConsistencyCalculator.ConsistencyResult empty = ConsistencyCalculator.compute(Collections.emptyList());
        assertFalse(empty.hasEnoughData);
        assertEquals(0, empty.nightsAnalyzed);

        long dayMs = 86_400_000L;
        long base = 1_735_023_600_000L; // fixed epoch
        List<SleepSession> steady = Arrays.asList(
                new SleepSession("d1", 480, 10, 0, 4, 90, "manual", null, null, base),
                new SleepSession("d2", 480, 10, 0, 4, 90, "manual", null, null, base + dayMs + 5 * 60_000L),
                new SleepSession("d3", 480, 10, 0, 4, 90, "manual", null, null, base + 2 * dayMs - 5 * 60_000L)
        );
        ConsistencyCalculator.ConsistencyResult res = ConsistencyCalculator.compute(steady);
        assertTrue(res.hasEnoughData);
        assertTrue("Steady nights should score >= 85%", res.consistencyPercent >= 85);
    }

    @Test
    public void validatorRejectsOutOfRangeValues() {
        assertFalse(InputValidator.isValidDurationMinutes(5));
        assertTrue(InputValidator.isValidDurationMinutes(480));
        assertFalse(InputValidator.isValidRefreshRating(0));
        assertFalse(InputValidator.isValidRefreshRating(6));
        assertTrue(InputValidator.isValidRefreshRating(4));
        assertFalse(InputValidator.isValidMinuteOfDay(1500));
        assertEquals(1000, InputValidator.sanitizeNote("a".repeat(1200)).length());
    }
}
