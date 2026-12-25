package com.bettersleep.app;

import com.bettersleep.app.domain.DataOrigin;

/** One sleep entry with full provenance. Backward compatible with all v1–v4 callers. */
public class SleepSession {
    private final long id;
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
    private final DataOrigin dataOrigin;
    private final String sourcePackage;

    public SleepSession(String date, int durationMinutes, int latencyMinutes,
                        int awakenings, int refreshRating, int sleepScore) {
        this(0L, date, durationMinutes, latencyMinutes, awakenings, refreshRating, sleepScore,
                "manual", null, null, null, DataOrigin.MANUAL_SELF_REPORT, null);
    }

    public SleepSession(String date, int durationMinutes, int latencyMinutes,
                        int awakenings, int refreshRating, int sleepScore, String source, String sourceId) {
        this(0L, date, durationMinutes, latencyMinutes, awakenings, refreshRating, sleepScore,
                source, sourceId, null, null,
                "health_connect".equals(source) ? DataOrigin.HEALTH_CONNECT_ESTIMATE : DataOrigin.MANUAL_SELF_REPORT,
                null);
    }

    public SleepSession(String date, int durationMinutes, int latencyMinutes,
                        int awakenings, int refreshRating, int sleepScore, String source, String sourceId,
                        Integer efficiencyPercent) {
        this(0L, date, durationMinutes, latencyMinutes, awakenings, refreshRating, sleepScore,
                source, sourceId, efficiencyPercent, null,
                "health_connect".equals(source) ? DataOrigin.HEALTH_CONNECT_ESTIMATE : DataOrigin.MANUAL_SELF_REPORT,
                null);
    }

    public SleepSession(String date, int durationMinutes, int latencyMinutes,
                        int awakenings, int refreshRating, int sleepScore, String source, String sourceId,
                        Integer efficiencyPercent, Long endMillis) {
        this(0L, date, durationMinutes, latencyMinutes, awakenings, refreshRating, sleepScore,
                source, sourceId, efficiencyPercent, endMillis,
                "health_connect".equals(source) ? DataOrigin.HEALTH_CONNECT_ESTIMATE : DataOrigin.MANUAL_SELF_REPORT,
                null);
    }

    public SleepSession(long id, String date, int durationMinutes, int latencyMinutes,
                        int awakenings, int refreshRating, int sleepScore, String source, String sourceId,
                        Integer efficiencyPercent, Long endMillis, DataOrigin dataOrigin, String sourcePackage) {
        this.id = id;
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
        this.dataOrigin = dataOrigin != null ? dataOrigin : DataOrigin.MANUAL_SELF_REPORT;
        this.sourcePackage = sourcePackage;
    }

    public long getId() { return id; }
    public String getDate() { return date; }
    public int getDurationMinutes() { return durationMinutes; }
    public int getLatencyMinutes() { return latencyMinutes; }
    public int getAwakenings() { return awakenings; }
    public int getRefreshRating() { return refreshRating; }
    public int getSleepScore() { return sleepScore; }
    public String getSource() { return source; }
    public String getSourceId() { return sourceId; }
    public Integer getEfficiencyPercent() { return efficiencyPercent; }
    public Long getEndMillis() { return endMillis; }
    public DataOrigin getDataOrigin() { return dataOrigin; }
    public String getSourcePackage() { return sourcePackage; }
    public boolean isFromHealthConnect() { return "health_connect".equals(source); }
    public boolean isEstimatedScore() { return isFromHealthConnect() && refreshRating == 0; }
}
