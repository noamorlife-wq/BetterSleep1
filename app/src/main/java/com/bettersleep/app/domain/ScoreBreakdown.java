package com.bettersleep.app.domain;

/** Transparent breakdown of an educational sleep index calculation with provenance and limitations. */
public final class ScoreBreakdown {
    public final int totalScore;
    public final int durationScore;
    public final int latencyScore;
    public final int awakeningsScore;
    public final int refreshScore;
    public final AgeBand ageBand;
    public final String algorithmVersion;
    public final boolean isEstimated;
    public final String explanation;

    public ScoreBreakdown(int totalScore, int durationScore, int latencyScore,
                          int awakeningsScore, int refreshScore, AgeBand ageBand,
                          String algorithmVersion, boolean isEstimated, String explanation) {
        this.totalScore = totalScore;
        this.durationScore = durationScore;
        this.latencyScore = latencyScore;
        this.awakeningsScore = awakeningsScore;
        this.refreshScore = refreshScore;
        this.ageBand = ageBand;
        this.algorithmVersion = algorithmVersion;
        this.isEstimated = isEstimated;
        this.explanation = explanation;
    }
}
