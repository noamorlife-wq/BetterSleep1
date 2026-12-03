package com.bettersleep.app;

/** One sleep entry. Imported entries can be identified without exposing raw health data in logs. */
public class SleepSession {
    private final String date;
    private final int durationMinutes;
    private final int latencyMinutes;
    private final int awakenings;
    private final int refreshRating;
    private final int sleepScore;
    private final String source;
    private final String sourceId;
    private final Integer efficiencyPercent;
    private final Long endMillis;

    public SleepSession(String date, int durationMinutes, int latencyMinutes,
                        int awakenings, int refreshRating, int sleepScore) {
        this(date, durationMinutes, latencyMinutes, awakenings, refreshRating, sleepScore, "manual", null, null);
    }

    public SleepSession(String date, int durationMinutes, int latencyMinutes,
                        int awakenings, int refreshRating, int sleepScore, String source, String sourceId) {
        this(date, durationMinutes, latencyMinutes, awakenings, refreshRating, sleepScore, source, sourceId, null);
    }

    public SleepSession(String date, int durationMinutes, int latencyMinutes,
                        int awakenings, int refreshRating, int sleepScore, String source, String sourceId, Integer efficiencyPercent) {
        this(date, durationMinutes, latencyMinutes, awakenings, refreshRating, sleepScore, source, sourceId, efficiencyPercent, null);
    }

    public SleepSession(String date, int durationMinutes, int latencyMinutes,
                        int awakenings, int refreshRating, int sleepScore, String source, String sourceId,
                        Integer efficiencyPercent, Long endMillis) {
        this.date = date;
        this.durationMinutes = durationMinutes;
        this.latencyMinutes = latencyMinutes;
        this.awakenings = awakenings;
        this.refreshRating = refreshRating;
        this.sleepScore = sleepScore;
        this.source = source == null ? "manual" : source;
        this.sourceId = sourceId;
        this.efficiencyPercent = efficiencyPercent;
        this.endMillis = endMillis;
    }

    public String getDate() { return date; }
    public int getDurationMinutes() { return durationMinutes; }
    public int getLatencyMinutes() { return latencyMinutes; }
    public int getAwakenings() { return awakenings; }
    public int getRefreshRating() { return refreshRating; }
    public int getSleepScore() { return sleepScore; }
    public String getSource() { return source; }
    public String getSourceId() { return sourceId; }
    public Integer getEfficiencyPercent() { return efficiencyPercent; }
    /** Real end time of the night in epoch millis, or null for legacy rows saved before timestamps existed. */
    public Long getEndMillis() { return endMillis; }
    public boolean isFromHealthConnect() { return "health_connect".equals(source); }
    public boolean isEstimatedScore() { return isFromHealthConnect() && refreshRating == 0; }
}
